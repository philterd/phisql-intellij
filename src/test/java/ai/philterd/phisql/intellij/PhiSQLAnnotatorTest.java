package ai.philterd.phisql.intellij;

import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.List;

/** Verifies inline validation annotations (requires the IntelliJ test runtime). */
public class PhiSQLAnnotatorTest extends BasePlatformTestCase {

    private List<HighlightInfo> highlight(String source) {
        myFixture.configureByText("p.phisql", source);
        return myFixture.doHighlighting();
    }

    private static boolean hasDescription(List<HighlightInfo> infos, String needle) {
        return infos.stream()
                .map(HighlightInfo::getDescription)
                .anyMatch(d -> d != null && d.contains(needle));
    }

    private static long errorCount(List<HighlightInfo> infos) {
        return infos.stream()
                .filter(i -> i.getSeverity().compareTo(HighlightSeverity.ERROR) >= 0)
                .count();
    }

    public void testUnknownEntityTypeIsFlagged() {
        List<HighlightInfo> infos = highlight("REDACT NOTANENTITY WITH MASK;");
        assertTrue("unknown entity type should be flagged",
                hasDescription(infos, "Unknown PhiSQL entity type: NOTANENTITY"));
    }

    public void testKnownEntityTypeIsNotFlagged() {
        List<HighlightInfo> infos = highlight("REDACT SSN WITH MASK;");
        assertFalse("known entity type must not be flagged",
                hasDescription(infos, "Unknown PhiSQL entity type"));
    }

    public void testPolicyNameMismatchIsFlagged() {
        myFixture.configureByText("hipaa.phisql", "POLICY something_else;");
        List<HighlightInfo> infos = myFixture.doHighlighting();
        assertTrue("policy name not matching the file name should warn",
                hasDescription(infos, "does not match file name"));
    }

    public void testParseErrorIsReported() {
        // REDACT requires at least one entity type before WITH; this is invalid.
        assertTrue("a parse error should be surfaced",
                errorCount(highlight("REDACT WITH;")) > 0);
    }
}
