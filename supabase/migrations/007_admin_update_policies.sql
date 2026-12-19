-- 007_admin_update_policies.sql
-- Ensure Admins can also UPDATE gallery and finance_records

CREATE POLICY "Admins update gallery" ON public.gallery
    FOR UPDATE USING (public.is_admin(auth.uid()));

CREATE POLICY "Admins update finance" ON public.finance_records
    FOR UPDATE USING (public.is_admin(auth.uid()));
