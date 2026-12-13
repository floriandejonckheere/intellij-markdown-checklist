package be.floriandejonckheere.markdownchecklist;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.ui.ColorPanel;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.Nls;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public final class ChecklistConfigurable implements Configurable {
    private JPanel panel;
    private JBCheckBox enabled;
    private JBRadioButton opacityMode;
    private JBRadioButton colorMode;
    private JSlider opacity;
    private JBLabel opacityValue;
    private ColorPanel color;
    private JBCheckBox strikethrough;

    @Override
    public @Nls String getDisplayName() {
        return "Markdown Checklist";
    }

    @Override
    public JComponent createComponent() {
        enabled = new JBCheckBox("Dim checked checklist items (- [x])");
        opacityMode = new JBRadioButton("Reduce opacity:");
        colorMode = new JBRadioButton("Use color:");
        ButtonGroup group = new ButtonGroup();
        group.add(opacityMode);
        group.add(colorMode);

        opacity = new JSlider(0, 100);
        opacity.setMajorTickSpacing(25);
        opacity.setPaintTicks(true);
        opacityValue = new JBLabel();
        opacity.addChangeListener(e -> opacityValue.setText(opacity.getValue() + "%"));

        color = new ColorPanel();
        strikethrough = new JBCheckBox("Strike through checked items");

        JPanel opacityRow = row(opacityMode, opacity, opacityValue);
        JPanel colorRow = row(colorMode, color);

        Runnable sync = () -> {
            boolean on = enabled.isSelected();
            opacityMode.setEnabled(on);
            colorMode.setEnabled(on);
            opacity.setEnabled(on && opacityMode.isSelected());
            color.setEnabled(on && colorMode.isSelected());
            strikethrough.setEnabled(on);
        };
        enabled.addActionListener(e -> sync.run());
        opacityMode.addActionListener(e -> sync.run());
        colorMode.addActionListener(e -> sync.run());

        panel = FormBuilder.createFormBuilder()
                .addComponent(enabled)
                .addComponent(opacityRow)
                .addComponent(colorRow)
                .addComponent(strikethrough)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
        reset();
        sync.run();
        return panel;
    }

    private static JPanel row(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, JBUI.scale(6), 0));
        for (JComponent c : components) row.add(c);
        return row;
    }

    @Override
    public boolean isModified() {
        ChecklistSettings s = ChecklistSettings.getInstance();
        return enabled.isSelected() != s.enabled
                || selectedMode() != s.mode
                || opacity.getValue() != s.opacity
                || !Objects.equals(selectedColor(), s.color)
                || strikethrough.isSelected() != s.strikethrough;
    }

    @Override
    public void apply() {
        ChecklistSettings s = ChecklistSettings.getInstance();
        s.enabled = enabled.isSelected();
        s.mode = selectedMode();
        s.opacity = opacity.getValue();
        Integer c = selectedColor();
        if (c != null) s.color = c;
        s.strikethrough = strikethrough.isSelected();

        for (Project project : ProjectManager.getInstance().getOpenProjects()) {
            if (!project.isDisposed()) DaemonCodeAnalyzer.getInstance(project).restart("Markdown checklist settings changed");
        }
    }

    @Override
    public void reset() {
        ChecklistSettings s = ChecklistSettings.getInstance();
        enabled.setSelected(s.enabled);
        opacityMode.setSelected(s.mode == ChecklistSettings.Mode.OPACITY);
        colorMode.setSelected(s.mode == ChecklistSettings.Mode.COLOR);
        opacity.setValue(s.opacity);
        opacityValue.setText(s.opacity + "%");
        color.setSelectedColor(new Color(s.color));
        strikethrough.setSelected(s.strikethrough);
    }

    @Override
    public void disposeUIResources() {
        panel = null;
    }

    private ChecklistSettings.Mode selectedMode() {
        return colorMode.isSelected() ? ChecklistSettings.Mode.COLOR : ChecklistSettings.Mode.OPACITY;
    }

    private Integer selectedColor() {
        Color c = color.getSelectedColor();
        return c == null ? null : c.getRGB() & 0xFFFFFF;
    }
}
