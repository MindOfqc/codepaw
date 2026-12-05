// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com


package com.codepaw.command;

import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Runtime context passed to command handlers, providing access to the current
 * application state (permission mode, token counts, model, etc.).
 */
public record CommandContext(
        String args,
        String workDir,
        String model,
        Supplier<String> permissionMode,
        IntSupplier toolCount,
        Supplier<int[]> tokenCount,
        Supplier<List<String>> memoryList,
        Runnable memoryClear,
        Supplier<String> sessionInfo,
        Supplier<String> sessionList,
        Supplier<List<String>> skillList,
        Supplier<String> mcpInfo
) {}

