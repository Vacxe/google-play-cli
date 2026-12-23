---
title: Configuration
sidebar_position: 3
---

# Configuration

## Service account

The CLI authenticates with a Google Cloud service account.

1. In [Google Cloud Console](https://console.cloud.google.com/), create a service account and a JSON key for it.
2. Enable the **Google Play Android Developer API** for that project.
3. In [Play Console](https://play.google.com/console), open **Users and permissions**, invite the service account
   email, and grant it access to your apps with the permissions your commands need.

:::caution
The JSON key gives access to your Play Console. Keep it out of version control and store it as a CI secret.
:::

## Credentials and package name

Pass the key and package name as options, or set environment variables once.

| Environment variable | Option | Description |
| --- | --- | --- |
| `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE` | `--config-file`, `-cf` | Path to the service account JSON file |
| `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT` | `--config-content`, `-cc` | The service account JSON itself |
| `APP_PACKAGE_NAME` | `--package-name`, `-p` | Application package name, for example `com.my.app` |

Set either the file or the content, not both.

```shell
export PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE="/path/to/service_account.json"
export APP_PACKAGE_NAME="com.my.app"

google-play-cli tracks list
```

:::tip
On CI, store the JSON as a secret and expose it as `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT`. No file is written to disk.
:::

## Network

| Environment variable | Description |
| --- | --- |
| `PLAYSTORE_CONNECTION_TIMEOUT` | Connect and read timeout as an ISO-8601 duration. Default `PT2M`. Increase it for large uploads, for example `PT6M` |
| `PLAYSTORE_PROXY_HOST` | Proxy host |
| `PLAYSTORE_PROXY_PORT` | Proxy port. The proxy is used only when both host and port are set |
| `PLAYSTORE_PROXY_USERNAME` | Proxy user, for authenticating proxies |
| `PLAYSTORE_PROXY_PASSWORD` | Proxy password |
| `PLAYSTORE_PROXY_TRUST_STORE` | Path to a trust store, for proxies that intercept TLS |
| `PLAYSTORE_PROXY_TRUST_STORE_PASSWORD` | Password of that trust store |
