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

package ai.philterd.phisql.intellij.doc;

import ai.philterd.phisql.intellij.PhiSQLLanguage;
import ai.philterd.phisql.intellij.catalog.PhiSQLCatalog;
import com.intellij.lang.documentation.AbstractDocumentationProvider;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Hover / quick documentation for PhiSQL, sourced from the generated
 * {@link PhiSQLCatalog} (i.e. from the spec catalog YAML). Shows the catalog
 * description for entity types, strategies, predicates, and validators, plus a
 * strategy's named-argument summary.
 */
public final class PhiSQLDocumentationProvider extends AbstractDocumentationProvider {

    @Override
    public @Nullable PsiElement getCustomDocumentationElement(Editor editor, PsiFile file,
                                                              @Nullable PsiElement contextElement,
                                                              int targetOffset) {
        return contextElement;
    }

    @Override
    public @Nullable String getQuickNavigateInfo(PsiElement element, PsiElement originalElement) {
        return shortDoc(token(element, originalElement));
    }

    @Override
    public @Nullable String generateDoc(PsiElement element, @Nullable PsiElement originalElement) {
        String word = token(element, originalElement);
        if (word == null) {
            return null;
        }
        String key = word.toUpperCase(Locale.ROOT);

        if (PhiSQLCatalog.ENTITY_TYPES.containsKey(key)) {
            return doc("Entity type", key, PhiSQLCatalog.ENTITY_TYPES.get(key), null);
        }
        if (PhiSQLCatalog.STRATEGIES.containsKey(key)) {
            String args = PhiSQLCatalog.STRATEGY_ARGS.get(key);
            String argLine = (args != null && !args.isBlank()) ? "Arguments: " + args : null;
            return doc("Strategy", key, PhiSQLCatalog.STRATEGIES.get(key), argLine);
        }
        if (PhiSQLCatalog.PREDICATES.containsKey(key)) {
            return doc("Predicate", key, PhiSQLCatalog.PREDICATES.get(key), null);
        }
        // Validators are lower-case named values (e.g. luhn, mod11).
        String lower = word.toLowerCase(Locale.ROOT);
        if (PhiSQLCatalog.VALIDATORS.containsKey(lower)) {
            return doc("Validator", lower, PhiSQLCatalog.VALIDATORS.get(lower), null);
        }
        if (PhiSQLCatalog.KEYWORDS.containsKey(key)) {
            return doc("Keyword", key, "PhiSQL reserved keyword.", null);
        }
        return null;
    }

    private static @Nullable String shortDoc(@Nullable String word) {
        if (word == null) {
            return null;
        }
        String key = word.toUpperCase(Locale.ROOT);
        if (PhiSQLCatalog.ENTITY_TYPES.containsKey(key)) {
            return "PhiSQL entity type " + key;
        }
        if (PhiSQLCatalog.STRATEGIES.containsKey(key)) {
            return "PhiSQL strategy " + key;
        }
        if (PhiSQLCatalog.KEYWORDS.containsKey(key)) {
            return "PhiSQL keyword " + key;
        }
        return null;
    }

    private static @Nullable String token(@Nullable PsiElement element, @Nullable PsiElement originalElement) {
        PsiElement leaf = originalElement != null ? originalElement : element;
        if (leaf == null) {
            return null;
        }
        PsiFile file = leaf.getContainingFile();
        if (file != null && file.getLanguage() != PhiSQLLanguage.INSTANCE) {
            return null;
        }
        String text = leaf.getText();
        if (text == null || text.isBlank() || text.length() > 32) {
            return null;
        }
        return text.trim();
    }

    private static String doc(String kind, String name, String description, @Nullable String extraLine) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>").append(StringUtil.escapeXmlEntities(name)).append("</b>");
        sb.append(" <i>(").append(kind).append(")</i><br/>");
        if (description != null && !description.isBlank()) {
            sb.append(StringUtil.escapeXmlEntities(description));
        }
        if (extraLine != null) {
            sb.append("<br/><br/>").append(StringUtil.escapeXmlEntities(extraLine));
        }
        return sb.toString();
    }
}
