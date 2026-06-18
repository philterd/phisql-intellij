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

package ai.philterd.phisql.intellij.psi;

import ai.philterd.phisql.grammar.PhiSQLLexer;
import ai.philterd.phisql.grammar.PhiSQLParser;
import ai.philterd.phisql.intellij.PhiSQLLanguage;
import com.intellij.psi.tree.TokenSet;
import org.antlr.intellij.adaptor.lexer.PSIElementTypeFactory;
import org.antlr.intellij.adaptor.lexer.RuleIElementType;
import org.antlr.intellij.adaptor.lexer.TokenIElementType;

import java.util.List;

/**
 * Defines the IntelliJ {@code IElementType}s for every PhiSQL ANTLR token and
 * parser rule. The element-type tables are derived from the generated parser's
 * vocabulary and rule names, so they cannot drift from the grammar.
 */
public final class PhiSQLTokenTypes {

    private PhiSQLTokenTypes() {}

    static {
        PSIElementTypeFactory.defineLanguageIElementTypes(
                PhiSQLLanguage.INSTANCE,
                PhiSQLParser.tokenNames,
                PhiSQLParser.ruleNames);
    }

    public static final List<TokenIElementType> TOKEN_ELEMENT_TYPES =
            PSIElementTypeFactory.getTokenIElementTypes(PhiSQLLanguage.INSTANCE);

    public static final List<RuleIElementType> RULE_ELEMENT_TYPES =
            PSIElementTypeFactory.getRuleIElementTypes(PhiSQLLanguage.INSTANCE);

    public static final TokenSet COMMENTS = PSIElementTypeFactory.createTokenSet(
            PhiSQLLanguage.INSTANCE, PhiSQLLexer.LINE_COMMENT, PhiSQLLexer.BLOCK_COMMENT);

    public static final TokenSet WHITESPACE = PSIElementTypeFactory.createTokenSet(
            PhiSQLLanguage.INSTANCE, PhiSQLLexer.WS);

    public static final TokenSet STRING_LITERALS = PSIElementTypeFactory.createTokenSet(
            PhiSQLLanguage.INSTANCE, PhiSQLLexer.STRING_LITERAL);

    /** Forces the static initializer (element-type registration) to run. */
    public static void init() {
        // no-op; referencing this class triggers the static block above.
    }
}
