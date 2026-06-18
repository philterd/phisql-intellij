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

import com.intellij.lang.Language;

/** The PhiSQL language registered with the IntelliJ platform. */
public final class PhiSQLLanguage extends Language {

    public static final PhiSQLLanguage INSTANCE = new PhiSQLLanguage();

    private PhiSQLLanguage() {
        super("PhiSQL");
    }

    @Override
    public boolean isCaseSensitive() {
        // PhiSQL keywords and entity-type identifiers are case-insensitive.
        return false;
    }
}
