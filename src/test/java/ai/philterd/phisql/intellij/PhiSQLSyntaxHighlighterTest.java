/*
 * Copyright 2026 Philterd, LLC.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ai.philterd.phisql.intellij;

import ai.philterd.phisql.intellij.highlight.PhiSQLSyntaxHighlighter;
import ai.philterd.phisql.intellij.psi.PhiSQLTokenTypes;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

/**
 * Verifies the lexer-based syntax highlighting maps each token category to the
 * expected text-attributes key. Entity-type colouring is applied separately by
 * the annotator (the grammar lexes entity names as plain identifiers), so here
 * {@code SSN} is expected to highlight as an identifier.
 */
public class PhiSQLSyntaxHighlighterTest extends BasePlatformTestCase {

    private static final String SRC =
            "REDACT SSN WITH MASK(mask_char = '*') WHERE CONFIDENCE >= 0.8;";

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        PhiSQLTokenTypes.init();
    }

    private String keyOf(String tokenText) {
        PhiSQLSyntaxHighlighter highlighter = new PhiSQLSyntaxHighlighter();
        Lexer lexer = highlighter.getHighlightingLexer();
        lexer.start(SRC);
        while (lexer.getTokenType() != null) {
            String text = SRC.substring(lexer.getTokenStart(), lexer.getTokenEnd());
            if (text.equals(tokenText)) {
                TextAttributesKey[] keys = highlighter.getTokenHighlights(lexer.getTokenType());
                return keys.length > 0 ? keys[0].getExternalName() : "";
            }
            lexer.advance();
        }
        return null;
    }

    public void testKeyword() {
        assertEquals(PhiSQLSyntaxHighlighter.KEYWORD.getExternalName(), keyOf("REDACT"));
        assertEquals(PhiSQLSyntaxHighlighter.KEYWORD.getExternalName(), keyOf("WITH"));
        assertEquals(PhiSQLSyntaxHighlighter.KEYWORD.getExternalName(), keyOf("MASK"));
    }

    public void testIdentifier() {
        assertEquals(PhiSQLSyntaxHighlighter.IDENTIFIER.getExternalName(), keyOf("SSN"));
        assertEquals(PhiSQLSyntaxHighlighter.IDENTIFIER.getExternalName(), keyOf("mask_char"));
    }

    public void testStringNumberAndPunctuation() {
        assertEquals(PhiSQLSyntaxHighlighter.STRING.getExternalName(), keyOf("'*'"));
        assertEquals(PhiSQLSyntaxHighlighter.NUMBER.getExternalName(), keyOf("0.8"));
        assertEquals(PhiSQLSyntaxHighlighter.PARENTHESES.getExternalName(), keyOf("("));
        assertEquals(PhiSQLSyntaxHighlighter.OPERATOR.getExternalName(), keyOf(">="));
        assertEquals(PhiSQLSyntaxHighlighter.SEMICOLON.getExternalName(), keyOf(";"));
    }
}
