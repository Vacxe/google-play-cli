---
title: Installation
sidebar_position: 2
---

# Installation

## Homebrew

```shell
brew tap vacxe/tap
brew install vacxe/tap/googleplaycli
```

## Release binaries

Each [GitHub release](https://github.com/Vacxe/google-play-cli/releases) has a `google-play-cli.tar`.
It needs a Java runtime (Java 8 or newer).

```shell
VERSION=1.0.0
wget "https://github.com/Vacxe/google-play-cli/releases/download/$VERSION/google-play-cli.tar"
tar -xvf google-play-cli.tar -C /usr/local
export PATH="$PATH:/usr/local/google-play-cli/bin"

google-play-cli version
```

## Docker

The image contains the CLI and [`jq`](https://jqlang.github.io/jq/) for processing responses.

```shell
# Docker Hub
docker pull vacxe/google-play-cli:<VERSION>
# GitHub Container Registry
docker pull ghcr.io/vacxe/google-play-cli:<VERSION>
```

```shell
docker run --rm \
  -e PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT="$(cat service_account.json)" \
  -e APP_PACKAGE_NAME=com.my.app \
  ghcr.io/vacxe/google-play-cli:<VERSION> \
  sh -c 'google-play-cli tracks list | jq'
```

## GitHub Action

See [GitHub Action](./github-action.md).

## From source

```shell
git clone https://github.com/Vacxe/google-play-cli.git
cd google-play-cli
./gradlew installDist
./build/install/google-play-cli/bin/google-play-cli --help
```
