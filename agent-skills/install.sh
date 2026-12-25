#!/bin/sh
# Installs the google-play-cli agent skill for Claude Code, OpenAI Codex and Google Antigravity.
#
#   curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh
#   curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh -s -- --agent codex --project
#
# Run with --help for all options. All logic is inside main(), which runs on the last line, so a download that stops
# halfway does nothing.
set -eu
# zsh does not split unquoted words unless asked to
if [ -n "${ZSH_VERSION:-}" ]; then setopt shwordsplit; fi

REPO="Vacxe/google-play-cli"
SKILL="google-play-cli"

usage() {
  cat <<'EOF'
Install the google-play-cli skill for AI coding agents.

Usage: install.sh [options]

Options:
  -a, --agent NAME     claude, codex, antigravity or all. Repeat or comma-separate for several.
                       Default: every agent found on this machine, or all of them if none is found.
  -p, --project [DIR]  Install into a project (default: the current directory) instead of your home folder:
                       .claude/skills for Claude Code, .agents/skills for Codex and Antigravity.
  -r, --ref REF        Branch or tag to install from (default: master, or $GPC_SKILL_REF).
  -s, --source DIR     Install from a local skill folder instead of downloading it.
  -u, --uninstall      Remove the skill instead of installing it.
  -h, --help           Show this help.

Environment:
  GPC_SKILL_REF          Same as --ref.
  GPC_SKILL_ARCHIVE_URL  Download this .tar.gz instead of the GitHub archive (mirrors, testing).

Install locations (user scope):
  Claude Code   ~/.claude/skills/google-play-cli        ($CLAUDE_CONFIG_DIR is respected)
  Codex         ~/.agents/skills/google-play-cli
  Antigravity   ~/.gemini/config/skills/google-play-cli
EOF
}

say() { printf '%s\n' "$*"; }
fail() { printf 'error: %s\n' "$*" >&2; exit 1; }

add_agents() {
  for a in $(printf '%s' "$1" | tr ',' ' '); do
    case "$a" in
      claude | codex | antigravity) AGENTS="$AGENTS $a" ;;
      all) AGENTS="$AGENTS claude codex antigravity" ;;
      *) fail "unknown agent '$a' (use claude, codex, antigravity or all)" ;;
    esac
  done
}

# Prints the skills folder of an agent for the chosen scope.
skills_dir() {
  if [ "$SCOPE" = "project" ]; then
    case "$1" in
      claude) printf '%s' "$PROJECT_DIR/.claude/skills" ;;
      codex | antigravity) printf '%s' "$PROJECT_DIR/.agents/skills" ;;
    esac
  else
    case "$1" in
      claude) printf '%s' "${CLAUDE_CONFIG_DIR:-$HOME/.claude}/skills" ;;
      codex) printf '%s' "$HOME/.agents/skills" ;;
      antigravity) printf '%s' "$HOME/.gemini/config/skills" ;;
    esac
  fi
}

# Refuses to replace or remove a folder that is not this skill.
check_target() {
  if [ -L "$1" ]; then
    fail "$1 is a symbolic link; remove it yourself if you want to replace it"
  fi
  if [ -e "$1" ] && ! grep -qs "^name: $SKILL\$" "$1/SKILL.md"; then
    fail "$1 exists and is not the $SKILL skill; leaving it untouched"
  fi
}

install_to() {
  target="$1"
  check_target "$target"
  mkdir -p "$(dirname "$target")"
  if [ -e "$target" ] && [ "$(cd "$target" && pwd -P)" = "$SRC_REAL" ]; then
    fail "the source folder is the install target: $target"
  fi
  # Copy next to the target first, so a failed copy leaves the old install in place
  staging="$target.tmp.$$"
  rm -rf "$staging"
  cp -R "$SRC" "$staging" || { rm -rf "$staging"; staging=""; fail "could not copy the skill to $target"; }
  if [ -e "$target" ]; then
    rm -rf "$target"
    mv "$staging" "$target"
    staging=""
    say "Updated   $target"
  else
    mv "$staging" "$target"
    staging=""
    say "Installed $target"
  fi
}

uninstall_from() {
  target="$1"
  if [ -e "$target" ] || [ -L "$target" ]; then
    check_target "$target"
    rm -rf "$target"
    say "Removed $target"
  else
    say "Not installed: $target"
  fi
}

download() {
  url="${GPC_SKILL_ARCHIVE_URL:-https://codeload.github.com/$REPO/tar.gz/$REF}"
  say "Downloading $REPO@$REF ..."
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$url" -o "$TMP/source.tar.gz" || fail "download failed: $url"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$url" -O "$TMP/source.tar.gz" || fail "download failed: $url"
  else
    fail "curl or wget is required"
  fi
  mkdir "$TMP/source"
  tar -xzf "$TMP/source.tar.gz" -C "$TMP/source" || fail "could not unpack $url"
  skill_md="$(find "$TMP/source" -path "*/agent-skills/skills/$SKILL/SKILL.md" | head -n 1)"
  [ -n "$skill_md" ] || fail "$REF has no agent-skills/skills/$SKILL folder (the skill ships in releases after 1.0.0)"
  SRC="$(dirname "$skill_md")"
}

