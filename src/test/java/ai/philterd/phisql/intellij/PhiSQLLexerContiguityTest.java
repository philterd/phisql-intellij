package ai.philterd.phisql.intellij;

import ai.philterd.phisql.intellij.highlight.PhiSQLSyntaxHighlighter;
import ai.philterd.phisql.intellij.psi.PhiSQLTokenTypes;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.psi.tree.IElementType;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

/**
 * Regression guard for the editor lexer: it must emit a token for every
 * character, even unrecognized ones. A gap makes the IDE highlighter fail with
 * "discontinuous sequence of tokens", so this pins down the ERROR_CHAR catch-all
 * and the hidden-channel handling of trivia.
 */
public class PhiSQLLexerContiguityTest extends BasePlatformTestCase {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        PhiSQLTokenTypes.init();
    }

    public void testLexerCoversEveryCharacterOfInvalidInput() {
        // Mix of valid tokens, trivia, and characters with no lexer rule.
        String src = "REDACT @ SSN ; \" < >=\n-- trailing comment";
        Lexer lexer = new PhiSQLSyntaxHighlighter().getHighlightingLexer();
        lexer.start(src);

        int prevEnd = 0;
        while (lexer.getTokenType() != null) {
            assertEquals("token gap before offset " + lexer.getTokenStart(),
                    prevEnd, lexer.getTokenStart());
            prevEnd = lexer.getTokenEnd();
            lexer.advance();
        }
        assertEquals("lexer must cover the whole input", src.length(), prevEnd);
    }

    public void testStrayCharacterIsHighlightedAsBadCharacter() {
        PhiSQLSyntaxHighlighter highlighter = new PhiSQLSyntaxHighlighter();
        Lexer lexer = highlighter.getHighlightingLexer();
        String src = "REDACT @ SSN;";
        lexer.start(src);

        String atKey = null;
        while (lexer.getTokenType() != null) {
            if ("@".equals(src.substring(lexer.getTokenStart(), lexer.getTokenEnd()))) {
                TextAttributesKey[] keys = highlighter.getTokenHighlights(lexer.getTokenType());
                atKey = keys.length > 0 ? keys[0].getExternalName() : "";
                break;
            }
            lexer.advance();
        }
        assertEquals(PhiSQLSyntaxHighlighter.BAD_CHARACTER.getExternalName(), atKey);
    }
}
