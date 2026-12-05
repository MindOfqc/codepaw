package com.codepaw.tool;

import com.codepaw.tool.impl.BashTool;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class BashToolTest {
    @BeforeAll
    static void requiresBash() {
        try {
            assumeTrue(new ProcessBuilder("bash", "-c", "exit 0").start().waitFor() == 0);
        } catch (Exception e) {
            assumeTrue(false, "bash is not available");
        }
    }

    @Test
    void drainsStderrWhileWaitingForStdout() {
        var result = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> new BashTool().execute(
                Map.of("command", "head -c 100000 /dev/zero >&2; printf done", "timeout", 5)));
        assertFalse(result.isError(), result.output());
        assertTrue(result.output().contains("done"));
    }

    @Test
    void stopsCommandsThatExceedTimeout() {
        var result = assertTimeoutPreemptively(Duration.ofSeconds(6), () -> new BashTool().execute(
                Map.of("command", "exec sleep 5", "timeout", 1)));
        assertTrue(result.isError());
        assertTrue(result.output().contains("timed out"));
    }
}