main() {
  REF="${GPC_SKILL_REF:-master}"
  AGENTS=""
  SCOPE="user"
  PROJECT_DIR=""
  ACTION="install"
  SOURCE=""

  while [ $# -gt 0 ]; do
    case "$1" in
      -a | --agent)
        [ $# -ge 2 ] || fail "$1 needs a value"
        add_agents "$2"; shift 2 ;;
      --agent=*) add_agents "${1#*=}"; shift ;;
      -p | --project)
        SCOPE="project"
        if [ $# -ge 2 ] && [ "${2#-}" = "$2" ]; then PROJECT_DIR="$2"; shift 2; else shift; fi ;;
      --project=*) SCOPE="project"; PROJECT_DIR="${1#*=}"; shift ;;
      -r | --ref)
        [ $# -ge 2 ] || fail "$1 needs a value"
        REF="$2"; shift 2 ;;
      --ref=*) REF="${1#*=}"; shift ;;
      -s | --source)
        [ $# -ge 2 ] || fail "$1 needs a value"
        SOURCE="$2"; shift 2 ;;
      --source=*) SOURCE="${1#*=}"; shift ;;
      -u | --uninstall) ACTION="uninstall"; shift ;;
      -h | --help) usage; exit 0 ;;
      *) fail "unknown option '$1' (see --help)" ;;
    esac
  done

  if [ "$SCOPE" = "project" ]; then
    PROJECT_DIR="${PROJECT_DIR:-$(pwd)}"
    [ -d "$PROJECT_DIR" ] || fail "project folder '$PROJECT_DIR' does not exist"
    PROJECT_DIR="$(cd "$PROJECT_DIR" && pwd)"
  else
    [ -n "${HOME:-}" ] || fail "HOME is not set; set it or use --project"
  fi

  if [ -z "$AGENTS" ]; then
    if [ -d "${CLAUDE_CONFIG_DIR:-${HOME:-/nonexistent}/.claude}" ] || command -v claude >/dev/null 2>&1; then
      AGENTS="$AGENTS claude"
    fi
    if [ -d "${HOME:-/nonexistent}/.codex" ] || command -v codex >/dev/null 2>&1; then
      AGENTS="$AGENTS codex"
    fi
    if [ -d "${HOME:-/nonexistent}/.gemini/antigravity" ] || [ -d "${HOME:-/nonexistent}/.gemini/config" ] ||
      command -v agy >/dev/null 2>&1 || command -v antigravity >/dev/null 2>&1; then
      AGENTS="$AGENTS antigravity"
    fi
    if [ -z "$AGENTS" ]; then
      say "No agent found on this machine, installing for all of them."
      AGENTS="claude codex antigravity"
    fi
  fi

  if [ "$ACTION" = "install" ]; then
    TMP="$(mktemp -d 2>/dev/null || mktemp -d -t gpc-skill)"
    staging=""
    trap 'rm -rf "$TMP" ${staging:+"$staging"}' EXIT
    trap 'exit 130' INT TERM
    if [ -n "$SOURCE" ]; then
      [ -f "$SOURCE/SKILL.md" ] || fail "$SOURCE has no SKILL.md"
      SRC="$SOURCE"
    else
      download
    fi
    SRC_REAL="$(cd "$SRC" && pwd -P)"
  fi

  # Agent names never contain spaces, so $AGENTS splits safely; paths are only ever used quoted.
  done_claude="" done_codex="" done_antigravity=""
  for agent in $AGENTS; do
    eval "already=\$done_$agent"
    [ -z "$already" ] || continue
    eval "done_$agent=1"
    # Codex and Antigravity share .agents/skills in a project: handle it once
    if [ "$SCOPE" = "project" ]; then
      case "$agent" in
        codex) [ -z "$done_antigravity" ] || continue; done_antigravity=1 ;;
        antigravity) [ -z "$done_codex" ] || continue; done_codex=1 ;;
      esac
    fi
    target="$(skills_dir "$agent")/$SKILL"
    if [ "$ACTION" = "install" ]; then install_to "$target"; else uninstall_from "$target"; fi
  done

  if [ "$ACTION" = "install" ]; then
    say ""
    say "Done. Start a new agent session (or run /skills reload in Antigravity) to load the skill."
    if ! command -v google-play-cli >/dev/null 2>&1; then
      say ""
      say "The google-play-cli command itself is not installed yet:"
      say "  brew install vacxe/tap/googleplaycli"
      say "  or see https://vacxe.github.io/google-play-cli/installation"
    fi
  fi
}

main "$@"
