import { Pool } from 'pg';
import { attachDatabasePool } from '@neon/functions';
import { createRemoteJWKSet, jwtVerify, SignJWT } from 'jose';

const pool = new Pool({ connectionString: process.env.DATABASE_URL, max: 5, ssl: { rejectUnauthorized: true } });
attachDatabasePool(pool);
const googleKeys = createRemoteJWKSet(new URL('https://www.googleapis.com/oauth2/v3/certs'));
const encoder = new TextEncoder();
const sessionSecret = process.env.APP_SESSION_SECRET ? encoder.encode(process.env.APP_SESSION_SECRET) : null;

const json = (data, status = 200) => new Response(JSON.stringify(data), {
  status,
  headers: { 'content-type': 'application/json; charset=utf-8', 'cache-control': 'no-store' }
});
const fail = (message, status = 400) => json({ error: message }, status);

async function googleIdentity(idToken) {
  if (!process.env.GOOGLE_WEB_CLIENT_ID) throw new Error('GOOGLE_CLIENT_NOT_CONFIGURED');
  const { payload } = await jwtVerify(idToken, googleKeys, {
    audience: process.env.GOOGLE_WEB_CLIENT_ID,
    issuer: ['https://accounts.google.com', 'accounts.google.com']
  });
  if (!payload.sub || payload.email_verified !== true) throw new Error('GOOGLE_IDENTITY_INVALID');
  return { id: String(payload.sub), name: String(payload.name || payload.given_name || 'VYTRIQ user').slice(0, 80) };
}

async function issueAppToken(identity) {
  if (!sessionSecret || sessionSecret.length < 32) throw new Error('SESSION_SECRET_NOT_CONFIGURED');
  return new SignJWT({ name: identity.name })
    .setProtectedHeader({ alg: 'HS256' })
    .setSubject(identity.id)
    .setIssuer('vytriq-api')
    .setAudience('vytriq-android')
    .setIssuedAt()
    .setExpirationTime('7d')
    .sign(sessionSecret);
}

async function requireUser(request) {
  if (!sessionSecret) throw new Error('SESSION_SECRET_NOT_CONFIGURED');
  const header = request.headers.get('authorization') || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : '';
  if (!token) return null;
  try {
    const { payload } = await jwtVerify(token, sessionSecret, { issuer: 'vytriq-api', audience: 'vytriq-android' });
    if (!payload.sub) return null;
    return { id: String(payload.sub), name: String(payload.name || 'VYTRIQ user') };
  } catch { return null; }
}

function ageBand(value) {
  const allowed = new Set(['under_13', '13_15', '16_17', '18_24', '25_plus']);
  return allowed.has(value) ? value : null;
}

