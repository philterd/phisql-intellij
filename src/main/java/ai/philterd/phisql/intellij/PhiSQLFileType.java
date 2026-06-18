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
