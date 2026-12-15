package shortcuts;

import com.intellij.openapi.fileEditor.impl.EditorEmptyStateComponentProvider;
import com.intellij.openapi.fileEditor.impl.EditorEmptyStateComponentProviderKt;
import com.intellij.openapi.fileEditor.impl.EditorsSplitters;
import com.intellij.openapi.keymap.KeymapUtil;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import kotlin.coroutines.Continuation;

import javax.swing.*;
import java.awt.*;

public final class ShortcutSheet implements EditorEmptyStateComponentProvider {
    @Override
    public Object createComponent(EditorsSplitters splitters, Continuation<? super JComponent> continuation) {
        return EditorEmptyStateComponentProviderKt.buildEditorEmptyStateComponentOnUiThread((scope, next) -> {
            JPanel sheet = new JPanel(new GridBagLayout());
            sheet.setOpaque(false);
            sheet.setBorder(JBUI.Borders.empty(12));
            GridBagConstraints cell = new GridBagConstraints();
            cell.fill = GridBagConstraints.HORIZONTAL;
            cell.anchor = GridBagConstraints.NORTH;
            cell.insets = JBUI.insets(10, 20);
            cell.gridwidth = 1;
            sheet.add(section("Menus & tools",
                    "Find action", "GotoAction",
                    "Settings", "ShowSettings",
                    "Project", "ActivateProjectToolWindow",
                    "Terminal", "ActivateTerminalToolWindow",
                    "Hide all tool windows", "HideAllWindows"), cell);
            cell.gridwidth = GridBagConstraints.REMAINDER;
            sheet.add(section("Navigation",
                    "Recent files", "RecentFiles",
                    "Go to file", "GotoFile",
                    "Go to symbol", "GotoSymbol",
                    "Go to declaration", "GotoDeclaration",
                    "Navigate back", "Back"), cell);
            cell.gridwidth = 1;
            sheet.add(section("Editor",
                    "Duplicate line", "EditorDuplicate",
                    "Delete line", "EditorDeleteLine",
                    "Toggle line comment", "CommentByLineComment",
                    "Extend selection", "EditorSelectWord",
                    "Reformat code", "ReformatCode"), cell);
            cell.gridwidth = GridBagConstraints.REMAINDER;
            sheet.add(section("Search",
                    "Find", "Find",
                    "Replace", "Replace",
                    "Find in files", "FindInPath",
                    "Replace in files", "ReplaceInPath",
                    "Find usages", "FindUsages"), cell);
            cell.gridwidth = 1;
            sheet.add(section("Code & refactoring",
                    "Quick fixes", "ShowIntentionActions",
                    "Rename", "RenameElement",
                    "Extract method", "ExtractMethod",
                    "Optimise imports", "OptimizeImports",
                    "Refactor this", "Refactorings.QuickListPopupAction"), cell);
            cell.gridwidth = GridBagConstraints.REMAINDER;
            sheet.add(section("Run & debug",
                    "Run", "Run",
                    "Debug", "Debug",
                    "Toggle breakpoint", "ToggleLineBreakpoint",
                    "Step over", "StepOver",
                    "Resume", "Resume"), cell);

            JBScrollPane pane = new JBScrollPane(sheet);
            pane.setBorder(null);
            pane.setOpaque(false);
            pane.getViewport().setOpaque(false);
            pane.getVerticalScrollBar().setUnitIncrement(JBUI.scale(20));
            pane.setMinimumSize(pane.getPreferredSize());
            return pane;
        }, continuation);
    }

    private static JPanel section(String title, String... actions) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.insets = JBUI.insetsBottom(6);
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        panel.add(heading, c);
        for (int i = 0; i < actions.length; i += 2) {
            String keys = KeymapUtil.getFirstKeyboardShortcutText(actions[i + 1]);
            if (keys.isBlank()) continue;
            c.insets = JBUI.insets(2, 0, 2, 28);
            c.gridwidth = 1;
            c.weightx = 1;
            c.anchor = GridBagConstraints.WEST;
            panel.add(new JLabel(actions[i]), c);
            c.insets = JBUI.emptyInsets();
            c.gridwidth = GridBagConstraints.REMAINDER;
            c.weightx = 0;
            c.anchor = GridBagConstraints.EAST;
            panel.add(new JLabel(keys), c);
        }
        if (panel.getComponentCount() == 1) panel.removeAll();
        return panel;
    }
}
