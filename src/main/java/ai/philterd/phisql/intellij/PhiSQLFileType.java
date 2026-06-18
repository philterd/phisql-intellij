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

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;

/** Associates the {@code .phisql} extension with the PhiSQL language. */
public final class PhiSQLFileType extends LanguageFileType {

    public static final PhiSQLFileType INSTANCE = new PhiSQLFileType();

    private PhiSQLFileType() {
        super(PhiSQLLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "PhiSQL";
    }

    @Override
    public @NotNull String getDescription() {
        return "PhiSQL redaction policy language";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "phisql";
    }

    @Override
    public Icon getIcon() {
        return PhiSQLIcons.FILE;
    }
}
