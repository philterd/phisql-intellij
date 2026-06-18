package ai.philterd.phisql.intellij.highlight;

import ai.philterd.phisql.intellij.PhiSQLIcons;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.options.colors.AttributesDescriptor;
import com.intellij.openapi.options.colors.ColorDescriptor;
import com.intellij.openapi.options.colors.ColorSettingsPage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;
import java.util.Map;

/** Lets users customise PhiSQL colours under Settings | Editor | Color Scheme. */
public final class PhiSQLColorSettingsPage implements ColorSettingsPage {

    private static final AttributesDescriptor[] DESCRIPTORS = new AttributesDescriptor[]{
            new AttributesDescriptor("Keyword", PhiSQLSyntaxHighlighter.KEYWORD),
            new AttributesDescriptor("Entity type", PhiSQLSyntaxHighlighter.ENTITY_TYPE),
            new AttributesDescriptor("Identifier", PhiSQLSyntaxHighlighter.IDENTIFIER),
            new AttributesDescriptor("String", PhiSQLSyntaxHighlighter.STRING),
            new AttributesDescriptor("Number", PhiSQLSyntaxHighlighter.NUMBER),
            new AttributesDescriptor("Boolean", PhiSQLSyntaxHighlighter.BOOLEAN),
            new AttributesDescriptor("Comment", PhiSQLSyntaxHighlighter.COMMENT),
            new AttributesDescriptor("Operator", PhiSQLSyntaxHighlighter.OPERATOR),
            new AttributesDescriptor("Parentheses", PhiSQLSyntaxHighlighter.PARENTHESES),
            new AttributesDescriptor("Brackets", PhiSQLSyntaxHighlighter.BRACKETS),
            new AttributesDescriptor("Comma", PhiSQLSyntaxHighlighter.COMMA),
            new AttributesDescriptor("Semicolon", PhiSQLSyntaxHighlighter.SEMICOLON),
            new AttributesDescriptor("Dot", PhiSQLSyntaxHighlighter.DOT),
            new AttributesDescriptor("Bad character", PhiSQLSyntaxHighlighter.BAD_CHARACTER),
    };

    @Override
    public @Nullable Icon getIcon() {
        return PhiSQLIcons.FILE;
    }

    @Override
    public @NotNull SyntaxHighlighter getHighlighter() {
        return new PhiSQLSyntaxHighlighter();
    }

    @Override
    public @NotNull String getDemoText() {
        return "-- HIPAA Safe Harbor example\n" +
                "POLICY hipaa_safe_harbor DESCRIPTION 'Redact 18 HIPAA identifiers';\n\n" +
                "CONFIGURE CRYPTO KEY FROM ENV 'PHISQL_CRYPTO_KEY';\n\n" +
                "REDACT <entity>SSN</entity>, <entity>EMAIL_ADDRESS</entity> WITH MASK(mask_char = '*')\n" +
                "  WHERE CONFIDENCE >= 0.8;\n\n" +
                "DEIDENTIFY <entity>DATE</entity> AS SHIFT(days = 30),\n" +
                "           <entity>CREDIT_CARD</entity> AS LAST_4;\n\n" +
                "IGNORE TERMS ('Acme Corp', 'Example LLC');\n";
    }

    @Override
    public @Nullable Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return Map.of("entity", PhiSQLSyntaxHighlighter.ENTITY_TYPE);
    }

    @Override
    public AttributesDescriptor @NotNull [] getAttributeDescriptors() {
        return DESCRIPTORS;
    }

    @Override
    public ColorDescriptor @NotNull [] getColorDescriptors() {
        return ColorDescriptor.EMPTY_ARRAY;
    }

    @Override
    public @NotNull String getDisplayName() {
        return "PhiSQL";
    }
}
