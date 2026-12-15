package shortcuts;

import com.intellij.openapi.fileEditor.impl.EditorEmptyStateComponentProvider;
import com.intellij.openapi.fileEditor.impl.EditorEmptyStateComponentProviderKt;
import com.intellij.openapi.fileEditor.impl.EditorsSplitters;
import com.intellij.openapi.keymap.KeymapUtil;
import com.intellij.ui.JBColor;
import com.intellij.ui.RoundedLineBorder;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import kotlin.coroutines.Continuation;

import javax.swing.*;
import java.awt.*;

public final class ShortcutSheet implements EditorEmptyStateComponentProvider {
    @Override
    public boolean isFullContent(EditorsSplitters splitters) {
        return true;
    }

    @Override
    public Object createComponent(EditorsSplitters splitters, Continuation<? super JComponent> continuation) {
        return EditorEmptyStateComponentProviderKt.buildEditorEmptyStateComponentOnUiThread((scope, next) -> {
            GridLayout grid = new GridLayout(0, 1, JBUI.scale(64), JBUI.scale(40));
            JPanel sheet = new JPanel(grid);
            sheet.setOpaque(false);
            sheet.add(section("Menus & tools",
                    "Find action", "GotoAction",
                    "Settings", "ShowSettings",
                    "Project", "ActivateProjectToolWindow",
                    "Terminal", "ActivateTerminalToolWindow",
                    "Hide all tool windows", "HideAllWindows"));
            sheet.add(section("Navigation",
                    "Recent files", "RecentFiles",
                    "Go to file", "GotoFile",
                    "Go to symbol", "GotoSymbol",
                    "Go to declaration", "GotoDeclaration",
                    "Navigate back", "Back"));
            sheet.add(section("Editor",
                    "Duplicate line", "EditorDuplicate",
                    "Delete line", "EditorDeleteLine",
                    "Toggle line comment", "CommentByLineComment",
                    "Extend selection", "EditorSelectWord",
                    "Reformat code", "ReformatCode"));
            sheet.add(section("Search",
                    "Find", "Find",
                    "Replace", "Replace",
                    "Find in files", "FindInPath",
                    "Replace in files", "ReplaceInPath",
                    "Find usages", "FindUsages"));
            sheet.add(section("Code & refactoring",
                    "Quick fixes", "ShowIntentionActions",
                    "Rename", "RenameElement",
                    "Extract method", "ExtractMethod",
                    "Optimise imports", "OptimizeImports",
                    "Refactor this", "Refactorings.QuickListPopupAction"));
            sheet.add(section("Run & debug",
                    "Run", "Run",
                    "Debug", "Debug",
                    "Toggle breakpoint", "ToggleLineBreakpoint",
                    "Step over", "StepOver",
                    "Resume", "Resume"));

            JPanel centre = new JPanel(new GridBagLayout());
            centre.setOpaque(false);
            centre.setBorder(JBUI.Borders.empty(24));
            centre.add(sheet);
            JBScrollPane pane = new JBScrollPane(centre);
            pane.setBorder(null);
            pane.setOpaque(false);
            pane.getViewport().setOpaque(false);
            pane.getVerticalScrollBar().setUnitIncrement(JBUI.scale(20));
            int columnWidth = sheet.getPreferredSize().width;
            pane.getViewport().addChangeListener(event -> {
                int width = pane.getViewport().getWidth() - JBUI.scale(48);
                int columns = Math.clamp((width + grid.getHgap()) / (columnWidth + grid.getHgap()), 1, 3);
                if (grid.getColumns() != columns) {
                    grid.setColumns(columns);
                    sheet.revalidate();
                    sheet.repaint();
                }
            });
            return pane;
        }, continuation);
    }

    private static JPanel section(String title, String... actions) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.insets = JBUI.insetsBottom(12);
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, heading.getFont().getSize2D() + JBUI.scale(2)));
        panel.add(heading, c);
        var keyBorder = BorderFactory.createCompoundBorder(
                new RoundedLineBorder(JBColor.border(), JBUI.scale(8), 1), JBUI.Borders.empty(2, 7));
        for (int i = 0; i < actions.length; i += 2) {
            String keys = KeymapUtil.getFirstKeyboardShortcutText(actions[i + 1]);
            if (keys.isBlank()) continue;
            c.insets = JBUI.insetsRight(40);
            c.gridwidth = 1;
            c.weightx = 1;
            c.anchor = GridBagConstraints.WEST;
            panel.add(new JLabel(actions[i]), c);
            c.insets = JBUI.insets(4, 0);
            c.gridwidth = GridBagConstraints.REMAINDER;
            c.weightx = 0;
            c.anchor = GridBagConstraints.EAST;
            JLabel shortcut = new JLabel(keys);
            shortcut.setBorder(keyBorder);
            panel.add(shortcut, c);
        }
        if (panel.getComponentCount() == 1) panel.removeAll();
        return panel;
    }
}
