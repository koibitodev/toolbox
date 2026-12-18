# Toolbox for Minecraft PE — Morphe Patches

Toolbox-only [Morphe](https://github.com/MorpheApp) patch bundle for `io.mrarm.mctoolbox`.

## Patches

<!-- PATCHES_START EXPANDED -->
> Toolbox for Minecraft PE 5.4.58 • 2 patches

| Patch | Description |
| --- | --- |
| Bypass Google Play Install Check | Makes Toolbox behave as if it was installed from Google Play. |
| Premium | Enables premium features by bypassing in-app purchase verification. |
<!-- PATCHES_END -->

## Download and usage

Builds produce a Morphe patch bundle in `patches/build/libs/*.mpp`. Releases provide the downloadable `.mpp` file.

Add the patch source to Morphe:
https://morphe.software/add-source?github=koibitodev/toolbox

Or use the repository URL: https://github.com/koibitodev/toolbox

## Build

Use JDK 21 and run:

```sh
./gradlew :patches:buildAndroid generatePatchesList --no-daemon
```

The generated `.mpp` is located under `patches/build/libs/`.

## License and attribution

See [LICENSE](LICENSE) and [NOTICE](NOTICE) for the inherited license and attribution. This repository is based on Morphe patches source code and has been reduced to Toolbox-specific patches.
