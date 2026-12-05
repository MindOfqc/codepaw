package com.codepaw.permission;

import com.codepaw.tool.impl.BashTool;
import com.codepaw.tool.impl.ReadFileTool;
import com.codepaw.tool.impl.WriteFileTool;
import com.codepaw.subagent.AgentTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static com.codepaw.permission.PermissionMode.Decision.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PermissionCheckerPlanTest {
    @Test
    void planModeOnlyWritesTheActivePlan(@TempDir Path root) {
        var checker = new PermissionChecker(PermissionMode.PLAN, root);
        Path plan = root.resolve(".codepaw/plans/current.md");
        checker.setPlanFilePath(plan.toString());
        var write = new WriteFileTool();

        assertEquals(ALLOW, checker.check(write, Map.of("file_path", plan.toString())).decision());
        assertEquals(ALLOW, checker.check(write, Map.of("file_path", ".codepaw/plans/current.md")).decision());
        assertEquals(DENY, checker.check(write, Map.of("file_path", root.resolve("src/Main.java").toString())).decision());
        assertEquals(DENY, checker.check(write, Map.of("file_path", root.resolve(".codepaw/plans/../other.txt").toString())).decision());
        assertEquals(DENY, checker.check(new BashTool(), Map.of("command", "echo unsafe > file")).decision());
        assertEquals(DENY, checker.check(new AgentTool(null, null, "openai", null), Map.of()).decision());
        assertEquals(ALLOW, checker.check(new ReadFileTool(), Map.of("file_path", root.resolve("src/Main.java").toString())).decision());
    }
}
