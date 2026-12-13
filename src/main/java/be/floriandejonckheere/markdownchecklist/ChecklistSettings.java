package be.floriandejonckheere.markdownchecklist;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;

@State(name = "MarkdownChecklistSettings", storages = @Storage("markdownChecklist.xml"))
public final class ChecklistSettings implements PersistentStateComponent<ChecklistSettings> {
    public enum Mode { OPACITY, COLOR }

    public boolean enabled = true;
    public Mode mode = Mode.OPACITY;
    /** Opacity of checked items, in percent (0 = invisible, 100 = unchanged). */
    public int opacity = 40;
    /** Fixed foreground color for checked items, as 0xRRGGBB. */
    public int color = 0x808080;
    public boolean strikethrough = false;

    public static ChecklistSettings getInstance() {
        return ApplicationManager.getApplication().getService(ChecklistSettings.class);
    }

    @Override
    public @NotNull ChecklistSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull ChecklistSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
