// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com

package com.codepaw.toolresult;

/**
 * One transcript line: a single replacement decision made by
 * {@link ToolResultBudget#apply}, suitable for jsonl persistence so
 * {@link ContentReplacementLifecycle#reconstruct} can rebuild state on
 * resume.
 */
public record ContentReplacementRecord(String kind, String toolUseId, String replacement) {

    public static final String KIND_TOOL_RESULT = "tool-result";

    public static ContentReplacementRecord toolResult(String toolUseId, String replacement) {
        return new ContentReplacementRecord(KIND_TOOL_RESULT, toolUseId, replacement);
    }
}

