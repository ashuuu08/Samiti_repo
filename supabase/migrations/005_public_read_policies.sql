-- 005_public_read_policies.sql
-- Allow public (guest) read access to admin-published Samiti information only.
-- Personal tables (members, profiles, admin_roles, profile_correction_requests) remain strictly private.

DROP POLICY IF EXISTS "Authenticated users can read announcements" ON public.announcements;
CREATE POLICY "Public read announcements" ON public.announcements
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated users can read meetings" ON public.meetings;
CREATE POLICY "Public read meetings" ON public.meetings
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated read gallery" ON public.gallery;
CREATE POLICY "Public read gallery" ON public.gallery
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated read finance" ON public.finance_records;
CREATE POLICY "Public read finance" ON public.finance_records
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated read committee" ON public.committee_members;
CREATE POLICY "Public read committee" ON public.committee_members
    FOR SELECT USING (true);
