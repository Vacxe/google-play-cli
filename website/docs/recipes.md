---
title: Recipes
sidebar_position: 6
---

# Recipes

The examples assume that `PLAYSTORE_SERVICE_ACCOUNT_JSON_FILE` and `APP_PACKAGE_NAME` are set
(see [Configuration](./configuration.md)).

## Find the latest version code on a track

```shell
google-play-cli tracks get --track production | jq '[.releases[].versionCodes[] | tonumber] | max'
```

## Increase a staged rollout

```shell
google-play-cli tracks update --track production --version-code 42 --status inProgress --user-fraction 0.5
```

## Upload a mapping file with a release

```shell
edit_id=$(google-play-cli edit create)
google-play-cli bundles upload --edit-id "$edit_id" --bundle app-release.aab
google-play-cli deobfuscation-files upload --edit-id "$edit_id" --version-code 42 --deobfuscation mapping.txt
google-play-cli tracks update --edit-id "$edit_id" --track internal --version-code 42 --status completed
google-play-cli edit commit --edit-id "$edit_id"
```

## Update a store listing

```shell
google-play-cli listings patch --language en-US --short-description "The fastest way to ship"
```

## Replace phone screenshots

```shell
edit_id=$(google-play-cli edit create)
google-play-cli images delete-all --edit-id "$edit_id" --language en-US --image-type phoneScreenshots
for f in screenshots/*.png; do
  google-play-cli images upload --edit-id "$edit_id" --language en-US --image-type phoneScreenshots --image "$f"
done
google-play-cli edit commit --edit-id "$edit_id"
```

## Share a build with internal app sharing

```shell
google-play-cli internal-app-sharing-artifacts upload-bundle --bundle app-debug.aab | jq -r '.downloadUrl'
```

## Reply to recent low-rated reviews

```shell
google-play-cli reviews list |
  jq -r '.reviews[]? | select(.comments[0].userComment.starRating <= 2) | .reviewId' |
  while read -r id; do
    google-play-cli reviews reply --review-id "$id" --reply-text "Sorry about that! Please contact support@example.com"
  done
```

## Create a closed testing track

```shell
google-play-cli tracks create --track qa-team
google-play-cli testers update --track qa-team --google-group qa@example.com
```

## Pass a parameter that has no option

`--parameters` adds any query parameter to the request. For example, ask the API for a partial response:

```shell
google-play-cli tracks list --parameters '{"fields":"tracks(track)"}'
```
