---
name: google-play-cli
description: Publishes and manages Android apps on Google Play with the google-play-cli command-line tool. Uploads AAB and APK files, releases them to internal, alpha, beta or production tracks, controls staged rollouts (increase, halt, resume), and edits release notes, store listings, screenshots and testers. Also reads and replies to reviews, manages in-app products and orders, and shares builds through internal app sharing. Use when the user wants to ship, promote, roll out or inspect a Google Play release or Play Console data from a terminal or CI. Don't use for building the app (Gradle), for iOS or App Store Connect, or for Firebase App Distribution.
---

# google-play-cli

`google-play-cli` wraps the Google Play Developer API (Android Publisher v3). Every command prints the API response as
JSON on stdout. The full option list for each command is in [references/commands.md](references/commands.md), and
multi-step procedures are in [references/workflows.md](references/workflows.md). Read those files only when you need
them. You can always check a single command with `google-play-cli <group> <command> --help`.

## 1. Check the setup

Run these checks before the first API call in a session:

```shell
command -v google-play-cli && google-play-cli version
command -v jq    # the recipes use jq to read responses
# Report whether the variables are set, never their values
for v in PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT APP_PACKAGE_NAME; do
  if [ -n "$(printenv "$v")" ]; then echo "$v=set"; else echo "$v=unset"; fi
done
```

- **CLI missing:** suggest `brew install vacxe/tap/googleplaycli` on macOS and Linux. Without Homebrew, suggest the
  release tarball (needs Java 8+) or the Docker image `ghcr.io/vacxe/google-play-cli:<version>`. Install only when the
  user agrees.
- **Credentials missing:** the CLI needs a Google Cloud service account JSON key.
  - The service account must be invited in Play Console (Users and permissions), with access to the app.
  - The Google Play Android Developer API must be enabled in its Cloud project.
  - Point to the key with `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE`, or `-cf <path>`. On CI, pass the JSON itself with
    `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT`.
  - Set only one of the two: the CLI rejects both together.
- **Package name:** set it with `APP_PACKAGE_NAME`, or pass `-p com.example.app` to each command. If it's unknown,
  look for `applicationId` in `app/build.gradle(.kts)`.

## 2. Safety rules

Play changes reach real users, and several of them cannot be undone.

1. **Never expose the service account key.** Don't open, read, print or log the key file by any means (shell or file
   tools). Don't paste it into commands or commit it. Refer to it only by path or by environment variable.
2. **Read before you write.** Run `tracks get --track <track>` (or the matching `get`/`list` command) and show the
   current state before you change it.
3. **Confirm every write except internal testing.** Show the exact command and wait for the user's approval before any
   command that changes something. There are only two exceptions, once the user has asked for them: uploads and
   releases to the `internal` track, and internal app sharing uploads. Writes that need approval include:
   - releases to `alpha`, `beta`, `production` or custom tracks;
   - starting, widening, halting or completing a rollout;
   - listings, details, images, testers and the data safety form;
   - review replies (they are public);
   - creating, changing or deleting in-app products (prices);
   - refunds and refund reviews.
4. **Know what commits.** Without `--edit-id`, a write command creates a temporary edit and **commits it right away**,
   so the change goes live at once. Read commands discard their temporary edit. To group several changes, or to check
   them before they go live, use an explicit edit:

   ```shell
   edit_id=$(google-play-cli edit create) || { echo "$edit_id"; exit 1; }
   google-play-cli <write command> --edit-id "$edit_id" ...
   google-play-cli edit validate --edit-id "$edit_id"   # dry run
   google-play-cli edit commit --edit-id "$edit_id"     # goes live
   # or abandon it: google-play-cli edit delete --edit-id "$edit_id"
   ```

   `edit validate`, `edit commit`, `edit get` and `edit delete` always need `--edit-id`.
5. **One open edit at a time.** Committing any edit can invalidate the other open edits of the app. Don't mix one-shot
   writes with a pipeline that holds an `--edit-id`.
6. **`tracks update` and `tracks patch` rebuild the release.** The CLI sends only the fields you pass, so the release
   name and notes are cleared unless you pass them again. When you change the status or fraction of an existing
   release, carry them over as shown in section 4.
7. **Irreversible or destructive options:**
   - `testers update` without `-g` removes every tester group of the track. Use `testers get` first and pass all
     the groups to keep.
   - `--in-app-update-priority` cannot change after the rollout starts.
   - `orders refund --revoke` ends the user's access at once.
   - A version code that was used once can never be uploaded again.
   - `images delete-all` and `listings deleteAll` remove every item in their scope.

## 3. Output and errors

- Responses go to stdout as JSON, so you can pipe them to `jq`. Warnings go to stderr. `edit create` prints only the
  edit id.
- Exit codes:
  - `0`: success.
  - `1`: invalid input or an unexpected error.
  - `2`: the API rejected the request.
- **Errors are printed to stdout too.** Check the exit code before you parse output or use a captured value. In
  `x=$(google-play-cli ... | jq ...)` the exit code is jq's, so a failure shows up as `null`. Capture first, then
  check, then parse:

  ```shell
  out=$(google-play-cli bundles upload --edit-id "$edit_id" --bundle app.aab) || { echo "$out"; exit 1; }
  version_code=$(printf '%s' "$out" | jq -r '.versionCode')
  ```

