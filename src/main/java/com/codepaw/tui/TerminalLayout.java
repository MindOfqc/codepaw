package com.codepaw.tui;

import com.codepaw.permission.PermissionMode;
import com.williamcallahan.tui4j.ansi.TextWidth;
import com.williamcallahan.tui4j.ansi.TextWrapper;
import com.williamcallahan.tui4j.ansi.Truncate;
import com.williamcallahan.tui4j.compat.bubbletea.lipgloss.Style;
import com.williamcallahan.tui4j.compat.x.ansi.HardWrap;

import java.util.ArrayList;
import java.util.List;

final class TerminalLayout {
    private final int columns;
    private final int terminalColumns;
    private final int rows;

    TerminalLayout(int width, int height) {
        // Leave the terminal's final column clear to avoid automatic line wrapping.
        terminalColumns = Math.max(1, width - 1);
        columns = Math.min(terminalColumns, 100);
        rows = height;
    }

    int contentWidth() {
        return columns;
    }

    String welcome(String version, String model, String workDir) {
        String title = Styles.brandTitle.render("CodePaw") + "  " + Styles.bannerDim.render(version);
        if (columns < 14) {
            return fit(title, columns);
        }
        StringBuilder out = new StringBuilder(openPanel("", Styles.separator));
        if (columns < 58 || rows < 20) {
            out.append(panelRow(Styles.banner.render("=^.^=") + "  " + title, Styles.separator));
            out.append(panelRow(welcomeField("Model", model, columns - 4, false), Styles.separator));
            out.append(panelRow(welcomeField("Folder", workDir, columns - 4, true), Styles.separator));
        } else {
            String[] cat = {
                    Styles.banner.render("   ▄▄       ▄▄"),
                    Styles.banner.render("   █▀█▄▄▄▄▄█▀█"),
                    Styles.banner.render("   █  ") + Styles.mascotEyes.render("▪   ▪") + Styles.banner.render("  █"),
                    Styles.banner.render("   █ ‐  ") + Styles.mascotNose.render("▾") + Styles.banner.render("  ‐ █"),
                    Styles.banner.render("    ▀▄▄▄▄▄▄▄▀")
            };
            int detailsWidth = columns - 24;
            String[] details = {
                    title,
                    Styles.statusItem.render("Terminal coding agent"),
                    welcomeField("Model", model, detailsWidth, false),
                    welcomeField("Folder", workDir, detailsWidth, true),
                    Styles.prompt.render("/help") + Styles.statusItem.render("  Explore commands")
            };
            for (int i = 0; i < cat.length; i++) {
                String gutter = " ".repeat(17 - cells(cat[i])) + Styles.separator.render("│") + "   ";
                out.append(panelRow(cat[i] + gutter + details[i], Styles.separator));
            }
        }
        return out.append(closePanel(Styles.separator)).toString();
    }

    private static String welcomeField(String label, String value, int width, boolean keepEnd) {
        String prefix = "%-8s".formatted(label);
        int available = Math.max(0, width - cells(prefix));
        int overflow = cells(value) - available;
        String clipped = keepEnd && overflow > 0
                ? Truncate.truncateLeft(value, overflow + 1, "…")
                : fit(value, available);
        return Styles.bannerLabel.render(prefix)
                + (keepEnd ? Styles.bannerPath : Styles.bannerModel).render(clipped);
    }

    String composer(String draft, boolean running) {
        if (columns < 14) {
            String line = running ? "Working…" : draft.substring(draft.lastIndexOf('\n') + 1);
            return fit(Styles.prompt.render("❯ ") + line, columns) + "\n";
        }
        var frame = running ? Styles.separator : Styles.promptBorder;
        var out = new StringBuilder(openPanel(running ? "Working" : "Prompt", frame));
        if (running) {
            out.append(panelRow(Styles.statusItem.render("Input paused while CodePaw replies"), frame));
        } else if (draft.isEmpty()) {
            String placeholder = columns >= 48 ? "Ask CodePaw to work on this project…" : "Ask CodePaw…";
            out.append(panelRow(Styles.prompt.render("❯ ")
                    + Styles.placeholder.render(placeholder), frame));
        } else {
            int lineWidth = columns - 6;
            String cursor = Styles.composerCursor.render("▏");
            String[] lines = HardWrap.hardWrap(draft + cursor, lineWidth, true).split("\n", -1);
            int start = Math.max(0, lines.length - (rows < 19 ? 2 : 4));
            for (int i = start; i < lines.length; i++) {
                String marker = i == 0 ? Styles.prompt.render("❯ ")
                        : (i == start ? Styles.statusItem.render("↑ ") : "  ");
                out.append(panelRow(marker + lines[i], frame));
            }
        }
        return out.append(closePanel(frame)).append('\n').toString();
    }