export default {
  async fetch(request) {
    const url = new URL(request.url);
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: {
      'access-control-allow-origin': '*', 'access-control-allow-methods': 'GET,POST,PUT,DELETE,OPTIONS',
      'access-control-allow-headers': 'authorization,content-type'
    }});
    try {
      if (url.pathname === '/' || url.pathname === '/health') {
        return json({ app: 'VYTRIQ API', status: 'ok', version: '1.0.0' });
      }
      if (url.pathname === '/v1/auth/google' && request.method === 'POST') {
        const body = await request.json();
        if (typeof body.idToken !== 'string' || body.idToken.length > 10000) return fail('A valid Google ID token is required.', 400);
        const identity = await googleIdentity(body.idToken);
        const token = await issueAppToken(identity);
        return json({ token, user: { id: identity.id, name: identity.name }, expiresIn: 604800 });
      }
      const user = await requireUser(request);
      if (!user) return fail('Sign in required.', 401);
      if (url.pathname === '/v1/profile' && request.method === 'GET') {
        const result = await pool.query('SELECT user_id, display_name, age_band, country_code, country_name, region, fitness_goal, experience_level, created_at, updated_at FROM public.profiles WHERE user_id = $1', [user.id]);
        return json({ profile: result.rows[0] || null });
      }
      if (url.pathname === '/v1/profile' && request.method === 'PUT') {
        const body = await request.json();
        const name = typeof body.name === 'string' ? body.name.trim().slice(0, 80) : user.name;
        const band = ageBand(body.ageBand);
        if (!name || !band) return fail('Name and a supported age band are required.');
        const goals = new Set(['general_fitness','strength','endurance','mobility','wellbeing']);
        const levels = new Set(['beginner','some_experience','experienced']);
        const goal = goals.has(body.fitnessGoal) ? body.fitnessGoal : 'general_fitness';
        const level = levels.has(body.experienceLevel) ? body.experienceLevel : 'beginner';
        const countryCode = typeof body.countryCode === 'string' && /^[A-Z]{2}$/.test(body.countryCode) ? body.countryCode : null;
        const countryName = typeof body.countryName === 'string' ? body.countryName.trim().slice(0, 80) : null;
        const region = typeof body.region === 'string' ? body.region.trim().slice(0, 100) : null;
        const result = await pool.query(`INSERT INTO public.profiles (user_id, display_name, age_band, country_code, country_name, region, fitness_goal, experience_level)
          VALUES ($1,$2,$3,$4,$5,$6,$7,$8) ON CONFLICT (user_id) DO UPDATE SET display_name=EXCLUDED.display_name, age_band=EXCLUDED.age_band,
          country_code=EXCLUDED.country_code, country_name=EXCLUDED.country_name, region=EXCLUDED.region, fitness_goal=EXCLUDED.fitness_goal,
          experience_level=EXCLUDED.experience_level, updated_at=now()
          RETURNING user_id, display_name, age_band, country_code, country_name, region, fitness_goal, experience_level`,
          [user.id, name, band, countryCode, countryName, region, goal, level]);
        return json({ profile: result.rows[0] });
      }
      if (url.pathname === '/v1/workouts' && request.method === 'GET') {
        const result = await pool.query('SELECT id, workout_name, duration_minutes, completed_at FROM public.workout_sessions WHERE user_id=$1 ORDER BY completed_at DESC LIMIT 50', [user.id]);
        return json({ workouts: result.rows });
      }
      if (url.pathname === '/v1/workouts' && request.method === 'POST') {
        const body = await request.json();
        const workout = typeof body.name === 'string' ? body.name.trim().slice(0,120) : '';
        const duration = Number(body.durationMinutes);
        if (!workout || !Number.isInteger(duration) || duration < 1 || duration > 360) return fail('Workout name and valid duration are required.');
        const result = await pool.query('INSERT INTO public.workout_sessions (user_id, workout_name, duration_minutes) VALUES ($1,$2,$3) RETURNING id, workout_name, duration_minutes, completed_at', [user.id, workout, duration]);
        return json({ workout: result.rows[0] }, 201);
      }
      if (url.pathname === '/v1/checkins' && request.method === 'GET') {
        const result = await pool.query('SELECT checkin_date, movement_minutes, water_checkins FROM public.daily_checkins WHERE user_id=$1 AND checkin_date >= CURRENT_DATE - INTERVAL \'6 days\' ORDER BY checkin_date', [user.id]);
        return json({ checkins: result.rows });
      }
      if (url.pathname === '/v1/checkins' && request.method === 'PUT') {
        const body = await request.json();
        const movement = Math.max(0, Math.min(1440, Math.trunc(Number(body.movementMinutes) || 0)));
        const water = Math.max(0, Math.min(100, Math.trunc(Number(body.waterCheckins) || 0)));
        const result = await pool.query(`INSERT INTO public.daily_checkins (user_id, checkin_date, movement_minutes, water_checkins)
          VALUES ($1, CURRENT_DATE, $2, $3) ON CONFLICT (user_id, checkin_date) DO UPDATE SET movement_minutes=EXCLUDED.movement_minutes,
          water_checkins=EXCLUDED.water_checkins RETURNING checkin_date, movement_minutes, water_checkins`, [user.id, movement, water]);
        return json({ checkin: result.rows[0] });
      }
      if (url.pathname === '/v1/meals' && request.method === 'GET') {
        const result = await pool.query('SELECT id, meal_description, eaten_at FROM public.meal_journal WHERE user_id=$1 ORDER BY eaten_at DESC LIMIT 100', [user.id]);
        return json({ meals: result.rows });
      }
      if (url.pathname === '/v1/meals' && request.method === 'POST') {
        const body = await request.json();
        const description = typeof body.description === 'string' ? body.description.trim().slice(0,500) : '';
        if (!description) return fail('A meal description is required.');
        const result = await pool.query('INSERT INTO public.meal_journal (user_id, meal_description) VALUES ($1,$2) RETURNING id, meal_description, eaten_at', [user.id, description]);
        return json({ meal: result.rows[0] }, 201);
      }
      if (url.pathname.startsWith('/v1/meals/') && request.method === 'DELETE') {
        const id = url.pathname.split('/').pop();
        const result = await pool.query('DELETE FROM public.meal_journal WHERE id=$1 AND user_id=$2 RETURNING id', [id, user.id]);
        return result.rowCount ? json({ deleted: true }) : fail('Meal not found.', 404);
      }
      if (url.pathname === '/v1/plans' && request.method === 'GET') {
        const result = await pool.query('SELECT id, plan_type, plan_data, updated_at FROM public.personal_plans WHERE user_id=$1 ORDER BY updated_at DESC LIMIT 10', [user.id]);
        return json({ plans: result.rows });
      }
      if (url.pathname === '/v1/plans' && request.method === 'PUT') {
        const body = await request.json();
        if (!['workout','food_ideas'].includes(body.planType) || !body.planData || typeof body.planData !== 'object' || Array.isArray(body.planData)) return fail('Valid plan type and data are required.');
        const result = await pool.query('INSERT INTO public.personal_plans (user_id, plan_type, plan_data) VALUES ($1,$2,$3) RETURNING id, plan_type, plan_data, updated_at', [user.id, body.planType, JSON.stringify(body.planData)]);
        return json({ plan: result.rows[0] }, 201);
      }
      return fail('Not found.', 404);
    } catch (error) {
      const message = error?.message || 'Unexpected server error';
      if (message === 'GOOGLE_CLIENT_NOT_CONFIGURED' || message === 'SESSION_SECRET_NOT_CONFIGURED') return fail('Authentication is not fully configured yet.', 503);
      if (message === 'GOOGLE_IDENTITY_INVALID') return fail('The Google account could not be verified.', 401);
      console.error('[vytriq-api]', message);
      return fail('The request could not be completed.', 500);
    }
  }
};
