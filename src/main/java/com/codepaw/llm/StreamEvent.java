// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com

package com.codepaw.llm;

import java.util.Map;

public sealed interface StreamEvent {

    record TextDelta(String text) implements StreamEvent {}

    record ThinkingDelta(String text) implements StreamEvent {}

    record ThinkingComplete(String thinking, String signature) implements StreamEvent {}

    record ToolCallStart(String toolId, String toolName) implements StreamEvent {}

    record ToolCallDelta(String text) implements StreamEvent {}

    record ToolCallComplete(String toolId, String toolName, Map<String, Object> arguments) implements StreamEvent {}

    record StreamEnd(String stopReason, int inputTokens, int outputTokens,
                     int cacheReadTokens, int cacheCreationTokens) implements StreamEvent {

        /** Cold-start / non-cache providers: usage carries no cache breakdown. */
        public StreamEnd(String stopReason, int inputTokens, int outputTokens) {
            this(stopReason, inputTokens, outputTokens, 0, 0);
        }
    }

    record Error(String message) implements StreamEvent {}
}
