-- 006_sample_seed_data.sql
-- Sample official data for Shree Krishna Utsav Samiti, Pasla, Anuppur

-- 1. Sample Committee Members & Pad (पदाधिकारी)
INSERT INTO public.committee_members (full_name, designation, mobile_number, village, display_order)
VALUES
    ('रमेश प्रसाद शर्मा', 'अध्यक्ष (President)', '9826100001', 'पसला, अनूपपुर', 1),
    ('सुरेश कुमार पटेल', 'उपाध्यक्ष (Vice President)', '9826100002', 'पसला, अनूपपुर', 2),
    ('आशीष राजपूत', 'सचिव (Secretary)', '9691207533', 'पसला, अनूपपुर', 3),
    ('महेंद्र सिंह राठौर', 'कोषाध्यक्ष (Treasurer)', '9826100004', 'पसला, अनूपपुर', 4),
    ('राजेश कुमार सोनी', 'सदस्य (Member)', '9826100005', 'पसला, अनूपपुर', 5)
ON CONFLICT DO NOTHING;

-- 2. Sample Announcements
INSERT INTO public.announcements (title, body, is_active)
VALUES
    ('श्री कृष्ण जन्माष्टमी महोत्सव तैयारी', 'सभी ग्रामवासियों एवं समिति सदस्यों से निवेदन है कि आगामी महोत्सव की तैयारी हेतु समय पर उपस्थित हों।', true),
    ('सदस्यता अभियान 2026', 'नए सदस्य ऐप के माध्यम से अपना पंजीकरण कर सकते हैं और डिजिटल सदस्यता कार्ड प्राप्त कर सकते हैं।', true)
ON CONFLICT DO NOTHING;

-- 3. Sample Upcoming Meeting
INSERT INTO public.meetings (title, agenda, meeting_date, meeting_time, venue, status)
VALUES
    ('मासिक समिति बैठक', 'उत्सव कार्यक्रम, चंदा एवं व्यवस्थाओं पर चर्चा', CURRENT_DATE + INTERVAL '7 days', '05:00 PM', 'श्री कृष्ण मंदिर परिसर, पसला, अनूपपुर', 'SCHEDULED')
ON CONFLICT DO NOTHING;

-- 4. Sample Chanda & Kharch Records
INSERT INTO public.finance_records (record_type, title, person_name, amount, record_date, notes)
VALUES
    ('CHANDA', 'वार्षिक उत्सव सहयोग राशि', 'रमेश प्रसाद शर्मा', 5100, CURRENT_DATE - INTERVAL '5 days', 'नकद प्राप्त'),
    ('CHANDA', 'ग्राम सहयोग चंदा', 'सुरेश कुमार पटेल', 2100, CURRENT_DATE - INTERVAL '3 days', 'ऑनलाइन प्राप्त'),
    ('KHARCH', 'टेंट एवं साउंड एडवांस', 'शर्मा टेंट हाउस, अनूपपुर', 2500, CURRENT_DATE - INTERVAL '2 days', 'रसीद क्र. 102')
ON CONFLICT DO NOTHING;
