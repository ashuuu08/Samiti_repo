# श्री कृष्ण उत्सव समिति, पसला, अनूपपुर
## Shree Krishna Utsav Samiti, Pasla, Anuppur — Android Application

Native Android application built with **Java**, **XML layouts**, **Material Design**, **Supabase** (PostgreSQL + Auth + Storage), **ZXing QR Codes**, and **GitHub Actions** automated APK builds (no Android Studio required).

---

## Features

- **Member Registration:** Full form with validation, duplicate mobile/user prevention, photo upload to Supabase Storage, and `PENDING` initial status.
- **Atomic Membership Number:** Server-side PostgreSQL `approve_member(uuid)` function atomically generates `SAM-YYYY-XXXX` (e.g., `SAM-2026-0001`).
- **Digital Membership Card:** Displays Samiti name (**श्री कृष्ण उत्सव समिति, पसला, अनूपपुर**), photo, name, membership number, joining date, village, status, and QR code. Save as PNG or PDF and share.
- **Admin Dashboard:** Separate Admin Login, live member counts, approve/reject/suspend/edit members, search, CSV export, announcements management, and meetings management.
- **Member Dashboard:** Profile view, Digital Membership Card, status tracking, announcements, upcoming meetings, and profile correction requests.
- **QR Code Verification:** Scans member QR code and verifies via `verify_member_by_token` RPC without exposing private data (no phone, address, or DOB).
- **Bilingual UI:** Full **Hindi (`values-hi`)** and **English (`values`)** language support with in-app toggle.

---

## Setup Instructions

### 1. Supabase Setup
1. Create a free project at [supabase.com](https://supabase.com).
2. Open the **SQL Editor** in Supabase and run the migrations in order:
   - `supabase/migrations/001_initial_schema.sql`
   - `supabase/migrations/002_rls_policies.sql`
   - `supabase/migrations/003_functions_and_storage.sql`
3. Create your first Admin user in **Authentication -> Users**, copy their UUID, and run:
   ```sql
   INSERT INTO public.admin_roles (user_id, role)
   VALUES ('<ADMIN_USER_UUID>', 'SUPER_ADMIN');
   ```
4. Copy your **Project URL** and **anon public key** from **Project Settings -> API**. (Never use the `service_role` key in the Android app.)

### 2. GitHub Actions APK Build (No Android Studio Needed)
1. Push this repository to GitHub on the `main` branch.
2. Go to **Settings -> Secrets and variables -> Actions** and add:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
3. Open the **Actions** tab and run **Build Android Debug APK** (or push to `main`).
4. Download **`shree-krishna-samiti-debug-apk`** (`app/build/outputs/apk/debug/app-debug.apk`) from the workflow artifacts.

### 3. Creating a Signed Release APK
1. Generate a release keystore:
   ```bash
   keytool -genkey -v -keystore samiti-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias samiti
   ```
2. Add GitHub Secrets: `KEYSTORE_BASE64` (base64 of `.jks`), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
3. Decode the keystore in a release workflow step and run `./gradlew assembleRelease`.
