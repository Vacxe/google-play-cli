---
title: GitHub Action
sidebar_position: 7
---

# GitHub Action

The [`vacxe/google-play-cli-kt`](https://github.com/marketplace/actions/google-play-console) action runs the CLI in its
[Docker image](./installation.md#docker). Use a ready-made **template** or write a **custom script**.

:::tip
Replace `@master` with a release tag for reproducible builds.
:::

## Inputs

| Input | Required | Description |
| --- | --- | --- |
| `service-account-json` | yes | Service account JSON as plain text. Store it as a secret |
| `package-name` | yes | Application package name |
| `template` | no | Template name. Default `custom-script` |
| `custom-script` | no | Script to run when `template` is `custom-script` |
| `version-code` | template | Version code of the APK or bundle |
| `track` | no | Target track. Default `internal` |
| `path-to-apk` | template | Path to the APK |
| `path-to-bundle` | template | Path to the bundle |
| `path-to-mapping` | template | Path to the deobfuscation mapping file |
| `changes-not-sent-for-review` | no | `true` to commit with `changesNotSentForReview` |
| `status` | no | Release status: `draft`, `inProgress`, `halted` or `completed` |
| `user-fraction` | no | Rollout fraction between 0 and 1, for `inProgress` and `halted` |

## Custom script

The script runs with the credentials and package name already exported, and `jq` is available.

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    custom-script: 'google-play-cli bundles list | jq'
```

## Templates

### apk-upload

Uploads an APK, assigns it to a track and commits.

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    template: apk-upload
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    version-code: ${{ github.run_number }}
    path-to-apk: app/build/outputs/apk/release/app-release.apk
    track: internal
    status: draft
```

### bundles-upload

Uploads an Android App Bundle, assigns it to a track and commits.

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    template: bundles-upload
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    version-code: ${{ github.run_number }}
    path-to-bundle: app/build/outputs/bundle/release/app-release.aab
    track: internal
    status: draft
```

### deobfuscation-files-upload

Uploads a ProGuard/R8 mapping file for an existing version.

```yaml
- uses: vacxe/google-play-cli-kt@master
  with:
    template: deobfuscation-files-upload
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.my.app
    version-code: ${{ github.run_number }}
    path-to-mapping: app/build/outputs/mapping/release/mapping.txt
```

Templates live in [`github-action/templates`](https://github.com/Vacxe/google-play-cli/tree/master/github-action/templates).
Contributions are welcome.
