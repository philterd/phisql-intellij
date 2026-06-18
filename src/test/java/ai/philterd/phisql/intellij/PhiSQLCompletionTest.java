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

import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.List;

/** Verifies catalog-driven autocomplete (requires the IntelliJ test runtime). */
public class PhiSQLCompletionTest extends BasePlatformTestCase {

    public void testStrategyOfferedAfterWith() {
        myFixture.configureByText("redact.phisql", "REDACT SSN WITH <caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("strategies should be offered after WITH: " + items, items.contains("MASK"));
        assertTrue("strategies should be offered after WITH: " + items, items.contains("ENCRYPT"));
    }

    public void testEntityTypeOfferedAfterRedact() {
        myFixture.configureByText("p.phisql", "REDACT S<caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("entity types should be offered after REDACT: " + items, items.contains("SSN"));
    }

    public void testPredicateOfferedAfterWhere() {
        myFixture.configureByText("p.phisql", "REDACT SSN WITH MASK WHERE <caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("predicates should be offered after WHERE: " + items, items.contains("CONFIDENCE"));
    }

    public void testKeywordsOfferedAtStatementStart() {
        myFixture.configureByText("p.phisql", "<caret>");
        myFixture.completeBasic();
        List<String> items = myFixture.getLookupElementStrings();
        assertNotNull("expected a completion popup", items);
        assertTrue("statement keywords should be offered: " + items, items.contains("POLICY"));
        assertTrue("statement keywords should be offered: " + items, items.contains("REDACT"));
    }
}
