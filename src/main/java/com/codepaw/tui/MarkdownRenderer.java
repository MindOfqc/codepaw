// 来源：公众号@小林coding
// 后端八股网站：xiaolincoding.com
// Agent网站：xiaolinnote.com
// 简历模版：jianli.xiaolinnote.com

package com.codepaw.tui;

import com.williamcallahan.tui4j.compat.bubbletea.lipgloss.Style;
import com.williamcallahan.tui4j.compat.x.ansi.HardWrap;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MarkdownRenderer {
    private static final Style BOLD = Style.newStyle().bold(true);
    private static final Style ITALIC = Style.newStyle().italic(true);
    private static final Style LINK = Style.newStyle().underline(true);
    private static final Pattern HEADING = Pattern.compile("^#{1,6} +");
    private static final Pattern NUMBERED_ITEM = Pattern.compile("^\\d+\\. ");
    private static final Pattern INLINE = Pattern.compile(
            "`([^`]+)`|\\*\\*(.+?)\\*\\*|(?<![*])\\*(.+?)\\*(?![*])|\\[([^]]+)]\\(([^)]+)\\)");

    private MarkdownRenderer() {}

    public static String render(String markdown, int width) {
        if (markdown == null || markdown.isEmpty()) return "";
        int columns = Math.max(1, width);
        var out = new StringBuilder();
        boolean inCodeBlock = false;

        for (String line : markdown.split("\\R", -1)) {
            if (line.startsWith("```")) {
                if (inCodeBlock) {
                    out.append(rule("  └", columns)).append('\n');
                } else {
                    String language = line.substring(3).trim();
                    String label = TerminalLayout.fit(language, columns - 8);
                    out.append(rule(label.isEmpty() ? "  ┌" : "  ┌─ " + label + " ", columns)).append('\n');
                }
                inCodeBlock = !inCodeBlock;
            } else if (inCodeBlock) {
                String content = line.replace("\t", "    ");
                for (String segment : HardWrap.hardWrap(content, Math.max(1, columns - 4), true).split("\n", -1)) {
                    out.append(Styles.separator.render("  │ ")).append(segment).append('\n');
                }
            } else {
                out.append(renderParagraph(line, columns)).append('\n');
            }
        }
        return out.toString();
    }

    private static String renderParagraph(String line, int columns) {
        var heading = HEADING.matcher(line);
        if (heading.find()) {
            return "  " + Styles.aiMarker.render(line.substring(heading.end()));
        }
        if (line.equals("---") || line.equals("***")) {
            return rule("  ", columns);
        }
        if (line.startsWith("- ") || line.startsWith("* ")) {
            return "  " + Styles.toolDone.render("•") + " " + renderInline(line.substring(2));
        }
        var item = NUMBERED_ITEM.matcher(line);
        if (item.find()) {
            return "  " + Styles.prompt.render(item.group()) + renderInline(line.substring(item.end()));
        }
        if (line.startsWith("> ")) {
            return Styles.separator.render("  │ ") + ITALIC.render(line.substring(2));
        }
        return line.isBlank() ? "" : "  " + renderInline(line);
    }

    private static String rule(String prefix, int width) {
        String start = TerminalLayout.fit(prefix, width);
        return Styles.separator.render(start + "─".repeat(Math.max(0, width - TerminalLayout.cells(start))));
    }

    private static String renderInline(String text) {
        return INLINE.matcher(text).replaceAll(match -> {
            String styled;
            if (match.group(1) != null) styled = Styles.bannerModel.render(match.group());
            else if (match.group(2) != null) styled = BOLD.render(match.group(2));
            else if (match.group(3) != null) styled = ITALIC.render(match.group(3));
            else styled = LINK.render(Styles.bannerModel.render(match.group(4)));
            return Matcher.quoteReplacement(styled);
        });
    }
}
