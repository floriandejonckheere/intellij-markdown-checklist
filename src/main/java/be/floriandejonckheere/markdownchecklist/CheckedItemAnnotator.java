package be.floriandejonckheere.markdownchecklist;

import com.intellij.lang.ASTNode;
import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.editor.markup.EffectType;
import com.intellij.openapi.editor.markup.TextAttributes;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.tree.IElementType;
import org.intellij.plugins.markdown.lang.MarkdownElementTypes;
import org.intellij.plugins.markdown.lang.MarkdownTokenTypes;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;

/**
 * Dims the text of checked-off Markdown task list items ("- [x] ..."). Nested lists
 * inside a checked item are left alone, so open sub-items stay visible.
 */
public final class CheckedItemAnnotator implements Annotator {
    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        // Annotations must stay inside the visited element, so we work on the list item itself.
        ASTNode item = element.getNode();
        if (item.getElementType() != MarkdownElementTypes.LIST_ITEM) return;
        if (!isChecked(item)) return;

        ChecklistSettings settings = ChecklistSettings.getInstance();
        if (!settings.enabled) return;

        TextRange range = ownTextRange(item);
        if (range.isEmpty()) return;

        holder.newSilentAnnotation(HighlightSeverity.TEXT_ATTRIBUTES)
                .range(range)
                .enforcedTextAttributes(attributes(settings))
                .create();
    }

    /** Whether the item's own checkbox (not one in a nested list) is checked. */
    private static boolean isChecked(ASTNode item) {
        ASTNode checkbox = findCheckbox(item);
        if (checkbox == null) return false;
        String text = checkbox.getText();
        return text.indexOf('x') >= 0 || text.indexOf('X') >= 0;
    }

    private static ASTNode findCheckbox(ASTNode node) {
        for (ASTNode child = node.getFirstChildNode(); child != null; child = child.getTreeNext()) {
            IElementType type = child.getElementType();
            if (type == MarkdownElementTypes.UNORDERED_LIST || type == MarkdownElementTypes.ORDERED_LIST) return null;
            if (type == MarkdownTokenTypes.CHECK_BOX) return child;
            if (child.getFirstChildNode() != null) {
                ASTNode found = findCheckbox(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Range of the list item up to (not including) its first nested list, trailing whitespace trimmed. */
    private static TextRange ownTextRange(ASTNode item) {
        int start = item.getStartOffset();
        int end = start;
        for (ASTNode child = item.getFirstChildNode(); child != null; child = child.getTreeNext()) {
            IElementType type = child.getElementType();
            if (type == MarkdownElementTypes.UNORDERED_LIST || type == MarkdownElementTypes.ORDERED_LIST) break;
            if (!child.getText().isBlank()) end = child.getTextRange().getEndOffset();
        }
        CharSequence text = item.getPsi().getContainingFile().getViewProvider().getContents();
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
        return new TextRange(start, end);
    }

    private static TextAttributes attributes(ChecklistSettings settings) {
        EditorColorsScheme scheme = EditorColorsManager.getInstance().getGlobalScheme();
        Color foreground = settings.mode == ChecklistSettings.Mode.COLOR
                ? new Color(settings.color)
                : blend(scheme.getDefaultForeground(), scheme.getDefaultBackground(), settings.opacity / 100.0);

        TextAttributes attributes = new TextAttributes();
        attributes.setForegroundColor(foreground);
        if (settings.strikethrough) {
            attributes.setEffectType(EffectType.STRIKEOUT);
            attributes.setEffectColor(foreground);
        }
        return attributes;
    }

    private static Color blend(Color fg, Color bg, double alpha) {
        alpha = Math.max(0, Math.min(1, alpha));
        return new Color(
                (int) Math.round(fg.getRed() * alpha + bg.getRed() * (1 - alpha)),
                (int) Math.round(fg.getGreen() * alpha + bg.getGreen() * (1 - alpha)),
                (int) Math.round(fg.getBlue() * alpha + bg.getBlue() * (1 - alpha)));
    }
}