    String status(PermissionMode mode, String model, boolean mcpConnecting, long teammates) {
        String label = switch (mode) {
            case DEFAULT -> "Ask to edit or run";
            case ACCEPT_EDITS -> "Auto accept edits";
            case PLAN -> "Plan mode";
            case BYPASS -> "Approvals off";
        };
        var style = switch (mode) {
            case DEFAULT -> Styles.modeDefault;
            case ACCEPT_EDITS -> Styles.modeAcceptEdits;
            case PLAN -> Styles.modePlan;
            case BYPASS -> Styles.modeBypass;
        };
        String left = fit("  " + style.render("◈ " + label), columns);
        int available = columns - cells(left) - 2;
        if (available < 5) {
            return row(left);
        }
        String mcp = mcpConnecting ? Styles.modePlan.render("MCP connecting") : "";
        String team = teammates > 0
                ? Styles.statusItem.render(teammates + (teammates == 1 ? " teammate" : " teammates"))
                : "";
        String divider = Styles.statusBar.render("  ·  ");
        String right = fit(mcp, available);
        if (available >= cells(right) + cells(divider) + cells(team) + 12 && !team.isEmpty()) {
            right += right.isEmpty() ? team : divider + team;
        }
        if (!model.isBlank()) {
            String prefix = right.isEmpty() ? "" : divider;
            int modelWidth = available - cells(right) - cells(prefix);
            if (modelWidth >= 5) {
                right += prefix + Styles.bannerModel.render(fit(model, modelWidth));
            }
        }
        if (right.isEmpty()) {
            return row(left);
        }
        return row(left + " ".repeat(columns - cells(left) - cells(right) - 1) + right);
    }

    String hints(String... hints) {
        StringBuilder out = new StringBuilder("  ");
        for (String hint : hints) {
            String separator = out.length() == 2 ? "" : Styles.statusBar.render("  ·  ");
            if (cells(out.toString() + separator + hint) > columns) {
                if (out.length() == 2) out.append(Styles.statusItem.render(fit(hint, columns - 2)));
                break;
            }
            out.append(separator).append(Styles.statusItem.render(hint));
        }
        return row(out.toString());
    }

    int menuRows() {
        return Math.clamp(rows - 12, 1, 8);
    }

    String menuHeading(String title) {
        return row("  " + Styles.selectLabel.render(fit(title, columns - 2)));
    }

    String choice(String label, String detail, boolean selected) {
        String marker = selected ? Styles.selectedItem.render("  ▸ ") : "    ";
        int available = columns - 4;
        String shown = fit(label, available);
        var style = selected ? Styles.selectedItem : Styles.bannerPath;
        String row = marker + style.render(shown);
        int labelWidth = Math.max(15, cells(shown)) + 2;
        if (!detail.isEmpty() && available > labelWidth + 5) {
            row += " ".repeat(labelWidth - cells(shown))
                    + Styles.statusItem.render(fit(detail, available - labelWidth));
        }
        return row(row);
    }

    String permission(String tool, String description, String[] options, int cursor) {
        var out = new StringBuilder(openPanel("Permission required", Styles.permBorder));
        int lineWidth = Math.max(1, columns - 4);
        out.append(panelRow(Styles.brandTitle.render(fit(tool, lineWidth)), Styles.permBorder));
        for (String line : HardWrap.hardWrap(description == null ? "" : description, lineWidth, true).split("\n")) {
            out.append(panelRow(Styles.permDim.render(line), Styles.permBorder));
        }
        out.append(panelRow("", Styles.permBorder));
        for (int i = 0; i < options.length; i++) {
            String option = "▸ " + options[i];
            String text = i == cursor
                    ? Styles.selectedItem.render(option)
                    : Styles.statusItem.render("  " + options[i]);
            out.append(panelRow(text, Styles.permBorder));
        }
        return out.append(closePanel(Styles.permBorder)).append('\n').toString();
    }

    String transcriptText(String text) {
        int indent = columns >= 10 ? 2 : 0;
        var lines = wrapRows(text, columns - indent);
        return " ".repeat(indent) + String.join("\n" + " ".repeat(indent), lines);
    }

    List<String> screenRows(String text) {
        if (text.isEmpty()) return List.of();
        String body = text.endsWith("\n") ? text.substring(0, text.length() - 1) : text;
        return wrapRows(body, columns);
    }

    private static List<String> wrapRows(String text, int width) {
        var wrapper = new TextWrapper();
        var lines = new ArrayList<String>();
        for (String line : text.split("\n", -1)) {
            if (cells(line) <= width) {
                lines.add(line);
            } else {
                int indent = Math.min(line.length() - line.stripLeading().length(), width / 3);
                String pad = " ".repeat(indent);
                for (String part : wrapper.wrap(line.substring(indent), width - indent, true).split("\n", -1)) {
                    lines.add(pad + part);
                }
            }
        }
        return lines;
    }

    String paint(String view) {
        StringBuilder out = new StringBuilder();
        for (String line : view.split("\n", -1)) {
            if (!out.isEmpty()) out.append('\n');
            out.append(line).append(" ".repeat(Math.max(0, terminalColumns - cells(line))));
            out.append("\033[K");
        }
        return out.toString();
    }

    private String openPanel(String title, Style frame) {
        if (columns < 4) return "";
        String tab = title.isEmpty() ? "" : " " + fit(title, columns - 6) + " ";
        String edge = "╭─" + tab;
        return frame.render(edge + "─".repeat(Math.max(0, columns - cells(edge) - 1)) + "╮") + "\n";
    }

    private String panelRow(String content, Style frame) {
        if (columns < 5) return fit(content, columns) + "\n";
        String inner = fit(content, columns - 4);
        String pad = " ".repeat(Math.max(0, columns - 3 - cells(inner)));
        return frame.render("│") + " " + inner + pad + frame.render("│") + "\n";
    }

    private String closePanel(Style frame) {
        if (columns < 4) return "";
        return frame.render("╰" + "─".repeat(columns - 2) + "╯");
    }

    private String row(String text) {
        String visible = fit(text, columns);
        return visible + " ".repeat(columns - cells(visible)) + "\n";
    }

    static int cells(String value) {
        return TextWidth.measureCellWidth(value);
    }

    static String fit(String value, int width) {
        return width <= 0 ? "" : Truncate.truncate(value, width, "…");
    }
}
