package ai.philterd.phisql.intellij.psi;

import ai.philterd.phisql.intellij.PhiSQLFileType;
import ai.philterd.phisql.intellij.PhiSQLLanguage;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.psi.FileViewProvider;
import org.jetbrains.annotations.NotNull;

/** PSI root for a PhiSQL file. */
public final class PhiSQLFile extends PsiFileBase {

    public PhiSQLFile(@NotNull FileViewProvider viewProvider) {
        super(viewProvider, PhiSQLLanguage.INSTANCE);
    }

    @Override
    public @NotNull FileType getFileType() {
        return PhiSQLFileType.INSTANCE;
    }

    @Override
    public String toString() {
        return "PhiSQL file";
    }
}
