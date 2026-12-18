# Toolbox for Minecraft PE — Morphe Patches

Toolbox-only [Morphe](https://github.com/MorpheApp) patches for `io.mrarm.mctoolbox` version 5.4.58.

## Patches

<!-- PATCHES_START EXPANDED -->
> Toolbox for Minecraft PE 5.4.58 • 3 patches

| Patch | Description |
| --- | --- |
| Bypass Google Play Install Check | Makes Toolbox behave as if Minecraft was installed from Google Play. |
| Custom Minecraft Package | Loads Minecraft from the configured application ID. |
| Premium | Existing premium patch. |
<!-- PATCHES_END -->

## Configure the Minecraft target

Edit [config.json](config.json) before building:

```json
{
  "mcpackage": "com.mojang.minecraftpe.morphe"
}
```

Use the exact package name of your installed, supported Minecraft clone.
Use `com.mojang.minecraftpe` to restore the original target. The value is compiled into the MPP; changing this file requires rebuilding and re-patching Toolbox. The patch redirects installed-app lookups, assets and native-library selection, and updates the Toolbox manifest package query. It does not rename Minecraft or change the supported Minecraft version list, Xbox identity, or game save locations.

For both Minecraft installations to coexist, install the old version under a different application ID. Test compatibility of the clone (including native libraries) before using important worlds.

## Build and use

Use JDK 21:

```sh
./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

The MPP is in `patches/build/libs/`. Alternatively, run **Build Toolbox patches** in GitHub Actions and download its artifact. The **Release** workflow publishes an MPP from a version branch such as `v1.2.3`.

Add the repository to Morphe using https://morphe.software/add-source?github=koibitodev/toolbox or import your built MPP. Select **Custom Minecraft Package** when patching Toolbox 5.4.58.

## License and attribution

See [LICENSE](LICENSE) and [NOTICE](NOTICE) for the inherited license and attribution.
