-- 004_gallery_finance_committee.sql
-- Gallery, Chanda/Kharch Finance Ledger, and Committee Members (Pad/Designation)

-- 1. Gallery table
CREATE TABLE IF NOT EXISTS public.gallery (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    title text NOT NULL,
    image_url text NOT NULL,
    event_date date NOT NULL DEFAULT CURRENT_DATE,
    created_by uuid REFERENCES auth.users(id),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- 2. Finance records table (Total Chanda & Kharch)
CREATE TABLE IF NOT EXISTS public.finance_records (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    record_type text NOT NULL CHECK (record_type IN ('CHANDA', 'KHARCH')),
    title text NOT NULL,
    person_name text,
    amount numeric(12,2) NOT NULL CHECK (amount > 0),
    record_date date NOT NULL DEFAULT CURRENT_DATE,
    notes text,
    created_by uuid REFERENCES auth.users(id),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- 3. Committee members & Pad (Designation)
CREATE TABLE IF NOT EXISTS public.committee_members (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name text NOT NULL,
    designation text NOT NULL,
    mobile_number text,
    village text,
    photo_url text,
    display_order integer NOT NULL DEFAULT 10,
    created_by uuid REFERENCES auth.users(id),
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_gallery_date ON public.gallery(event_date DESC, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_finance_type_date ON public.finance_records(record_type, record_date DESC);
CREATE INDEX IF NOT EXISTS idx_committee_order ON public.committee_members(display_order ASC);

-- Enable RLS
ALTER TABLE public.gallery ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.finance_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.committee_members ENABLE ROW LEVEL SECURITY;

-- Policies: Authenticated users can read; Admins can insert/update/delete
CREATE POLICY "Authenticated read gallery" ON public.gallery
    FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY "Admins insert gallery" ON public.gallery
    FOR INSERT WITH CHECK (public.is_admin(auth.uid()));
CREATE POLICY "Admins delete gallery" ON public.gallery
    FOR DELETE USING (public.is_admin(auth.uid()));

CREATE POLICY "Authenticated read finance" ON public.finance_records
    FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY "Admins insert finance" ON public.finance_records
    FOR INSERT WITH CHECK (public.is_admin(auth.uid()));
CREATE POLICY "Admins delete finance" ON public.finance_records
    FOR DELETE USING (public.is_admin(auth.uid()));

CREATE POLICY "Authenticated read committee" ON public.committee_members
    FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY "Admins insert committee" ON public.committee_members
    FOR INSERT WITH CHECK (public.is_admin(auth.uid()));
CREATE POLICY "Admins update committee" ON public.committee_members
    FOR UPDATE USING (public.is_admin(auth.uid()));
CREATE POLICY "Admins delete committee" ON public.committee_members
    FOR DELETE USING (public.is_admin(auth.uid()));

-- Storage bucket for gallery & committee photos
INSERT INTO storage.buckets (id, name, public)
VALUES ('gallery-photos', 'gallery-photos', true)
ON CONFLICT (id) DO NOTHING;

CREATE POLICY "Public read gallery photos" ON storage.objects
    FOR SELECT USING (bucket_id = 'gallery-photos');

CREATE POLICY "Admins upload gallery photos" ON storage.objects
    FOR INSERT WITH CHECK (
        bucket_id = 'gallery-photos'
        AND public.is_admin(auth.uid())
    );
