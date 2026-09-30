// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com


package com.codepaw.conversation;

import java.util.Map;

public record ToolUseBlock(String toolUseId, String toolName, Map<String, Object> arguments) {}
