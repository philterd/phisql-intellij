package ai.philterd.phisql.intellij;

import ai.philterd.phisql.intellij.catalog.PhiSQLCatalog;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Verifies the build-time catalog code generation produced the expected
 * vocabulary. This is a regression guard for the generator, including the
 * YAML quirk where the bare TRUE/FALSE keyword entries parse as booleans.
 * Needs no IDE runtime.
 */
public class PhiSQLCatalogTest {

    @Test
    public void keywordsIncludeBooleanLiterals() {
        // Regression: TRUE/FALSE are bare YAML scalars that parse as booleans;
        // the generator must coerce them back to keyword strings.
        assertTrue(PhiSQLCatalog.KEYWORDS.containsKey("TRUE"));
        assertTrue(PhiSQLCatalog.KEYWORDS.containsKey("FALSE"));
        assertTrue(PhiSQLCatalog.KEYWORDS.containsKey("REDACT"));
        assertTrue(PhiSQLCatalog.KEYWORDS.containsKey("DEIDENTIFY"));
    }

    @Test
    public void entityTypesIncludeSsnWithDescription() {
        assertTrue(PhiSQLCatalog.ENTITY_TYPES.containsKey("SSN"));
        assertFalse(PhiSQLCatalog.ENTITY_TYPES.get("SSN").isBlank());
    }

    @Test
    public void strategiesIncludeMaskWithArgumentSummary() {
        assertTrue(PhiSQLCatalog.STRATEGIES.containsKey("MASK"));
        String args = PhiSQLCatalog.STRATEGY_ARGS.get("MASK");
        assertTrue("MASK args should list mask_char: " + args, args.contains("mask_char"));
    }

    @Test
    public void predicatesIncludeConfidence() {
        assertTrue(PhiSQLCatalog.PREDICATES.containsKey("CONFIDENCE"));
    }

    @Test
    public void validatorsIncludeLuhn() {
        // Validators are lower-case named values.
        assertTrue(PhiSQLCatalog.VALIDATORS.containsKey("luhn"));
    }

    @Test
    public void vocabularySizesAreReasonable() {
        // Lower bounds (the catalog grows additively across minor versions).
        assertTrue(PhiSQLCatalog.KEYWORDS.size() >= 70);
        assertTrue(PhiSQLCatalog.ENTITY_TYPES.size() >= 29);
        assertTrue(PhiSQLCatalog.STRATEGIES.size() >= 13);
    }
}
