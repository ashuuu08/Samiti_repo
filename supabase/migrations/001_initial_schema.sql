-- 001_initial_schema.sql
-- Shree Krishna Utsav Samiti, Pasla, Anuppur (श्री कृष्ण उत्सव समिति, पसला, अनूपपुर)

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Profiles table linked to auth.users
CREATE TABLE IF NOT EXISTS public.profiles (
    id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name text NOT NULL,
    mobile_number text UNIQUE NOT NULL,
    preferred_language text NOT NULL DEFAULT 'hi',
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

-- 2. Admin roles table
CREATE TABLE IF NOT EXISTS public.admin_roles (
    user_id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    role text NOT NULL CHECK (role IN ('SUPER_ADMIN', 'ADMIN')),
    assigned_at timestamptz NOT NULL DEFAULT now()
);

-- 3. Membership counters for atomic yearly sequence generation
CREATE TABLE IF NOT EXISTS public.membership_counters (
    year integer PRIMARY KEY,
    last_sequence integer NOT NULL DEFAULT 0
);

-- 4. Members table
CREATE TABLE IF NOT EXISTS public.members (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid UNIQUE NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    membership_number text UNIQUE,
    verification_token uuid UNIQUE NOT NULL DEFAULT gen_random_uuid(),
    full_name text NOT NULL,
    guardian_name text NOT NULL,
    mobile_number text UNIQUE NOT NULL,
    date_of_birth date NOT NULL,
    gender text NOT NULL CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    village text NOT NULL,
    district text NOT NULL,
    state text NOT NULL,
    full_address text NOT NULL,
    photo_url text NOT NULL,
    joining_date date NOT NULL DEFAULT CURRENT_DATE,
    status text NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED')),
    rejection_reason text,
    approved_by uuid REFERENCES auth.users(id),
    approved_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

-- 5. Announcements table
CREATE TABLE IF NOT EXISTS public.announcements (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    title text NOT NULL,
    body text NOT NULL,
    is_active boolean NOT NULL DEFAULT true,
    created_by uuid REFERENCES auth.users(id),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- 6. Meetings table
CREATE TABLE IF NOT EXISTS public.meetings (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    title text NOT NULL,
    agenda text NOT NULL,
    meeting_date date NOT NULL,
    meeting_time text NOT NULL,
    venue text NOT NULL,
    status text NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')),
    created_by uuid REFERENCES auth.users(id),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- 7. Profile correction requests table
CREATE TABLE IF NOT EXISTS public.profile_correction_requests (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    member_id uuid NOT NULL REFERENCES public.members(id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    requested_changes text NOT NULL,
    status text NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'RESOLVED', 'REJECTED')),
    created_at timestamptz NOT NULL DEFAULT now()
);

-- Indexes for fast search and filtering
CREATE INDEX IF NOT EXISTS idx_members_status ON public.members(status);
CREATE INDEX IF NOT EXISTS idx_members_village ON public.members(village);
CREATE INDEX IF NOT EXISTS idx_members_membership_number ON public.members(membership_number);
CREATE INDEX IF NOT EXISTS idx_members_verification_token ON public.members(verification_token);
CREATE INDEX IF NOT EXISTS idx_meetings_date ON public.meetings(meeting_date);
CREATE INDEX IF NOT EXISTS idx_announcements_active ON public.announcements(is_active, created_at DESC);

-- Updated_at trigger helper
CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_profiles_updated_at ON public.profiles;
CREATE TRIGGER trg_profiles_updated_at
    BEFORE UPDATE ON public.profiles
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS trg_members_updated_at ON public.members;
CREATE TRIGGER trg_members_updated_at
    BEFORE UPDATE ON public.members
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();