- When the exit code is `2`, read `.error.message` from the output and explain it to the user.
- Add `--debug true` for a full stack trace.
- `--parameters '{"key":"value"}'` passes any API query parameter that has no dedicated option.

Common API errors:

| Message contains | Meaning and fix |
| --- | --- |
| `The caller does not have permission` / 403 | The service account isn't invited in Play Console, lacks permission for this app, or the API isn't enabled |
| `Package not found` | Wrong package name, or the app doesn't exist yet. The API cannot create apps; create the app in Play Console first |
| `APK specifies a version code that has already been used` | Bump `versionCode` and rebuild |
| `changesNotSentForReview` | Retry the commit, or the one-shot write, with `--changes-not-sent-for-review true` |
| `This Edit has been deleted` / edit not found | The edit expired or another commit invalidated it. Create a new edit and repeat the steps |
| `Only releases with status draft may be created on draft app` | The app was never published. Release with `--status draft`, then finish in Play Console |
| Timeouts on upload | Set `PLAYSTORE_CONNECTION_TIMEOUT=PT6M` (ISO-8601 duration, default `PT2M`) |

## 4. Core tasks

The track names are `internal`, `alpha` (closed testing), `beta` (open testing) and `production`, plus any custom
closed testing track. Release statuses are `draft`, `inProgress` (staged rollout, needs `--user-fraction`), `halted`
and `completed`.

```shell
# What is live on each track
google-play-cli tracks list | jq '.tracks[] | {track, releases: [.releases[]? | {name, status, versionCodes, userFraction}]}'
```

**Upload a bundle and release it to internal testing** (no approval needed once asked):

```shell
edit_id=$(google-play-cli edit create) || { echo "$edit_id"; exit 1; }
out=$(google-play-cli bundles upload --edit-id "$edit_id" --bundle app-release.aab) || { echo "$out"; exit 1; }
version_code=$(printf '%s' "$out" | jq -r '.versionCode')
google-play-cli tracks update --edit-id "$edit_id" --track internal \
  --version-code "$version_code" --status completed --release-notes "en-US=Bug fixes" &&
  google-play-cli edit commit --edit-id "$edit_id"
```

**Change a staged rollout** (widen, halt, resume or complete) while keeping the release's version codes, name, notes and update
priority.

Each tool call runs in a new shell, so variables from one call are gone in the next. The write step therefore reads
the release again and stops if it isn't found.

1. Show the current release and the planned change, then wait for approval:

   ```shell
   google-play-cli tracks get --track production | jq '.releases[]? | {name, versionCodes, status, userFraction, releaseNotes}'
   ```

2. After approval, run this whole block in **one** call. Set `vc` and the status options:

   ```shell
   vc=42
   out=$(google-play-cli tracks get --track production) || { echo "$out"; exit 1; }
   release=$(printf '%s' "$out" | jq -c --arg vc "$vc" 'first(.releases[]? | select(.versionCodes | index($vc)))')
   [ -n "$release" ] || { echo "No release with version code $vc on production"; exit 1; }
   eval "set -- $(printf '%s' "$release" | jq -r '[(.versionCodes[] | "--version-code", .), (.name // empty | "--release-name", .), (.inAppUpdatePriority // empty | "--in-app-update-priority", tostring), (.releaseNotes[]? | "--release-notes", "\(.language)=\(.text)")] | map(@sh) | join(" ")')"
   google-play-cli tracks update --track production --status inProgress --user-fraction 0.2 "$@"
   # halt:     --status halted --user-fraction 0.2
   # complete: --status completed  (no --user-fraction)
   ```

   The CLI cannot set country targeting, so a release that uses it loses it. Change those releases in Play Console.

**Share a build with testers without a track:**

```shell
google-play-cli internal-app-sharing-artifacts upload-bundle --bundle app-debug.aab | jq -r '.downloadUrl'
```

Repeat `--version-code` for several artifacts in one release, and `--release-notes lang=text` for each language. Each
language may appear only once.

For promotion between tracks, release notes from files, mapping uploads, store listings, screenshots, testers, reviews
and CI usage, see [references/workflows.md](references/workflows.md).

## 5. How to work

- Prefer the user's existing CI setup when the repository has one. Search `.github/workflows` for `google-play-cli` or
  `Vacxe/google-play-cli`, and keep its conventions. For new pipelines, offer the GitHub Action
  `Vacxe/google-play-cli@<version>`; its inputs are in references/workflows.md. Use the latest release from
  https://github.com/Vacxe/google-play-cli/releases as the version.
- For a release, report the track, version code, status, rollout fraction and release name before and after the
  change.
- Quote values with spaces or shell characters (release notes, replies) in double quotes. For long text, read it from
  a file: `--release-notes "en-US=$(cat notes/en-US.txt)"`.
- After a write, verify it with a read (`tracks get`, `listings get`, ...) and show the result.
- Documentation: https://vacxe.github.io/google-play-cli/
