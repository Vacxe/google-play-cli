---
title: Edits and publishing
sidebar_position: 5
---

# Edits and publishing

Changes to an app (uploads, tracks, store listings, images, testers) are grouped into an **edit**.
Nothing goes live until the edit is committed.

## Several changes in one edit

Create an edit, pass its id to each command with `--edit-id`, then commit it.

```shell
# 1. Create an edit
edit_id=$(google-play-cli edit create)

# 2. Upload the bundle
google-play-cli bundles upload --edit-id "$edit_id" --bundle app-release.aab

# 3. Put version 42 on the internal track
google-play-cli tracks update --edit-id "$edit_id" \
  --track internal --version-code 42 --status completed \
  --release-notes "en-US=Bug fixes and improvements"

# 4. Optional: check the edit without committing it
google-play-cli edit validate --edit-id "$edit_id"

# 5. Publish everything at once
google-play-cli edit commit --edit-id "$edit_id"
```

To abandon an edit, run `google-play-cli edit delete --edit-id "$edit_id"`.

## One-shot commands

Edit commands also work without `--edit-id`. The CLI then creates a temporary edit for that single call:

- **Read-only commands** (`list`, `get`) delete the temporary edit afterwards.
- **Commands that change something** (`upload`, `update`, `patch`, `delete`, ...) **commit** it straight away, so the
  change goes live in one step.
- If the change or the commit fails, the temporary edit is deleted.

```shell
# Halt a staged rollout, committed immediately
google-play-cli tracks update --track production --version-code 42 --status halted
```

:::caution
- `testers update` without `-g` clears every tester group of the track.
- Committing an edit can invalidate other edits that are open for the same app. Avoid one-shot writes while a pipeline
  holds an `--edit-id`.
:::

## Changes not sent for review

Some apps require changes to be committed with `changesNotSentForReview`, for example after a rejected update.
Pass `--changes-not-sent-for-review true` to `edit commit`, or to any one-shot write command.

## Releases

`tracks update` and `tracks patch` describe a single release:

| Option | Use |
| --- | --- |
| `--version-code` | Version code to release. Repeat it for several APKs or bundles |
| `--status` | `draft`, `inProgress` (staged rollout), `halted` or `completed` |
| `--user-fraction` | Rollout fraction between 0 and 1, for `inProgress` and `halted` |
| `--release-name` | Name shown in Play Console |
| `--release-notes` | `language=text`. Repeat for each language |
| `--in-app-update-priority` | 0 to 5. Cannot be changed after rollout |

```shell
# Staged rollout to 10% of users
google-play-cli tracks update --edit-id "$edit_id" --track production \
  --version-code 42 --status inProgress --user-fraction 0.1 \
  --release-name "4.2.0" \
  --release-notes "en-US=New onboarding" --release-notes "de-DE=Neues Onboarding"
```
