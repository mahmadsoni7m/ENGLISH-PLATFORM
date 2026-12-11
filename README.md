# ENGLISH PLATFORM

A complete English learning platform with Android application,
Supabase backend, administration panel and monthly competitions.

## Architecture

- Android: Kotlin + Jetpack Compose
- Backend: Supabase + PostgreSQL
- Server logic: Supabase Edge Functions
- Admin: Web administration panel
- CI/CD: GitHub Actions

## Project structure

- backend/ - Database, migrations and server functions
- android/ - Android application
- admin/ - Administration panel
- docs/ - Technical documentation
- .github/workflows/ - Automated workflows

## Security

- Row Level Security (RLS)
- Server-side points and subscription validation
- Verified payment processing
- No service-role keys inside Android
