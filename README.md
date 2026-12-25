<p align="center">
  <img src="website/static/img/logo.svg" width="96" height="96" alt="Google Play CLI logo">
</p>

<h1 align="center">Google Play CLI</h1>

<p align="center">
  <b>Script anything the Google Play Developer API can do, straight from your terminal or CI.</b>
</p>

<p align="center">
  <a href="https://github.com/Vacxe/google-play-cli/releases/latest"><img src="https://img.shields.io/github/v/release/Vacxe/google-play-cli?color=01875f&label=release" alt="Latest release"></a>
  <a href="https://github.com/Vacxe/google-play-cli/actions/workflows/ci.yaml"><img src="https://github.com/Vacxe/google-play-cli/actions/workflows/ci.yaml/badge.svg" alt="CI"></a>
  <a href="https://vacxe.github.io/google-play-cli/"><img src="https://github.com/Vacxe/google-play-cli/actions/workflows/docs.yaml/badge.svg" alt="Docs"></a>
  <a href="https://github.com/marketplace/actions/google-play-console"><img src="https://img.shields.io/badge/GitHub%20Action-marketplace-2088FF?logo=githubactions&logoColor=white" alt="GitHub Action"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Vacxe/google-play-cli?color=blue" alt="License"></a>
</p>

<p align="center">
  <a href="https://vacxe.github.io/google-play-cli/"><b>📖 Documentation</b></a> ·
  <a href="#-quick-start">Quick start</a> ·
  <a href="#-github-action">GitHub Action</a> ·
  <a href="https://vacxe.github.io/google-play-cli/commands/apk">Command reference</a> ·
  <a href="https://vacxe.github.io/google-play-cli/recipes">Recipes</a>
</p>

---

```shell
$ google-play-cli bundles upload --edit-id "$edit_id" --bundle app-release.aab
$ google-play-cli tracks update --edit-id "$edit_id" --track production \
    --version-code 42 --status inProgress --user-fraction 0.1 \
    --release-notes "en-US=Faster startup and bug fixes"
$ google-play-cli edit commit --edit-id "$edit_id"
```

