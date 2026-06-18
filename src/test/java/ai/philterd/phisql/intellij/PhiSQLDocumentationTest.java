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

import ai.philterd.phisql.intellij.doc.PhiSQLDocumentationProvider;
import com.intellij.psi.PsiElement;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

/**
 * Verifies hover documentation is generated from the catalog for each token
 * category.
 */
public class PhiSQLDocumentationTest extends BasePlatformTestCase {

    private final PhiSQLDocumentationProvider provider = new PhiSQLDocumentationProvider();

    private String docForTokenAt(String source, String token) {
        myFixture.configureByText("p.phisql", source);
        int offset = source.indexOf(token);
        assertTrue("token '" + token + "' not found in source", offset >= 0);
        PsiElement element = myFixture.getFile().findElementAt(offset);
        assertNotNull("no PSI leaf at token '" + token + "'", element);
        return provider.generateDoc(element, element);
    }

    public void testEntityTypeDoc() {
        String doc = docForTokenAt("REDACT SSN WITH MASK;", "SSN");
        assertNotNull(doc);
        assertTrue(doc.contains("Entity type"));
        assertTrue(doc.contains("SSN"));
    }

    public void testStrategyDocIncludesArguments() {
        String doc = docForTokenAt("REDACT SSN WITH MASK(mask_char = '*');", "MASK");
        assertNotNull(doc);
        assertTrue(doc.contains("Strategy"));
        assertTrue("strategy doc should list arguments: " + doc, doc.contains("mask_char"));
    }

    public void testPredicateDoc() {
        String doc = docForTokenAt("REDACT SSN WITH MASK WHERE CONFIDENCE >= 0.8;", "CONFIDENCE");
        assertNotNull(doc);
        assertTrue(doc.contains("Predicate"));
        assertTrue(doc.contains("CONFIDENCE"));
    }

    public void testKeywordDoc() {
        // WITH is a keyword only (REDACT, by contrast, is also a strategy name).
        String doc = docForTokenAt("REDACT SSN WITH MASK;", "WITH");
        assertNotNull(doc);
        assertTrue(doc.contains("Keyword"));
    }
}
