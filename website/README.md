# Documentation website

Source of https://vacxe.github.io/google-play-cli/, built with [Docusaurus](https://docusaurus.io/).

```shell
npm ci
npm start        # local dev server with live reload
npm run build    # production build into ./build
```

## Command reference

`docs/commands/*.md` is generated from the CLI's `--help` output. Do not edit it by hand: change the help text in
`Commands.kt`, then regenerate from the repository root:

```shell
./gradlew installDist
node website/scripts/generate-cli-reference.mjs build/install/google-play-cli/bin/google-play-cli
```

The deploy workflow (`.github/workflows/docs.yaml`) regenerates the reference before every build, so the published
site always matches `master`.
