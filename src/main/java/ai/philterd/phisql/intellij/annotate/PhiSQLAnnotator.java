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
import ai.philterd.phisql.intellij.catalog.PhiSQLCatalog;
import ai.philterd.phisql.intellij.highlight.PhiSQLSyntaxHighlighter;
import com.intellij.lang.ASTNode;
import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import org.antlr.intellij.adaptor.lexer.RuleIElementType;
import org.antlr.intellij.adaptor.lexer.TokenIElementType;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Semantic checks the lexer/parser cannot express on their own:
 *
 * <ul>
 *   <li>colours and validates entity-type identifiers against the catalog
 *       (the grammar lexes them as plain identifiers);</li>
 *   <li>warns when a {@code POLICY <name>} does not match the file name under
 *       the hyphen/underscore normalization rule documented in
 *       spec/v1.0/catalog/policy.yaml.</li>
 * </ul>
 *
 * <p>Parse errors are surfaced separately as red squiggles by the ANTLR parser
 * adaptor, which emits PSI error elements for syntax errors automatically.
 */
public final class PhiSQLAnnotator implements Annotator {

    private static final Pattern SIMPLE_ENTITY = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final String EXT = ".phisql";

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        ASTNode node = element.getNode();
        if (node == null) {
            return;
        }
        IElementType type = node.getElementType();
        if (!(type instanceof RuleIElementType)) {
            return;
        }
        int ruleIndex = ((RuleIElementType) type).getRuleIndex();
        if (ruleIndex < 0 || ruleIndex >= PhiSQLParser.ruleNames.length) {
            return;
        }
        switch (PhiSQLParser.ruleNames[ruleIndex]) {
            case "entityType":
                annotateEntityType(element, holder);
                break;
            case "policyDecl":
                annotatePolicyName(element, holder);
                break;
            default:
                break;
        }
    }

    private void annotateEntityType(PsiElement element, AnnotationHolder holder) {
        String text = element.getText().trim();
        // The custom-identifier form, IDENTIFIER('...'), is user-defined; skip it.
        if (!SIMPLE_ENTITY.matcher(text).matches()) {
            return;
        }
        String upper = text.toUpperCase(Locale.ROOT);
        if (PhiSQLCatalog.ENTITY_TYPES.containsKey(upper)) {
            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .range(element)
                    .textAttributes(PhiSQLSyntaxHighlighter.ENTITY_TYPE)
                    .create();
        } else {
            holder.newAnnotation(HighlightSeverity.ERROR, "Unknown PhiSQL entity type: " + text)
                    .range(element)
                    .create();
        }
    }

    private void annotatePolicyName(PsiElement element, AnnotationHolder holder) {
        ASTNode idNode = firstIdToken(element.getNode());
        if (idNode == null) {
            return;
        }
        PsiFile file = element.getContainingFile();
        if (file == null) {
            return;
        }
        String fileName = file.getName();
        if (!fileName.endsWith(EXT)) {
            return;
        }
        String base = fileName.substring(0, fileName.length() - EXT.length());
        String normFile = base.toLowerCase(Locale.ROOT).replace('-', '_');
        String normName = idNode.getText().toLowerCase(Locale.ROOT).replace('-', '_');
        if (!normFile.equals(normName)) {
            holder.newAnnotation(HighlightSeverity.WARNING,
                            "POLICY name '" + idNode.getText() + "' does not match file name '" + base
                                    + "' (after hyphen/underscore normalization)")
                    .range(idNode.getTextRange())
                    .create();
        }
    }

    private static ASTNode firstIdToken(ASTNode parent) {
        for (ASTNode child = parent.getFirstChildNode(); child != null; child = child.getTreeNext()) {
            IElementType t = child.getElementType();
            if (t instanceof TokenIElementType
                    && ((TokenIElementType) t).getANTLRTokenType() == PhiSQLLexer.ID) {
                return child;
            }
        }
        return null;
    }
}
