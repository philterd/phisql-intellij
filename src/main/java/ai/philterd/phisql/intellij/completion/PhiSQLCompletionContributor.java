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

package ai.philterd.phisql.intellij.completion;

import ai.philterd.phisql.intellij.PhiSQLLanguage;
import ai.philterd.phisql.intellij.catalog.PhiSQLCatalog;
import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.PrioritizedLookupElement;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Catalog-driven autocomplete for PhiSQL: keywords, entity types, strategies,
 * predicates, and validators. Every suggestion is sourced from the generated
 * {@link PhiSQLCatalog} (i.e. from the spec catalog YAML), never a hand-kept
 * list. Completions are lightly context-boosted by the preceding keyword.
 */
public final class PhiSQLCompletionContributor extends CompletionContributor {

    private static final double BOOST = 50.0;

    private static final Set<String> AFTER_ENTITY =
            Set.of("REDACT", "DEIDENTIFY", "DETECT", "FOR", "IGNORE");
    private static final Set<String> AFTER_STRATEGY = Set.of("WITH", "AS");
    private static final Set<String> AFTER_PREDICATE = Set.of("WHERE", "AND", "OR");

    public PhiSQLCompletionContributor() {
        extend(CompletionType.BASIC,
                PlatformPatterns.psiElement().withLanguage(PhiSQLLanguage.INSTANCE),
                new CompletionProvider<>() {
                    @Override
                    protected void addCompletions(@NotNull CompletionParameters parameters,
                                                  @NotNull ProcessingContext context,
                                                  @NotNull CompletionResultSet result) {
                        String prev = previousKeyword(parameters.getPosition());

                        add(result, PhiSQLCatalog.ENTITY_TYPES, "entity type",
                                AFTER_ENTITY.contains(prev));
                        add(result, PhiSQLCatalog.STRATEGIES, "strategy",
                                AFTER_STRATEGY.contains(prev));
                        add(result, PhiSQLCatalog.PREDICATES, "predicate",
                                AFTER_PREDICATE.contains(prev));
                        add(result, PhiSQLCatalog.VALIDATORS, "validator", false);
                        // Keywords always offered, lightly de-prioritised so the
                        // context-relevant vocabulary surfaces first.
                        add(result, PhiSQLCatalog.KEYWORDS, "keyword", false);
                    }
                });
    }

    private static void add(CompletionResultSet result, Map<String, String> items,
                            String typeText, boolean boosted) {
        for (Map.Entry<String, String> e : items.entrySet()) {
            LookupElementBuilder b = LookupElementBuilder.create(e.getKey())
                    .withCaseSensitivity(false)
                    .withTypeText(typeText, true);
            String tail = e.getValue();
            if (tail != null && !tail.isBlank() && !"PhiSQL keyword.".equals(tail)) {
                String shortTail = tail.length() > 60 ? tail.substring(0, 57) + "..." : tail;
                b = b.withTailText("  " + shortTail, true);
            }
            result.addElement(boosted
                    ? PrioritizedLookupElement.withPriority(b, BOOST)
                    : b);
        }
    }

    private static String previousKeyword(PsiElement position) {
        PsiElement leaf = PsiTreeUtil.prevVisibleLeaf(position);
        if (leaf == null) {
            return "";
        }
        return leaf.getText().toUpperCase(Locale.ROOT);
    }
}
