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
