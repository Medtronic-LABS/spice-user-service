-- Refresh Bangladesh 'enrollment' (English) consent text and seed a new
-- 'enrollmentCulture' (Bangla) consent payload, following the type-suffix
-- translation convention already used for household/householdCulture
-- (see V2026_04_15_002__SEED_HOUSEHOLD_CONSENT_FORMS.sql).
--
-- Note: the existing culture_id=2 'enrollment' row (Bangla, tied to the
-- separate culture-scoped NCD-form-builder endpoint) is intentionally left
-- untouched by this migration.

-- 1. Update the English 'enrollment' consent form (culture_id = 1 only,
--    so the culture_id = 2 row is not affected).
UPDATE public.country_customization cc
SET form_input = $ENROLLMENT_CONSENT_EN$
<h3>Patient Consent form for Collection and Use of Personal and Health Related Information</h3>

<p>
Through the joint initiative of the Non-Communicable Disease (NCD) Control Program of the Directorate General of Health Services (DGHS), Bangladesh, and BRAC Health Programme’s ‘360 Degree NCD Care Project’, this NCD Corner provides screening, medical consultation, and necessary referral services for non-communicable diseases such as hypertension, diabetes, respiratory diseases, heart diseases, and other chronic conditions. The primary objective of this initiative is to facilitate the early detection of non-communicable diseases, provide appropriate treatment and counselling, and support long-term disease management to help ensure and improve your health and well-being.
</p>

<p>
To provide these services, certain personal and health-related information will be collected from you. The information collected may be used by authorized individuals or institutions for healthcare service delivery, health promotion and awareness activities, programme monitoring and evaluation, research, and social development initiatives.
</p>

<p>
Your personal identity and information will be kept strictly confidential and stored securely.
</p>
$ENROLLMENT_CONSENT_EN$::text,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM public.country c
WHERE cc.country_id = c.id
  AND lower(c.name) = lower('Bangladesh')
  AND c.is_active = true
  AND c.is_deleted = false
  AND lower(cc.type) = lower('enrollment')
  AND lower(cc.category) = 'consent_form'
  AND cc.culture_id = 1
  AND cc.is_deleted = false;

-- 2. Seed the new 'enrollmentCulture' (Bangla) consent form, only if it
--    doesn't already exist for Bangladesh.
INSERT INTO public.country_customization (
    form_input,
    type,
    category,
    is_default,
    tenant_id,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_deleted,
    is_active,
    culture_id,
    clinical_workflow_id
)
SELECT
    $ENROLLMENT_CONSENT_BN$
<div class="consent-text">
  <h3>ব্যক্তিগত ও স্বাস্থ্য বিষয়ক তথ্য সংগ্রহ ও ব্যবহারের সম্মতি</h3>

  <p>
    বাংলাদেশ স্বাস্থ্য অধিদপ্তরের অসংক্রামক রোগ নিয়ন্ত্রণ কর্মসূচি এবং ব্র্যাক স্বাস্থ্য কর্মসূচির
    ‘৩৬০ ডিগ্রি এনসিডি কেয়ার প্রকল্প’-এর সম্মিলিত প্রচেষ্টায় এই এনসিডি কর্নারে উচ্চ রক্তচাপ,
    ডায়াবেটিস, শ্বাসকষ্ট, হৃদরোগসহ অন্যান্য অসংক্রামক রোগের স্ক্রিনিং, চিকিৎসা পরামর্শ এবং
    প্রয়োজনীয় রেফারেল সেবা প্রদান করা হয়। এই কার্যক্রমের মূল উদ্দেশ্য হলো, অসংক্রামক রোগ
    দ্রুত শনাক্ত করা, যথাযথ চিকিৎসা ও পরামর্শ দেওয়া এবং দীর্ঘমেয়াদে রোগ নিয়ন্ত্রণের মাধ্যমে
    আপনার স্বাস্থ্য সুরক্ষা নিশ্চিত করা।
  </p>

  <p>
    উক্ত সেবা প্রদানের জন্য আপনার কিছু ব্যক্তিগত ও স্বাস্থ্যসংক্রান্ত তথ্য সংগ্রহ করা হবে।
    সংগৃহীত তথ্য অনুমোদিত ব্যক্তি বা প্রতিষ্ঠানের মাধ্যমে চিকিৎসা সেবা প্রদান, স্বাস্থ্যসচেতনতা বৃদ্ধি,
    কর্মসূচির পর্যবেক্ষণ ও মূল্যায়ন, গবেষণা এবং সামাজিক উন্নয়নমূলক কার্যক্রমে ব্যবহার করা হতে পারে।
  </p>

  <p>
    এক্ষেত্রে, আপনার ব্যক্তিগত পরিচয় ও তথ্য সম্পূর্ণভাবে গোপন রাখা হবে এবং নিরাপদভাবে সংরক্ষণ করা হবে।
  </p>
</div>
$ENROLLMENT_CONSENT_BN$::text,
    'enrollmentCulture',
    'Consent_form',
    true,
    COALESCE(c.tenant_id, c.id),
    c.id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true,
    NULL,
    NULL
FROM public.country c
WHERE lower(c.name) = lower('Bangladesh')
  AND c.is_active = true
  AND c.is_deleted = false
  AND NOT EXISTS (
      SELECT 1
      FROM public.country_customization cc2
      WHERE cc2.country_id = c.id
        AND lower(cc2.type) = lower('enrollmentCulture')
        AND lower(cc2.category) = 'consent_form'
        AND cc2.is_deleted = false
  );
