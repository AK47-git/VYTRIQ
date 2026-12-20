# VYTRIQ Neon API

This directory contains the source deployed as the Neon Function `vytriqapi`.

## Deployment

- Neon project: `vytriq`
- Branch: `main`
- Function slug: `vytriqapi`
- Runtime: Node.js 24
- Public base URL: `https://br-restless-morning-billthlx-vytriqapi.compute.c-5.ap-southeast-1.aws.neon.tech`

The function receives its pooled `DATABASE_URL` from Neon. The app must never connect directly to Postgres or contain a database password.

## Authentication

The API accepts a Google ID token at `POST /v1/auth/google`, verifies its signature and audience against Google's published keys, then issues a short-lived VYTRIQ bearer token. The signing key is stored as a Neon Function secret, not in this repository.

Before Google sign-in can work, configure the non-secret `GOOGLE_WEB_CLIENT_ID` Function setting with the Web OAuth client ID used by the Android Credential Manager integration. Do not place a Google client secret in the Android app.

The Android client should store the VYTRIQ bearer token using Android Keystore-backed encrypted storage and send it as `Authorization: Bearer <token>`.

## Routes

- `GET /health` — public health check.
- `POST /v1/auth/google` — exchange a verified Google ID token for a VYTRIQ session token.
- `GET|PUT /v1/profile` — read or save profile preferences.
- `GET|POST /v1/workouts` — read or save completed workouts.
- `GET|PUT /v1/checkins` — read the last seven days or save today's activity/water check-in.
- `GET|POST /v1/meals` — read or add meal journal entries.
- `DELETE /v1/meals/:id` — delete only the signed-in user's entry.
- `GET|PUT /v1/plans` — read or save workout and food-idea plans.

Every route other than health and Google-token exchange requires a valid VYTRIQ bearer token. SQL statements are parameterized and all user-owned rows are scoped to the authenticated subject.

## Data minimisation

Profiles store an age band rather than date of birth or exact age. The API does not store the Google email address. Food journaling is descriptive and does not impose calorie or weight-loss targets.

## Current integration status

The Neon Function deployment is live, but Android sign-in and API synchronisation still need to be integrated and tested. Google sign-in remains disabled until the app's OAuth client ID is configured.