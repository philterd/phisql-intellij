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

package ai.philterd.phisql.intellij.annotate;

import ai.philterd.phisql.grammar.PhiSQLLexer;
import ai.philterd.phisql.grammar.PhiSQLParser;
import ai.philterd.phisql.intellij.psi.PhiSQLFile;
import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Reports PhiSQL syntax errors as red squiggles.
 *
 * <p>It re-parses the file with the generated grammar using ANTLR's default
 * error strategy, which (unlike the adaptor's recovery strategy used to build
 * the PSI) reliably reports every error, including missing required tokens. The
 * adaptor's own PSI error markers are suppressed in {@code PhiSQLParserDefinition}
 * so errors are not reported twice.
 */
public final class PhiSQLSyntaxErrorAnnotator implements Annotator {

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        // Runs once per file: the file root is the only PhiSQLFile element.
        if (!(element instanceof PhiSQLFile)) {
            return;
        }
        String text = element.getText();
        int length = text.length();
        if (length == 0) {
            return;
        }
        for (SyntaxErr error : collect(text)) {
            TextRange range = error.range(length);
            if (range != null) {
                holder.newAnnotation(HighlightSeverity.ERROR, error.message)
                        .range(range)
                        .create();
            }
        }
    }

    private static List<SyntaxErr> collect(String source) {
        List<SyntaxErr> errors = new ArrayList<>();
        BaseErrorListener listener = new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg,
                                    RecognitionException e) {
                int start = -1;
                int stop = -1;
                if (offendingSymbol instanceof Token token) {
                    start = token.getStartIndex();
                    stop = token.getStopIndex();
                }
                errors.add(new SyntaxErr(msg, start, stop));
            }
        };

        PhiSQLLexer lexer = new PhiSQLLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);

        PhiSQLParser parser = new PhiSQLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(listener);

        parser.document();
        return errors;
    }

    private record SyntaxErr(String message, int start, int stop) {

        TextRange range(int length) {
            if (start < 0 || start > length) {
                return null;
            }
            int s = start;
            int e = (stop >= s) ? Math.min(stop + 1, length) : Math.min(s + 1, length);
            if (e <= s) {
                // Zero-width span (e.g. an error at EOF): underline the last character.
                s = Math.max(0, length - 1);
                e = length;
            }
            return (s < e) ? new TextRange(s, e) : null;
        }
    }
}
