-- 002_rls_policies.sql
-- Row Level Security policies for all tables

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.admin_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.membership_counters ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.announcements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.meetings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.profile_correction_requests ENABLE ROW LEVEL SECURITY;

-- Helper function to check admin role safely
CREATE OR REPLACE FUNCTION public.is_admin(uid uuid)
RETURNS boolean
LANGUAGE sql
SECURITY DEFINER
STABLE
AS $$
    SELECT EXISTS (
        SELECT 1 FROM public.admin_roles WHERE user_id = uid
    );
$$;

-- PROFILES
CREATE POLICY "Users can view own profile" ON public.profiles
    FOR SELECT USING (auth.uid() = id OR public.is_admin(auth.uid()));

CREATE POLICY "Users can insert own profile" ON public.profiles
    FOR INSERT WITH CHECK (auth.uid() = id);

CREATE POLICY "Users can update own profile" ON public.profiles
    FOR UPDATE USING (auth.uid() = id OR public.is_admin(auth.uid()));

-- ADMIN ROLES (only admins can view)
CREATE POLICY "Admins can view admin_roles" ON public.admin_roles
    FOR SELECT USING (auth.uid() = user_id OR public.is_admin(auth.uid()));

-- MEMBERSHIP COUNTERS (locked down; accessed only via SECURITY DEFINER functions)
CREATE POLICY "Admins can view counters" ON public.membership_counters
    FOR SELECT USING (public.is_admin(auth.uid()));

-- MEMBERS
CREATE POLICY "Members can view own record or admins view all" ON public.members
    FOR SELECT USING (auth.uid() = user_id OR public.is_admin(auth.uid()));

CREATE POLICY "Authenticated users can register once as PENDING" ON public.members
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
        AND status = 'PENDING'
        AND membership_number IS NULL
    );

CREATE POLICY "Admins can update any member" ON public.members
    FOR UPDATE USING (public.is_admin(auth.uid()));

-- ANNOUNCEMENTS (any authenticated user can read active; admins manage)
CREATE POLICY "Authenticated users can read announcements" ON public.announcements
    FOR SELECT USING (auth.role() = 'authenticated');

CREATE POLICY "Admins can insert announcements" ON public.announcements
    FOR INSERT WITH CHECK (public.is_admin(auth.uid()));

CREATE POLICY "Admins can update announcements" ON public.announcements
    FOR UPDATE USING (public.is_admin(auth.uid()));

CREATE POLICY "Admins can delete announcements" ON public.announcements
    FOR DELETE USING (public.is_admin(auth.uid()));

-- MEETINGS (any authenticated user can read; admins manage)
CREATE POLICY "Authenticated users can read meetings" ON public.meetings
    FOR SELECT USING (auth.role() = 'authenticated');

CREATE POLICY "Admins can insert meetings" ON public.meetings
    FOR INSERT WITH CHECK (public.is_admin(auth.uid()));

CREATE POLICY "Admins can update meetings" ON public.meetings
    FOR UPDATE USING (public.is_admin(auth.uid()));

CREATE POLICY "Admins can delete meetings" ON public.meetings
    FOR DELETE USING (public.is_admin(auth.uid()));

-- PROFILE CORRECTION REQUESTS
CREATE POLICY "Members view own correction requests or admin views all" ON public.profile_correction_requests
    FOR SELECT USING (auth.uid() = user_id OR public.is_admin(auth.uid()));

CREATE POLICY "Members can create own correction requests" ON public.profile_correction_requests
    FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Admins can update correction requests" ON public.profile_correction_requests
    FOR UPDATE USING (public.is_admin(auth.uid()));
