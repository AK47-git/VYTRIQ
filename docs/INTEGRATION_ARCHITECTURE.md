# VYTRIQ integration architecture

## Android app
- Kotlin + Jetpack Compose.
- Room is the source of truth for user-created workouts, logs and wellness entries.
- The app must remain useful without an account or internet connection.
- Sync is optional and must never erase local data when a request fails.

## Gemini
Gemini is called from a trusted backend, not directly from the APK. The Android client sends a narrowly scoped request to the backend. The backend stores the Gemini API key as a server secret and validates/authenticates requests.

Planned AI tasks:
- Explain exercise technique in beginner-friendly language.
- Suggest a balanced weekly training schedule from the user's available days and equipment.
- Summarise the user's own activity logs.
- Offer general wellbeing suggestions, not diagnosis or medical treatment.

The AI must not prescribe extreme diets, rapid weight changes, unsafe training loads or medical treatment. It should encourage a trusted adult/qualified professional for health concerns.

## Neon
Neon is a hosted PostgreSQL database. Do not connect to it directly from Android and never put its connection string in the APK or GitHub. Use a backend API between Android and Neon.

Suggested server-side tables:
- profiles (opaque user id, display name, created_at)
- preferences (goal, units, days_per_week)
- workout_sessions
- exercise_logs
- meal_entries
- wellness_logs
- sync_cursors

Use per-user access controls in the backend. Keep secrets in server environment variables. Do not commit .env files.

## Connection sequence
1. Finish and test local Room storage.
2. Create backend endpoints and authentication.
3. Add Neon schema and migrations.
4. Add Gemini server endpoint.
5. Add optional sync queue with retry and conflict handling.
6. Test offline mode, account deletion and data export before release.

## Secrets checklist
- Gemini API key: server secret only.
- Neon connection string: server secret only.
- Auth signing keys: server secret only.
- Android app: contains only public configuration.
