# CodePaw

> A terminal AI coding agent built with Java 21, with an end-to-end implementation you can study from model calls to tools, permissions, and multi-agent workflows.

[简体中文](README.md) · English

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Gradle](https://img.shields.io/badge/Gradle-8.13-02303A?logo=gradle&logoColor=white)

![CodePaw terminal interface](docs/screenshots/codepaw-terminal.png)

CodePaw runs in your terminal and organizes the coding-agent loop as a complete Java project: receive a request, call a model, run tools, inspect results, and ask for approval when needed.

## Command demo

The main screenshot shows the command picker opened by typing <code>/</code>. Both images were captured from CodePaw running locally with a placeholder model; no model API requests were sent.

Run <code>/help</code> for command descriptions. The screenshot below shows the real terminal output from that command:

![CodePaw help command](docs/screenshots/codepaw-help.png)

## Features

- **Model conversations**: Anthropic, OpenAI, and OpenAI-compatible protocols with streaming terminal interaction.
- **Local tools**: Read, edit, write, search, and Shell tools for coding tasks.
- **Permission controls**: Default approval, accept-edits, plan, and explicit bypass modes.
- **Extensions**: MCP servers, Skills, and Hooks.
- **Context management**: Conversation history, compaction, memory, and session resume.
- **Collaborative execution**: Implementations for SubAgents, Worktrees, and Agent Teams.

## Quick start

### Requirements

- Java 21 or later
- Gradle Wrapper is included; a separate Gradle installation is not required
- An ANSI 256-color terminal is recommended. Colors are disabled when `NO_COLOR` is set.

### 1. Configure a model provider

Create `.codepaw/config.yaml` at the project root and add your provider settings:

```yaml
providers:
  - name: compatible
    protocol: openai-compat
    base_url: https://api.example.com/v1
    api_key: replace-with-your-api-key
    model: your-model-name
```

Supported protocols are `anthropic`, `openai`, and `openai-compat`. Keep real API keys in your local config and out of Git.

### 2. Build and run

```bash
./gradlew shadowJar
java -jar build/libs/codepaw.jar
```

On Windows PowerShell:

```powershell
./gradlew.bat shadowJar
java -jar build/libs/codepaw.jar
```

### 3. Commands and tests

Enter `/help` after launch to browse commands. Run the test suite with:

```bash
./gradlew test
```

## Package map

| Package | Responsibility |
| --- | --- |
| `com.codepaw.tui` | Terminal UI, input handling, message and status rendering |
| `com.codepaw.agent`, `conversation`, `prompt` | Agent loop, conversation state, and prompt assembly |
| `com.codepaw.llm`, `tool`, `mcp`, `skill` | Model protocols, local tools, and extensions |
| `com.codepaw.permission`, `plan`, `hook` | Tool approval, plan mode, and lifecycle hooks |
| `com.codepaw.compact`, `memory`, `session`, `history` | Context handling and session data |
| `com.codepaw.subagent`, `task`, `worktree`, `teams` | Delegation, task coordination, and isolated collaboration |

See the [architecture notes](docs/ARCHITECTURE.md) for the module overview.

## Development

Build the executable JAR:

```bash
./gradlew shadowJar
```

Run all tests:

```bash
./gradlew test
```

## Project scope

CodePaw is intended for learning and exploring agent engineering. Model services, MCP servers, and local tools depend on your configuration and environment.
