package com.mdtlabs.coreplatform.userservice.migration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/** Guards UHIS-3396: the form_meta refresh must stay safe to run through Flyway. */
class FormMetaBaselineMigrationTest {

    private static final String FILE = "src/main/resources/db/migration/V2026_11_10_000__REFRESH_FORM_META_FROM_BASELINE.sql";

    @Test
    void hasNoFlywayPlaceholderAndOnlyTouchesTheTwelveBaselineForms() throws Exception {
        String sql = Files.readString(Path.of(FILE));
        // Flyway replaces ${...}; a dollar-quote tag directly followed by { would be read as one.
        assertFalse(sql.contains("${"));
        assertEquals(12, sql.split("SET form_input = v,", -1).length - 1);
        // the enrollment row is read from the server by the app today and must not be overwritten
        assertFalse(sql.contains("form_type = 'enrollment'"));
        assertTrue(sql.contains("form_meta_backup_uhis3396"));
    }

    @Test
    void insertMigrationAddsFiveFormsOnlyWhenMissingAndHasNoFlywayPlaceholder() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_11_10_001__ADD_MISSING_FORM_META_FROM_BASELINE.sql"));
        assertFalse(sql.contains("${"));
        assertEquals(5, sql.split("INSERT INTO public.form_meta \\(", -1).length - 1);
        assertEquals(5, sql.split("WHERE NOT EXISTS \\(", -1).length - 1);
        assertFalse(sql.contains("form_type = 'enrollment'"));
    }

    @Test
    void summaryFormsAreAttachedToTheirWorkflowsOnlyWhenTheyHaveNone() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_11_10_003__ATTACH_SUMMARY_FORMS_TO_WORKFLOWS.sql"));
        assertFalse(sql.contains("${"));
        assertTrue(sql.contains("('ncd_summary', 'ncd')"));
        assertTrue(sql.contains("('rmnch_anc_summary', 'rmnch')"));
        assertTrue(sql.contains("('rmnch_pnc_summary', 'rmnch')"));
        // a row that already has a workflow is never moved
        assertTrue(sql.contains("f.clinical_workflow_id IS NULL"));
        assertFalse(sql.contains("form_type = 'enrollment'"));
    }

    /** UHIS-3854: the corrections made in the app after the server copies were taken. */
    @Test
    void appCorrectionsChangeOnlyOldValuesAndLeaveEnrollmentAlone() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_11_10_003__ATTACH_SUMMARY_FORMS_TO_WORKFLOWS.sql"));
        assertFalse(sql.contains("${"));
        assertFalse(sql.contains("('enrollment'"));
        // the old value is part of the match, so an admin edit is kept
        assertTrue(sql.contains("IS NOT DISTINCT FROM a.old_value"));
        assertTrue(sql.contains("AND o.old_text = x.choice ->> 'cultureValue'"));
        assertTrue(sql.contains("('family_planning', 'numberOfLivingChildren', 'maxValue', NULL::jsonb, '19'::jsonb)"));
    }
    /** UHIS-3832: the builder's visit tabs need the 13 one-visit questions marked, nothing else. */
    @Test
    void visitMarksAreTheThirteenOneVisitQuestionsAndKeepAnExistingMark() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_12_15_004__MARK_VISIT_QUESTIONS_FOR_WORKFLOW_BUILDER.sql"));
        assertFalse(sql.contains("${"));
        assertEquals(12, sql.split("'FIRST'\\)", -1).length - 1);
        assertEquals(1, sql.split("'FOLLOW_UP'\\)", -1).length - 1);
        assertTrue(sql.contains("('ncd', 'ncdSymptomsMedication', 'FOLLOW_UP')"));
        assertTrue(sql.contains("('pncMother', 'gdmPatient', 'FIRST')"));
        assertTrue(sql.contains("NOT (t.entry ? 'visit')"));
        // phones ignore the key, so the form is not sent again
        assertFalse(sql.contains("updated_at ="));
        assertFalse(sql.contains("'enrollment'"));
    }

    /** UHIS-4108: only the three forms that changed in the app bundle are refreshed, with a backup and safe to re-run. */
    @Test
    void bundleRefreshReplacesOnlyTheThreeChangedFormsAndKeepsABackup() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_12_23_000__REFRESH_FORM_META_FROM_BUNDLE.sql"));
        assertFalse(sql.contains("${"));
        assertEquals(3, sql.split("SET form_input = v,", -1).length - 1);
        assertEquals(3, sql.split("AND form_input IS DISTINCT FROM v;", -1).length - 1);
        assertEquals(3, sql.split("INSERT INTO public.form_meta_backup_bundle_20261223 ", -1).length - 1);
        assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS public.form_meta_backup_bundle_20261223"));
        assertTrue(sql.contains("WHERE form_type = 'other_services'\n"));
        assertTrue(sql.contains("WHERE form_type = 'rmnch_anc_summary'\n"));
        assertTrue(sql.contains("WHERE form_type = 'enrollment'\n"));
        // the forms carrying the builder's visit marks and contextRule are never touched
        for (String kept : new String[] {"'anc'", "'ncd'", "'pncChild'", "'pncMother'"}) {
            assertFalse(sql.contains("form_type = " + kept), kept);
        }
    }
}
