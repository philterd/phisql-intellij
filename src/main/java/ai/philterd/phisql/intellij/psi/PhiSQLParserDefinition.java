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
import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.lang.PsiBuilder;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;
import org.antlr.intellij.adaptor.lexer.ANTLRLexerAdaptor;
import org.antlr.intellij.adaptor.lexer.RuleIElementType;
import org.antlr.intellij.adaptor.lexer.TokenIElementType;
import org.antlr.intellij.adaptor.parser.ANTLRParseTreeToPSIConverter;
import org.antlr.intellij.adaptor.parser.ANTLRParserAdaptor;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.jetbrains.annotations.NotNull;

/** Wires the generated PhiSQL ANTLR lexer/parser into the IntelliJ PSI. */
public final class PhiSQLParserDefinition implements ParserDefinition {

    public static final IFileElementType FILE = new IFileElementType(PhiSQLLanguage.INSTANCE);

    static {
        PhiSQLTokenTypes.init();
    }

    @Override
    public @NotNull Lexer createLexer(Project project) {
        return new ANTLRLexerAdaptor(PhiSQLLanguage.INSTANCE, new PhiSQLLexer(null));
    }

    @Override
    public @NotNull PsiParser createParser(Project project) {
        final PhiSQLParser parser = new PhiSQLParser(null);
        return new ANTLRParserAdaptor(PhiSQLLanguage.INSTANCE, parser) {
            @Override
            protected ParseTree parse(Parser parser, IElementType root) {
                // The grammar's entry rule is `document`.
                return ((PhiSQLParser) parser).document();
            }

            @Override
            protected ANTLRParseTreeToPSIConverter createListener(Parser parser, IElementType root,
                                                                  PsiBuilder builder) {
                // Suppress the adaptor's PSI error markers. They only cover some
                // recovery cases (the custom error strategy silently inserts
                // missing tokens), so all syntax errors are reported instead by
                // PhiSQLSyntaxErrorAnnotator, which re-parses with the default
                // error strategy. This keeps tree building intact (lexer still
                // advances) without producing duplicate error annotations.
                return new ANTLRParseTreeToPSIConverter(PhiSQLLanguage.INSTANCE, parser, builder) {
                    @Override
                    public void visitTerminal(TerminalNode node) {
                        builder.advanceLexer();
                    }

                    @Override
                    public void visitErrorNode(ErrorNode node) {
                        Token symbol = node.getSymbol();
                        // Consume real tokens; a conjured (missing) token has no
                        // input to consume.
                        if (symbol != null && symbol.getTokenIndex() >= 0) {
                            builder.advanceLexer();
                        }
                    }
                };
            }
        };
    }

    @Override
    public @NotNull IFileElementType getFileNodeType() {
        return FILE;
    }

    @Override
    public @NotNull TokenSet getCommentTokens() {
        return PhiSQLTokenTypes.COMMENTS;
    }

    @Override
    public @NotNull TokenSet getStringLiteralElements() {
        return PhiSQLTokenTypes.STRING_LITERALS;
    }

    @Override
    public @NotNull TokenSet getWhitespaceTokens() {
        return PhiSQLTokenTypes.WHITESPACE;
    }

    @Override
    public @NotNull PsiElement createElement(ASTNode node) {
        IElementType type = node.getElementType();
        if (type instanceof RuleIElementType || type instanceof TokenIElementType) {
            return new ASTWrapperPsiElement(node);
        }
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
        return new PhiSQLFile(viewProvider);
    }
}
