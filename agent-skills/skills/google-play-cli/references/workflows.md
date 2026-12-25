# google-play-cli workflows

The examples assume that `APP_PACKAGE_NAME` and a service account variable are set. See SKILL.md, section 1.
Before you run a write that users will see, follow the confirmation rules in SKILL.md, section 2.

## Contents

- [Release a bundle with a mapping file](#release-a-bundle-with-a-mapping-file)
- [Promote a version to another track](#promote-a-version-to-another-track)
- [Manage a staged rollout](#manage-a-staged-rollout)
- [Release notes from files](#release-notes-from-files)
- [Store listing and app details](#store-listing-and-app-details)
- [Replace screenshots](#replace-screenshots)
- [Testers and closed tracks](#testers-and-closed-tracks)
- [Reviews](#reviews)
- [In-app products](#in-app-products)
- [Orders and refunds](#orders-and-refunds)
- [CI and GitHub Actions](#ci-and-github-actions)
- [Inspect an app](#inspect-an-app)

## Release a bundle with a mapping file

```shell
# Stop at the first failure. Errors are printed on stdout, so check every captured value.
die() { printf '%s\n' "$1"; exit 1; }
edit_id=$(google-play-cli edit create) || die "$edit_id"
committed=""
trap '[ -n "$committed" ] || google-play-cli edit delete --edit-id "$edit_id" >/dev/null 2>&1' EXIT

out=$(google-play-cli bundles upload --edit-id "$edit_id" \
  --bundle app/build/outputs/bundle/release/app-release.aab) || die "$out"
version_code=$(printf '%s' "$out" | jq -r '.versionCode')
google-play-cli deobfuscation-files upload --edit-id "$edit_id" \
  --version-code "$version_code" --deobfuscation app/build/outputs/mapping/release/mapping.txt || exit 1
google-play-cli tracks update --edit-id "$edit_id" --track internal \
  --version-code "$version_code" --status completed --release-name "$(git describe --tags)" || exit 1
google-play-cli edit validate --edit-id "$edit_id" || exit 1
google-play-cli edit commit --edit-id "$edit_id" && committed=1
```

The `trap` deletes the edit if any step fails, so no half-finished edit stays open. The release goes to `internal`. For
any other track, get the user's approval before the `tracks update` and `edit commit` steps.

For a bundle over 100 MB that triggers an install-size warning, add `--ack-bundle-installation-warning`. For slow
uploads, set `PLAYSTORE_CONNECTION_TIMEOUT=PT6M`.

## Promote a version to another track

The version is already uploaded, so promotion is one `tracks update` on the target track.

**Step 1: read only.** Show the newest completed release on the source track and the current state of the target:

```shell
google-play-cli tracks get --track internal |
  jq '[.releases[]? | select(.status == "completed")] | max_by(.versionCodes | map(tonumber) | max) | if . == null then "none" else {name, versionCodes, releaseNotes} end'
google-play-cli tracks get --track production | jq '.releases[]? | {name, status, versionCodes, userFraction}'
```

**Step 2: stop.** Show the user the version, the notes and the target track, and propose a starting fraction (for
example 5%). Wait for approval.

**Step 3: write, in one call.** Shell variables don't survive between tool calls, so this block reads the source again,
checks that it is the version the user approved, and reuses its name, notes and update priority:

```shell
approved=42   # the version code the user approved in step 2
out=$(google-play-cli tracks get --track internal) || { echo "$out"; exit 1; }
release=$(printf '%s' "$out" | jq -c --arg vc "$approved" 'first(.releases[]? | select(.status == "completed" and (.versionCodes | index($vc))))')
[ -n "$release" ] || { echo "Version $approved is not a completed release on internal"; exit 1; }
eval "set -- $(printf '%s' "$release" | jq -r '[(.versionCodes[] | "--version-code", .), (.name // empty | "--release-name", .), (.inAppUpdatePriority // empty | "--in-app-update-priority", tostring), (.releaseNotes[]? | "--release-notes", "\(.language)=\(.text)")] | map(@sh) | join(" ")')"
google-play-cli tracks update --track production --status inProgress --user-fraction 0.05 "$@"
```

A newer version code on a track supersedes the older one there.

## Manage a staged rollout

Each change is a `tracks update` of the same release with a new status or fraction. Carry over the release name, notes
and update priority every time. Use the one-call snippet in SKILL.md, section 4.

| Goal | Status and fraction options |
| --- | --- |
| Check progress | `tracks get --track production \| jq '.releases[] \| {versionCodes, status, userFraction}'` |
| Widen | `--status inProgress --user-fraction 0.2` |
| Halt | `--status halted --user-fraction 0.2` (keep the current fraction) |
| Resume | `--status inProgress --user-fraction 0.2` |
| Finish | `--status completed` |

`--user-fraction` must be between 0 and 1, exclusive. A common schedule is 1%, 5%, 10%, 20%, 50% and then
`completed`. Before you widen a rollout, ask the user to check crash and ANR rates in Play Console or their crash
reporting tool.

## Release notes from files

The Play limit is 500 characters per language. A layout like `distribution/whatsnew/en-US.txt` maps cleanly. This
works in any POSIX shell:

```shell
set --
for f in distribution/whatsnew/*.txt; do
  [ -e "$f" ] || continue
  set -- "$@" --release-notes "$(basename "$f" .txt)=$(cat "$f")"
done
google-play-cli tracks update --track beta --version-code 42 --status completed "$@"
```

## Store listing and app details

```shell
google-play-cli listings get --language en-US
google-play-cli listings patch --language en-US --title "My App" \
  --short-description "Short pitch, up to 80 characters" --full-description "$(cat listing/en-US/full.txt)"
google-play-cli details get
google-play-cli details patch --contact-email support@example.com
```

`patch` changes only the fields you pass. `update` replaces the whole object, so fields you leave out are cleared.
Prefer `patch`.

## Replace screenshots

```shell
edit_id=$(google-play-cli edit create) || { echo "$edit_id"; exit 1; }
google-play-cli images delete-all --edit-id "$edit_id" --language en-US --image-type phoneScreenshots || exit 1
for f in screenshots/en-US/phone/*.png; do
  google-play-cli images upload --edit-id "$edit_id" --language en-US --image-type phoneScreenshots --image "$f" ||
    { google-play-cli edit delete --edit-id "$edit_id"; exit 1; }
done
google-play-cli edit commit --edit-id "$edit_id"
```

The image types are `featureGraphic`, `icon`, `phoneScreenshots`, `promoGraphic`, `sevenInchScreenshots`,
`tenInchScreenshots`, `tvBanner`, `tvScreenshots` and `wearScreenshots`.

## Testers and closed tracks

```shell
google-play-cli tracks create --track qa-team
google-play-cli testers get --track qa-team
# update replaces the groups: pass every group to keep
google-play-cli testers update --track qa-team --google-group qa@example.com --google-group beta@example.com
```

## Reviews

The API returns only reviews from the last 7 days that have a text comment.

```shell
google-play-cli reviews list --max-results 50 | jq '.reviews[]? | {reviewId, rating: .comments[0].userComment.starRating, text: .comments[0].userComment.text}'
google-play-cli reviews reply --review-id "<id>" --reply-text "Thanks for the report! Fixed in 4.2."
```

Replies are public and can be up to 350 characters. Draft the replies, show them to the user, and post only the ones
they approve. Page through results with `--token` from `.tokenPagination.nextPageToken`.

## In-app products

```shell
google-play-cli in-app-products list | jq '.inappproduct[]? | {sku, status}'
google-play-cli in-app-products get --sku premium_upgrade
```

Writes take a JSON file in the `InAppProduct` API format. Run `in-app-products insert --help` for the options. For
subscriptions and the newer one-time products, use Play Console. The CLI does not cover the `monetization` API.

## Orders and refunds

```shell
google-play-cli orders get --order-id GPA.1234-5678-9012-34567
google-play-cli orders refund --order-id GPA.1234-5678-9012-34567          # refund, keep access
google-play-cli orders refund --order-id GPA.1234-5678-9012-34567 --revoke # refund and revoke access
```

Refunds are irreversible. Confirm the order id and the `--revoke` choice with the user every time.

## CI and GitHub Actions

Store the JSON key as a CI secret. In GitHub Actions, the `Vacxe/google-play-cli` action takes it as
`service-account-json` and exports it as `PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT`. No file is written. Use the latest
release from https://github.com/Vacxe/google-play-cli/releases in place of `<version>`.

```yaml
- name: Release to internal
  uses: Vacxe/google-play-cli@<version>
  with:
    template: bundles-upload
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.example.app
    version-code: ${{ github.run_number }}  # must equal the bundle's versionCode
    path-to-bundle: app/build/outputs/bundle/release/app-release.aab
    track: internal
    status: completed

- name: Anything else
  uses: Vacxe/google-play-cli@<version>
  with:
    service-account-json: ${{ secrets.SERVICE_ACCOUNT_JSON }}
    package-name: com.example.app
    custom-script: |
      google-play-cli tracks get --track production | jq
```

| Template | Required inputs | Optional inputs |
| --- | --- | --- |
| `custom-script` (default) | `custom-script` | |
| `bundles-upload` | `version-code`, `path-to-bundle` | `track` (default `internal`), `status`, `user-fraction`, `changes-not-sent-for-review` |
| `apk-upload` | `version-code`, `path-to-apk` | `track` (default `internal`), `status`, `user-fraction`, `changes-not-sent-for-review` |
| `deobfuscation-files-upload` | `version-code`, `path-to-mapping` | `changes-not-sent-for-review` |

Every template needs `service-account-json`. The upload templates also require `package-name`, and `custom-script`
exports it when given. The upload templates put `version-code` on the
track, so it must match the uploaded file. In `custom-script`, the credentials and package name are already exported
and `jq` is available. Docs: https://vacxe.github.io/google-play-cli/github-action

With Docker:

```shell
docker run --rm -e PLAYSTORE_SERVICE_ACCOUNT_JSON_CONTENT -e APP_PACKAGE_NAME \
  -v "$PWD:/work" -w /work ghcr.io/vacxe/google-play-cli:<version> \
  google-play-cli bundles upload --bundle app-release.aab
```

## Inspect an app

These commands only read data:

```shell
google-play-cli tracks list
google-play-cli tracks list-releases --track production    # release history, outside an edit
google-play-cli bundles list | jq '[.bundles[]?.versionCode] | max'
google-play-cli listings list | jq '.listings[]? | {language, title}'
google-play-cli country-availability get --track production
google-play-cli testers get --track alpha
```
