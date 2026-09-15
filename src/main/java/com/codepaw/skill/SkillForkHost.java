// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com


package com.codepaw.skill;

import com.codepaw.conversation.Message;

import java.util.List;

/**
 * Extends {@link SkillHost} with the ability to run an isolated sub-agent.
 * Implemented by the TUI layer (which owns the LLM client + agent
 * constructor) and passed into {@link SkillExecutor#executeFork}.
 */
public interface SkillForkHost extends SkillHost {

    String runSubAgent(String body, List<Message> seed, List<String> allowedTools, String model);

    List<Message> snapshotParentMessages();
}

