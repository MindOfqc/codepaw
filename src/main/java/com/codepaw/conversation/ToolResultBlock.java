// 来源：公众号@开源社区
// 后端八股网站：example.com
// Agent网站：example.com
// 简历模版：jianli.example.com

package com.codepaw.conversation;

public record ToolResultBlock(String toolUseId, String content, boolean isError) {}
