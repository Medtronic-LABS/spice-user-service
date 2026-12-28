-- Seed missing Bangladesh household and householdculture consent payloads

WITH bangladesh AS (
    SELECT
        c.id AS country_id,
        c.tenant_id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_active = true
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), consent_payload AS (
    SELECT
        'household'::varchar AS type,
        $HH_CONSENT_EN$
<section class="consent-text">
  <p>
    I, <strong>(##LOGGEDIN_USER_NAME##)</strong>, am a health worker of the Health Programme.
    Through this programme, primary healthcare services are provided for mothers and children, along with basic
    services for non-communicable diseases. As part of this service activity, we would like to collect some personal
    and health-related information about you and your family.
  </p>

  <p>
    The collected information may be used in the future by the programme and other social development organizations for
    primary healthcare service delivery, social development, analysis, reporting, and research purposes. However,
    this information will never be used for any purpose that could harm you or your family, and your identity will be
    kept completely confidential.
  </p>

  <p>
    You, <strong>(Name of the member being registered)</strong>, age <strong>(age of the registered member)</strong>,
    do you give your consent for the information you provide to be used for the purposes mentioned above?
  </p>

  <p>
    If you agree, please click on <strong>&lsquo;Accept Terms and Conditions&rsquo;</strong>.
  </p>
</section>
$HH_CONSENT_EN$::text AS form_input

    UNION ALL

    SELECT
        'householdCulture'::varchar AS type,
        $HH_CONSENT_BN$
<section class="consent-text">
  <p>
    আমি <strong>(##LOGGEDIN_USER_NAME##)</strong>, স্বাস্থ্য কর্মসূচির একজন স্বাস্থ্যকর্মী। এই কর্মসূচির মাধ্যমে মা ও শিশুর প্রাথমিক স্বাস্থ্যসেবার পাশাপাশি অসংক্রামক রোগের প্রাথমিক সেবাও প্রদান করা হয়। এই সেবা কার্যক্রমের অংশ হিসেবে আমরা আপনার এবং আপনার পরিবারের কিছু ব্যক্তিগত ও স্বাস্থ্যসংক্রান্ত তথ্য সংগ্রহ করতে চাই।
  </p>

  <p>
    সংগ্রহকৃত তথ্য স্বাস্থ্য কর্মসূচি এবং অন্যান্য সামাজিক উন্নয়ন সংস্থার প্রাথমিক স্বাস্থ্যসেবা প্রদান, সামাজিক উন্নয়ন, বিশ্লেষণ, প্রতিবেদন ও গবেষণার কাজে ভবিষ্যতে ব্যবহার করা হতে পারে। তবে এই তথ্য কখনোই আপনার বা আপনার পরিবারের ক্ষতি হতে পারে এমন কোনো কাজে ব্যবহার করা হবে না এবং আপনার পরিচয় সম্পূর্ণ গোপন রাখা হবে।
  </p>

  <p>
    আপনি, <strong>(নিবন্ধনকৃত সদস্যের নাম)</strong>, বয়স <strong>(নিবন্ধনকৃত সদস্যের বয়স)</strong>, আপনার প্রদত্ত তথ্য উপরে উল্লিখিত কাজে ব্যবহারের জন্য কি সম্মতি দেন?
  </p>

  <p>
    সম্মত থাকলে অনুগ্রহ করে <strong>“শর্তাবলী গ্রহণ করুন”</strong> বাটনে ক্লিক করুন।
  </p>
</section>
$HH_CONSENT_BN$::text AS form_input
), updated_customization AS (
    UPDATE public.country_customization cc
    SET form_input = cp.form_input,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    FROM bangladesh b
    CROSS JOIN consent_payload cp
    WHERE cc.country_id = b.country_id
      AND lower(cc.type) = lower(cp.type)
      AND lower(cc.category) = 'consent_form'
      AND cc.is_deleted = false
    RETURNING cc.id, lower(cc.type) AS updated_type
)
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
    cp.form_input,
    cp.type,
    'Consent_form',
    true,
    COALESCE(b.tenant_id, b.country_id),
    b.country_id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true,
    NULL,
    NULL
FROM bangladesh b
CROSS JOIN consent_payload cp
WHERE NOT EXISTS (
    SELECT 1
    FROM updated_customization uc
    WHERE uc.updated_type = lower(cp.type)
);
