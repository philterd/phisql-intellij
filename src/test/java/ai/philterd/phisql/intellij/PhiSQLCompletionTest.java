package ai.philterd.phisql.intellij;

import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.List;

/** Verifies catalog-driven autocomplete (requires the IntelliJ test runtime). */
public class PhiSQLCompletionTest extends BasePlatformTestCase {

    public void testStrategyOfferedAfterWith() {
        myFixture.configureByText("redact.phisql", "REDACT SSN WITH <caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("strategies should be offered after WITH: " + items, items.contains("MASK"));
        assertTrue("strategies should be offered after WITH: " + items, items.contains("ENCRYPT"));
    }

    public void testEntityTypeOfferedAfterRedact() {
        myFixture.configureByText("p.phisql", "REDACT S<caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("entity types should be offered after REDACT: " + items, items.contains("SSN"));
    }
}