`google-play-cli` is a **transparent** command line wrapper around the official
[Google Play Developer API](https://developers.google.com/android-publisher/api-ref) Java library.
Every command maps to an API method and prints the response as JSON, ready for `jq`.

## ✨ Why

Most publishing tools hide the API behind their own logic. Build system plugins tie distribution to your build, and
upload actions stop at "upload an APK". **Google Play CLI keeps the API visible**: if the Play Developer API can do it,
you can script it, and you can try every step locally before it runs in CI.

| | |
| --- | --- |
| 🔍 **Transparent** | One command per API method. No hidden upload logic, JSON in and out |
| 🧩 **Independent of your build** | Works with any build system and any CI. Reusable pipelines, no Gradle configuration cost |
| 🚀 **Beyond uploads** | Releases and staged rollouts, store listings, screenshots, testers, reviews, orders, in-app products and more |
| 🧪 **Test locally first** | The same CLI runs on your laptop, in Docker and in GitHub Actions |
| 📦 **Ready to run** | Homebrew, release binaries, a Docker image with `jq`, and a GitHub Action with templates |

## 📥 Installation

**Homebrew**

```shell
brew tap vacxe/tap
brew install vacxe/tap/googleplaycli
```

**Docker** (includes `jq`)

```shell
docker pull ghcr.io/vacxe/google-play-cli:<VERSION>   # or vacxe/google-play-cli:<VERSION>
```

**Release binaries**: download `google-play-cli.tar` from the [latest release](https://github.com/Vacxe/google-play-cli/releases/latest)
(requires Java 8+).

See [Installation](https://vacxe.github.io/google-play-cli/installation) for details and building from source.

## 🚀 Quick start

**1. Create a service account.** Create a service account and JSON key in Google Cloud, enable the Google Play
Android Developer API, then invite the account in Play Console under **Users and permissions**.
[Step-by-step guide](https://vacxe.github.io/google-play-cli/configuration)

**2. Point the CLI at it.**

```shell
export PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE="/path/to/service_account.json"
# or: export PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT="$(cat service_account.json)"
export APP_PACKAGE_NAME="com.my.app"
```

**3. Run commands.**

```shell
google-play-cli tracks list | jq '.tracks[].track'
```

**4. Publish a release.** Group changes in an edit and commit them together:

```shell
edit_id=$(google-play-cli edit create)

google-play-cli bundles upload  --edit-id "$edit_id" --bundle app-release.aab
google-play-cli tracks update   --edit-id "$edit_id" --track internal --version-code 42 --status completed
google-play-cli edit validate   --edit-id "$edit_id"
google-play-cli edit commit     --edit-id "$edit_id"
```

> [!TIP]
> Without `--edit-id`, a command runs in a temporary edit of its own. Read-only commands discard it, and commands
> that change something commit it immediately:
> ```shell
> google-play-cli tracks update --track production --version-code 42 --status halted
> ```
> Read [Edits and publishing](https://vacxe.github.io/google-play-cli/edits) before using one-shot writes in automation.

## 🤖 GitHub Action

Use a ready-made template:

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    template: bundles-upload            # or apk-upload, deobfuscation-files-upload
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    version-code: ${{ github.run_number }}
    path-to-bundle: app/build/outputs/bundle/release/app-release.aab
    track: internal
    status: draft
```

Or run your own script, with credentials already set up and `jq` available:

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    custom-script: |
      google-play-cli tracks get --track production | jq '.releases'
```

All inputs and templates: [GitHub Action docs](https://vacxe.github.io/google-play-cli/github-action).

## 🧠 AI agent skill

Let Claude Code, Codex or Antigravity drive releases for you. One command installs the
[google-play-cli skill](https://vacxe.github.io/google-play-cli/ai-agents) for every agent on your machine:

```shell
curl -fsSL https://vacxe.github.io/google-play-cli/install-skills.sh | sh
```

Then ask: *"Promote the latest internal build to production at 5%."* The agent checks the current state first and
asks before any user-facing change.

In Claude Code you can also install it as a plugin:

```text
/plugin marketplace add Vacxe/google-play-cli
/plugin install google-play-cli@google-play-cli
```

## 🧭 What you can do

| Area | Commands |
| --- | --- |
| **Edits** | [`edit`](https://vacxe.github.io/google-play-cli/commands/edit): create, validate, commit, get, delete |
| **Artifacts** | [`bundles`](https://vacxe.github.io/google-play-cli/commands/bundles) · [`apk`](https://vacxe.github.io/google-play-cli/commands/apk) · [`deobfuscation-files`](https://vacxe.github.io/google-play-cli/commands/deobfuscation-files) · [`expansion-files`](https://vacxe.github.io/google-play-cli/commands/expansion-files) · [`internal-app-sharing-artifacts`](https://vacxe.github.io/google-play-cli/commands/internal-app-sharing-artifacts) |
| **Releases** | [`tracks`](https://vacxe.github.io/google-play-cli/commands/tracks): staged rollouts, release notes, closed testing tracks · [`testers`](https://vacxe.github.io/google-play-cli/commands/testers) · [`country-availability`](https://vacxe.github.io/google-play-cli/commands/country-availability) |
| **Store presence** | [`listings`](https://vacxe.github.io/google-play-cli/commands/listings) · [`images`](https://vacxe.github.io/google-play-cli/commands/images) · [`details`](https://vacxe.github.io/google-play-cli/commands/details) · [`data-safety`](https://vacxe.github.io/google-play-cli/commands/data-safety) |
| **Users & money** | [`reviews`](https://vacxe.github.io/google-play-cli/commands/reviews) · [`orders`](https://vacxe.github.io/google-play-cli/commands/orders) · [`in-app-products`](https://vacxe.github.io/google-play-cli/commands/in-app-products) |
| **Device targeting** | [`device-tier-configs`](https://vacxe.github.io/google-play-cli/commands/device-tier-configs) |

Run `google-play-cli <command> --help` for any command, or browse the
[command reference](https://vacxe.github.io/google-play-cli/commands/apk).

## ⚙️ Configuration

| Environment variable | Purpose |
| --- | --- |
| `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE` / `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT` | Service account key, as a path or as content |
| `APP_PACKAGE_NAME` | Default package name |
| `PLAYSTORE_CONNECTION_TIMEOUT` | Network timeout as an ISO-8601 duration (default `PT2M`; e.g. `PT6M` for large uploads) |
| `PLAYSTORE_PROXY_HOST` / `PLAYSTORE_PROXY_PORT` | HTTP proxy, plus optional `PLAYSTORE_PROXY_USERNAME` / `PLAYSTORE_PROXY_PASSWORD` |

Every variable has a matching command line option. See [Configuration](https://vacxe.github.io/google-play-cli/configuration).

## 🤝 Contributing

Issues and pull requests are welcome, from new commands to new GitHub Action
[templates](github-action/templates).

```shell
./gradlew test installDist                        # build and test the CLI
./build/install/google-play-cli/bin/google-play-cli --help
cd website && npm ci && npm start                  # work on the docs
```

The documentation is built with [Docusaurus](https://docusaurus.io/) from [`website/`](website) and deployed to
GitHub Pages on every push to `master`. The command reference is generated from the CLI's `--help` output; see
[website/README.md](website/README.md).

## 📄 License

Licensed under the [Apache License, Version 2.0](LICENSE).
