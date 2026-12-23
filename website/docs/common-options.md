---
title: Common options
sidebar_position: 4
---

# Common options

Every command accepts these options. The [command reference](./commands/apk.md) lists only the options specific to
each command.

| Option | Description |
| --- | --- |
| `-cf, --config-file TEXT` | Service account JSON file path. Defaults to `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE` |
| `-cc, --config-content TEXT` | Service account JSON content. Defaults to `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT` |
| `-p, --package-name TEXT` | Package name, for example `com.my.app`. Defaults to `APP_PACKAGE_NAME` |
| `--debug true` | Print the full stack trace when the API returns an error |
| `--parameters JSON` | Extra request parameters as a JSON object, for example `{"key1":"value1"}`. Use it for API parameters that have no dedicated option. Values set here are applied last and override the typed options |
| `-h, --help` | Show help for the command |

## Output and exit codes

Responses are printed to stdout as JSON. Warnings go to stderr, so stdout stays safe to parse.

| Exit code | Meaning |
| --- | --- |
| `0` | Success |
| `1` | Invalid input or an unexpected error |
| `2` | The Play Developer API returned an error. Its JSON body is printed |
