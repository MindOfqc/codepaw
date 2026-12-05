package com.codepaw.tui;

import com.codepaw.tui.dialog.AskUserDialog;
import com.codepaw.tui.dialog.PlanApprovalDialog;
import com.williamcallahan.tui4j.ansi.Truncate;
import com.williamcallahan.tui4j.compat.bubbletea.WindowSizeMessage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerminalLayoutTest {
    @Test
    void invalidTerminalDimensionsKeepLastUsableSize() {
        var model = new CodePawModel(List.of(), List.of(), List.of());
        String initial = model.view();
        model.update(new WindowSizeMessage(1, 1));
        assertEquals(initial, model.view());
        model.update(new WindowSizeMessage(40, 16));
        assertTrue(Truncate.strip(model.view()).contains("=^.^="));
    }

    @Test
    void mascotStaysVisibleInNarrowAndWideWindows() {
        var wide = new TerminalLayout(80, 24);
        var narrow = new TerminalLayout(36, 16);
        String wideWelcome = wide.welcome("v0.1.0", "demo", "C:/workspace/CodePaw");
        String narrowWelcome = narrow.welcome("v0.1.0", "demo", "C:/workspace/CodePaw");

        assertTrue(Truncate.strip(wideWelcome).contains("█▀█▄▄▄▄▄█▀█"));
        assertTrue(Truncate.strip(narrowWelcome).contains("=^.^="));
        assertTrue(wide.screenRows(wideWelcome).stream().allMatch(row -> TerminalLayout.cells(row) < 80));
        assertTrue(narrow.screenRows(narrowWelcome).stream().allMatch(row -> TerminalLayout.cells(row) < 36));
    }

    @Test
    void markdownPreservesLongCodeAndWideTextInNarrowWindow() {
        var layout = new TerminalLayout(32, 18);
        String code = "x".repeat(90);
        String content = "# 开始\n\n```java\n" + code + "\n```\n\nDone";
        var rows = layout.screenRows(MarkdownRenderer.render(content, layout.contentWidth()));

        assertTrue(rows.stream().allMatch(row -> TerminalLayout.cells(row) <= layout.contentWidth()));
        assertTrue(Truncate.strip(rows.getFirst()).contains("开始"));
        String visibleCode = rows.stream().map(Truncate::strip)
                .filter(row -> row.startsWith("  │ "))
                .map(row -> row.substring(4))
                .reduce("", String::concat);
        assertEquals(code, visibleCode);
        assertTrue(rows.stream().anyMatch(row -> row.contains("Done")));
    }

    @Test
    void inputWrapsDoubleWidthCharactersWithoutClippingCursor() {
        var layout = new TerminalLayout(34, 17);
        String composer = layout.composer("开始".repeat(16) + "\n最后一句", false);
        var rows = layout.screenRows(composer);

        assertTrue(rows.stream().allMatch(row -> TerminalLayout.cells(row) <= layout.contentWidth()));
        assertTrue(Truncate.strip(composer).contains("最后一句▏"));
        assertFalse(Truncate.strip(composer).contains("…"));
    }

    @Test
    void terminalEscapeClosesBothInteractiveDialogs() {
        var questions = new AskUserDialog();
        questions.activate(List.of(new AskUserDialog.Question("Choose an output", "Output",
                List.of(new AskUserDialog.Option("Summary", "Short answer")), false)));
        assertEquals("true", questions.handleKey("esc").get("_declined"));
        assertFalse(questions.isActive());

        var plan = new PlanApprovalDialog();
        plan.activate();
        assertEquals(PlanApprovalDialog.Result.CANCEL, plan.handleKey("esc").type());
        assertFalse(plan.isActive());
    }
}
