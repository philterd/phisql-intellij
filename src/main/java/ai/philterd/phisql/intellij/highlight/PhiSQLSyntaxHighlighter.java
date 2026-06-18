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

package ai.philterd.phisql.intellij.highlight;

import ai.philterd.phisql.grammar.PhiSQLLexer;
import ai.philterd.phisql.grammar.PhiSQLParser;
import ai.philterd.phisql.intellij.PhiSQLLanguage;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.HighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.psi.tree.IElementType;
import org.antlr.intellij.adaptor.lexer.ANTLRLexerAdaptor;
import org.antlr.intellij.adaptor.lexer.TokenIElementType;
import org.antlr.v4.runtime.Vocabulary;
import org.jetbrains.annotations.NotNull;

import static com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey;

/**
 * Lexer-based syntax highlighting for PhiSQL.
 *
 * <p>Token categories are derived from the generated grammar vocabulary so they
 * stay in lock-step with the grammar: every named word token (except literals
 * and trivia) is a keyword, implicit punctuation tokens are classified by their
 * literal text, and the rest map to literals/identifiers/comments. Entity-type
 * identifiers are coloured separately by {@code PhiSQLAnnotator}, because the
 * grammar lexes them as plain identifiers.
 */
public final class PhiSQLSyntaxHighlighter extends SyntaxHighlighterBase {

    public static final TextAttributesKey KEYWORD =
            createTextAttributesKey("PHISQL_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD);
    public static final TextAttributesKey IDENTIFIER =
            createTextAttributesKey("PHISQL_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER);
    public static final TextAttributesKey STRING =
            createTextAttributesKey("PHISQL_STRING", DefaultLanguageHighlighterColors.STRING);
    public static final TextAttributesKey NUMBER =
            createTextAttributesKey("PHISQL_NUMBER", DefaultLanguageHighlighterColors.NUMBER);
    public static final TextAttributesKey BOOLEAN =
            createTextAttributesKey("PHISQL_BOOLEAN", DefaultLanguageHighlighterColors.CONSTANT);
    public static final TextAttributesKey COMMENT =
            createTextAttributesKey("PHISQL_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    public static final TextAttributesKey OPERATOR =
            createTextAttributesKey("PHISQL_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    public static final TextAttributesKey PARENTHESES =
            createTextAttributesKey("PHISQL_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES);
    public static final TextAttributesKey BRACKETS =
            createTextAttributesKey("PHISQL_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS);
    public static final TextAttributesKey COMMA =
            createTextAttributesKey("PHISQL_COMMA", DefaultLanguageHighlighterColors.COMMA);
    public static final TextAttributesKey SEMICOLON =
            createTextAttributesKey("PHISQL_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON);
    public static final TextAttributesKey DOT =
            createTextAttributesKey("PHISQL_DOT", DefaultLanguageHighlighterColors.DOT);
    public static final TextAttributesKey BAD_CHARACTER =
            createTextAttributesKey("PHISQL_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER);

    /** Coloured by the annotator, but declared here so it appears on the colour page. */
    public static final TextAttributesKey ENTITY_TYPE =
            createTextAttributesKey("PHISQL_ENTITY_TYPE", DefaultLanguageHighlighterColors.INSTANCE_FIELD);

    private static final TextAttributesKey[] EMPTY = new TextAttributesKey[0];
    private static final Vocabulary VOCAB = PhiSQLParser.VOCABULARY;

    @Override
    public @NotNull Lexer getHighlightingLexer() {
        return new ANTLRLexerAdaptor(PhiSQLLanguage.INSTANCE, new PhiSQLLexer(null));
    }

    @Override
    public TextAttributesKey @NotNull [] getTokenHighlights(IElementType tokenType) {
        if (!(tokenType instanceof TokenIElementType)) {
            return EMPTY;
        }
        int type = ((TokenIElementType) tokenType).getANTLRTokenType();
        String symbol = VOCAB.getSymbolicName(type);

        if (symbol != null) {
            switch (symbol) {
                case "STRING_LITERAL":
                    return pack(STRING);
                case "NUMERIC_LITERAL":
                    return pack(NUMBER);
                case "BOOLEAN_LITERAL":
                    return pack(BOOLEAN);
                case "ID":
                    return pack(IDENTIFIER);
                case "LINE_COMMENT":
                case "BLOCK_COMMENT":
                    return pack(COMMENT);
                case "WS":
                    return EMPTY;
                case "ERROR_CHAR":
                    return pack(BAD_CHARACTER);
                default:
                    // Every other symbolic token is a reserved word.
                    return pack(KEYWORD);
            }
        }

        // Implicit literal tokens (punctuation/operators) have no symbolic name.
        String literal = VOCAB.getLiteralName(type);
        if (literal == null) {
            return EMPTY;
        }
        switch (literal) {
            case "'('":
            case "')'":
                return pack(PARENTHESES);
            case "'['":
            case "']'":
                return pack(BRACKETS);
            case "','":
                return pack(COMMA);
            case "';'":
                return pack(SEMICOLON);
            case "'.'":
                return pack(DOT);
            case "'='":
            case "'>'":
            case "'>='":
            case "'<'":
            case "'<='":
                return pack(OPERATOR);
            default:
                return EMPTY;
        }
    }
}
