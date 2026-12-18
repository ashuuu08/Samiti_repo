-- 003_functions_and_storage.sql
-- Atomic Membership Number Generation, QR Verification RPC, and Storage Bucket

-- 1. Atomic approval & membership number generation: SAM-YYYY-XXXX (e.g. SAM-2026-0001)
CREATE OR REPLACE FUNCTION public.approve_member(p_member_id uuid)
RETURNS public.members
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
DECLARE
    v_member public.members;
    v_year integer;
    v_seq integer;
    v_number text;
BEGIN
    IF NOT public.is_admin(auth.uid()) THEN
        RAISE EXCEPTION 'Permission denied: admin role required';
    END IF;

    SELECT * INTO v_member
    FROM public.members
    WHERE id = p_member_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Member not found';
    END IF;

    IF v_member.membership_number IS NOT NULL THEN
        UPDATE public.members
        SET status = 'APPROVED',
            rejection_reason = NULL,
            approved_by = auth.uid(),
            approved_at = now()
        WHERE id = p_member_id
        RETURNING * INTO v_member;
        RETURN v_member;
    END IF;

    v_year := EXTRACT(YEAR FROM CURRENT_DATE)::integer;

    INSERT INTO public.membership_counters (year, last_sequence)
    VALUES (v_year, 1)
    ON CONFLICT (year) DO UPDATE
    SET last_sequence = public.membership_counters.last_sequence + 1
    RETURNING last_sequence INTO v_seq;

    v_number := 'SAM-' || v_year::text || '-' || LPAD(v_seq::text, 4, '0');

    UPDATE public.members
    SET status = 'APPROVED',
        membership_number = v_number,
        rejection_reason = NULL,
        approved_by = auth.uid(),
        approved_at = now()
    WHERE id = p_member_id
    RETURNING * INTO v_member;

    RETURN v_member;
END;
$$;

-- 2. Privacy-safe QR code verification RPC (no phone, address, or DOB exposed)
CREATE OR REPLACE FUNCTION public.verify_member_by_token(p_token uuid)
RETURNS TABLE (
    membership_number text,
    full_name text,
    village text,
    status text,
    photo_url text,
    joining_date date
)
LANGUAGE sql
SECURITY DEFINER
STABLE
AS $$
    SELECT
        m.membership_number,
        m.full_name,
        m.village,
        m.status,
        m.photo_url,
        m.joining_date
    FROM public.members m
    WHERE m.verification_token = p_token
      AND m.membership_number IS NOT NULL
    LIMIT 1;
$$;

GRANT EXECUTE ON FUNCTION public.approve_member(uuid) TO authenticated;
GRANT EXECUTE ON FUNCTION public.verify_member_by_token(uuid) TO anon, authenticated;

-- 3. Storage bucket for member photographs
INSERT INTO storage.buckets (id, name, public)
VALUES ('member-photos', 'member-photos', true)
ON CONFLICT (id) DO NOTHING;

CREATE POLICY "Public read member photos" ON storage.objects
    FOR SELECT USING (bucket_id = 'member-photos');

CREATE POLICY "Authenticated users upload own photo" ON storage.objects
    FOR INSERT WITH CHECK (
        bucket_id = 'member-photos'
        AND auth.role() = 'authenticated'
    );
