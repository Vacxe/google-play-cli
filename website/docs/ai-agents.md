---
title: AI agent skill
sidebar_position: 8
---

# AI agent skill

The repository ships an [agent skill](https://github.com/Vacxe/google-play-cli/tree/master/agent-skills/skills/google-play-cli)
that teaches coding agents to use `google-play-cli`. It works with **Claude Code**, **OpenAI Codex** and
**Google Antigravity**. With the skill installed, you can ask an agent things like:

- "Upload `app-release.aab` and release it to internal testing with these notes."
- "Promote the latest internal build to production at 5%."
- "Our crash rate jumped, halt the production rollout."
- "Show the 1 and 2 star reviews from this week and draft replies."

The skill covers setup checks, the edit lifecycle, staged rollouts, listings, screenshots, testers, reviews, orders and
CI. It also sets safety rules: the agent reads the current state first, asks before production or user-visible
changes, and never prints the service account key.

## Install

One command installs the skill for every agent found on your machine:

```shell
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh
```

Options go after `sh -s --`:

```shell
# Only some agents
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh -s -- --agent claude,codex

# Into the current project, to commit it for your team
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh -s -- --project

# Pin a release tag (releases after 1.0.0 include the skill), or remove the skill
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh -s -- --ref <tag>
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh -s -- --uninstall
```

The script also lives in the repository at
[`agent-skills/install.sh`](https://github.com/Vacxe/google-play-cli/blob/master/agent-skills/install.sh). Read it
before you pipe it to a shell if you prefer.

| Agent | User install location | Project install location |
| --- | --- | --- |
| Claude Code | `~/.claude/skills/google-play-cli` | `.claude/skills/google-play-cli` |
| Codex | `~/.agents/skills/google-play-cli` | `.agents/skills/google-play-cli` |
| Antigravity | `~/.gemini/config/skills/google-play-cli` | `.agents/skills/google-play-cli` |

Start a new session after installing. In Antigravity, `/skills reload` also works.

### Claude Code plugin

The repository is also a Claude Code plugin marketplace. The plugin follows the repository, so `/plugin update` picks up
new versions of the skill:

```text
/plugin marketplace add Vacxe/google-play-cli
/plugin install google-play-cli@google-play-cli
```

### Codex skill installer

Codex can install the folder straight from GitHub:

```text
$skill-installer install https://github.com/Vacxe/google-play-cli/tree/master/agent-skills/skills/google-play-cli
```

## Use

The agent picks up the skill when a request is about Google Play releases. To call it explicitly, use
`/google-play-cli` in Claude Code and Antigravity, or `$google-play-cli` in Codex.

The skill does not contain credentials. Set `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE` and `APP_PACKAGE_NAME` in the
agent's environment (see [Configuration](./configuration.md)), or let the agent ask for them.

## Contents

| File | Purpose |
| --- | --- |
| `SKILL.md` | Setup checks, safety rules, output and errors, core release tasks |
| `references/workflows.md` | Promotion, rollouts, release notes, listings, screenshots, testers, reviews, orders, CI |
| `references/commands.md` | Every command and option. Generated from the CLI help, so it always matches the release |
| `agents/openai.yaml` | Display metadata for the Codex app |
