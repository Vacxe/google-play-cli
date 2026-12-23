---
title: Introduction
slug: /
sidebar_position: 1
---

# Google Play CLI

`google-play-cli` is a transparent command line wrapper around the official
[Google Play Developer API](https://developers.google.com/android-publisher/api-ref) Java library.
Every command maps to an API method, and every response is printed as JSON so you can pipe it into `jq`.

```shell
google-play-cli tracks list --package-name com.my.app | jq '.tracks[].track'
```

## Why

Most publishing tools hide the API behind their own logic:

- **Build system plugins** (for example the Gradle Play Publisher plugin) tie distribution to the build. Reusable CI
  chains become harder, and large projects pay the configuration cost on every run.
- **Upload-only actions** cover uploading an APK or bundle, and little else.

`google-play-cli` keeps the API visible. If the Play Developer API can do it, you can script it, and you can try every
step locally before putting it in CI.

## Ways to run it

| | |
| --- | --- |
| [Homebrew or release binaries](./installation.md) | Install the CLI on your machine or CI host |
| [Docker](./installation.md#docker) | A ready environment with the CLI and `jq` |
| [GitHub Action](./github-action.md) | Templates for common tasks, or your own script |

## Next steps

1. [Install the CLI](./installation.md)
2. [Set up a service account](./configuration.md)
3. [Publish your first release](./edits.md)
4. Browse the [command reference](./commands/apk.md)
