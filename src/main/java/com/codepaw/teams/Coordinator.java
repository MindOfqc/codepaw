// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com


package com.codepaw.teams;

import java.util.Set;

/**
 * Coordinator mode restricts the Lead agent's tools to coordination-only.
 * When active, Lead can only use a limited set of tools.
 *
 * Four-phase workflow:
 * 1. Research: Lead explores the problem space
 * 2. Synthesis: Lead creates a plan and task decomposition
 * 3. Implementation: Lead spawns teammates to execute tasks
 * 4. Verification: Lead verifies results and resolves conflicts
 */
public final class Coordinator {

    private Coordinator() {}

    public static final Set<String> ALLOWED_TOOLS = Set.of(
            "Agent",
            "SendMessage",
            "TaskCreate",
            "TaskGet",
            "TaskList",
            "TaskUpdate",
            "TeamCreate",
            "TeamDelete",
            "ReadFile",
            "Glob",
            "Grep",
            "Bash"
    );

    public static boolean isCoordinatorTool(String name) {
        return ALLOWED_TOOLS.contains(name);
    }
}
