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

import ai.philterd.phisql.grammar.PhiSQLParser;
import ai.philterd.phisql.intellij.psi.PhiSQLTokenTypes;
import com.intellij.lang.BracePair;
import com.intellij.lang.PairedBraceMatcher;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import org.antlr.v4.runtime.Vocabulary;
import org.jetbrains.annotations.Nullable;

/** Matches and highlights {@code ( )} and {@code [ ]} pairs. */
public final class PhiSQLBraceMatcher implements PairedBraceMatcher {

    private static final BracePair[] PAIRS;

    static {
        PhiSQLTokenTypes.init();
        PAIRS = new BracePair[]{
                new BracePair(tokenType("'('"), tokenType("')'"), false),
                new BracePair(tokenType("'['"), tokenType("']'"), false),
        };
    }

    private static IElementType tokenType(String literalName) {
        Vocabulary vocab = PhiSQLParser.VOCABULARY;
        for (int i = 0; i <= vocab.getMaxTokenType(); i++) {
            if (literalName.equals(vocab.getLiteralName(i))) {
                return PhiSQLTokenTypes.TOKEN_ELEMENT_TYPES.get(i);
            }
        }
        throw new IllegalStateException("No PhiSQL token for literal " + literalName);
    }

    @Override
    public BracePair[] getPairs() {
        return PAIRS;
    }

    @Override
    public boolean isPairedBracesAllowedBeforeType(IElementType lbraceType, @Nullable IElementType next) {
        return true;
    }

    @Override
    public int getCodeConstructStart(PsiFile file, int openingBraceOffset) {
        return openingBraceOffset;
    }
}
