# श्री कृष्ण उत्सव समिति, पसला, अनूपपुर
## Shree Krishna Utsav Samiti, Pasla, Anuppur — Android Application

Native Android application built with **Java**, **XML layouts**, **Material Design**, **Supabase** (PostgreSQL + Auth + Storage), **ZXing QR Codes**, **WorkManager**, and **GitHub Actions** automated APK builds (no Android Studio required).

---

## Features

- **Public-First Official Home Dashboard:** Opens directly to the Samiti portal without forcing login; showcases Samiti Committee & Pad, live Chanda/Kharch balance, latest notice, upcoming meeting, and a 2×3 Material quick-action grid.
- **5-Tab Bottom Navigation:** Home, Committee (पदाधिकारी), Center QR Verify, Chanda/Kharch, and Photo Gallery.
- **Member Registration & Atomic ID:** Full validated form, duplicate prevention, photo upload to Supabase Storage, `PENDING` initial status, and server-side PostgreSQL `approve_member(uuid)` generating `SAM-YYYY-XXXX` (e.g., `SAM-2026-0001`).
- **Digital Membership Card:** Royal Navy & Gold card with Samiti logo, photo, name, membership number, joining date, village, status, and QR code. Saves directly to **Gallery (`Pictures/SamitiCards`)** and **Downloads (`Downloads/SamitiCards`)** as PNG/PDF, plus Share.
- **Samiti Photo Gallery:** Grid view of event photos with full-screen preview; Admins can upload new photos.
- **Chanda & Kharch Ledger:** Live totals for Total Chanda, Total Kharch, and Net Balance; Admins can record income and expense entries.
- **Committee Members & Pad:** Displays office-bearers with gold-pill Pad/Designation badges (`अध्यक्ष`, `उपाध्यक्ष`, `सचिव`, `कोषाध्यक्ष`, `सदस्य`).
- **Meeting Notifications:** `WorkManager` periodic sync checks for newly scheduled meetings and triggers Android notifications.
- **Settings & Support:** English default (switchable to हिन्दी), Warm Cream Light Mode / Midnight Dark Mode toggle, Account Profile, Share App, and Help & Support (**`9691207533`** Call & WhatsApp).
- **Admin Dashboard:** Separate Admin Login, live member counts, approve/reject/suspend/edit members, search, CSV export, and management for Announcements, Meetings, Gallery, Finance, and Committee.

---

## Setup Instructions

### 1. Supabase Setup
1. Create a project at [supabase.com](https://supabase.com).
2. Open the **SQL Editor** and run all migrations in order:
   - `supabase/migrations/001_initial_schema.sql`
   - `supabase/migrations/002_rls_policies.sql`
   - `supabase/migrations/003_functions_and_storage.sql`
   - `supabase/migrations/004_gallery_finance_committee.sql`
   - `supabase/migrations/005_public_read_policies.sql`
   - `supabase/migrations/006_sample_seed_data.sql` (optional sample data)
3. Under **Authentication → Providers → Email**, disable **Confirm email** for instant member sign-up.
4. Create your first Admin user in **Authentication → Users**, copy their UUID, and run:
   ```sql
   INSERT INTO public.admin_roles (user_id, role)
   VALUES ('<ADMIN_USER_UUID>', 'SUPER_ADMIN');
   ```

### 2. GitHub Actions APK Build (No Android Studio Needed)
1. Push this repository to GitHub on the `main` branch.
2. Go to **Settings → Secrets and variables → Actions** and add:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
3. Open **Actions → Build Android Debug APK** (runs `gradle assembleDebug --no-daemon`).
4. Download **`shree-krishna-samiti-debug-apk`** (`app-debug.apk`) from the workflow artifacts.
