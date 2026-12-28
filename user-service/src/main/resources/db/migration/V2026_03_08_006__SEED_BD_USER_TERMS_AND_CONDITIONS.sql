WITH bangladesh AS (
    SELECT id AS country_id
    FROM country
    WHERE lower(name) = 'bangladesh'
      AND is_active = true
      AND is_deleted = false
    LIMIT 1
),
source_terms AS (
    SELECT cc.form_input
    FROM country_customization cc
    JOIN bangladesh b ON b.country_id = cc.country_id
    WHERE cc.is_active = true
      AND cc.is_deleted = false
      AND lower(cc.category) = 'consent_form'
      AND lower(cc.type) IN ('household', 'householdculture')
      AND cc.form_input IS NOT NULL
      AND btrim(cc.form_input) <> ''
    ORDER BY CASE WHEN lower(cc.type) = 'household' THEN 0 ELSE 1 END
    LIMIT 1
),
fallback_terms AS (
    SELECT $$<section class="consent-text">
  <p>
    I, <strong>(Name of the Community Health Worker)</strong>, am a health worker of the Health Programme.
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
</section>$$::varchar AS form_input
),
payload AS (
    SELECT
        b.country_id,
        COALESCE((SELECT form_input FROM source_terms), (SELECT form_input FROM fallback_terms)) AS form_input
    FROM bangladesh b
)
INSERT INTO user_terms_and_conditions (
    form_input,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_deleted,
    is_active
)
SELECT
    p.form_input,
    p.country_id,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    false,
    true
FROM payload p
WHERE NOT EXISTS (
    SELECT 1
    FROM user_terms_and_conditions utc
    WHERE utc.country_id = p.country_id
      AND utc.is_deleted = false
);
