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
