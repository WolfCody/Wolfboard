# WolfBoard visual identity

WolfBoard's launcher and repository artwork uses the original wolf-signature illustration supplied by the project owner.

## Canonical artwork

- `docs/branding/wolfboard_wolf_signature_512.webp` is the square Wolf Red master artwork used for the repository and store-preview images.
- `ic_app_icon_wolf_foreground.webp` is the transparent, safe-area foreground for Android adaptive launcher icons.
- `ic_app_icon_wolf_monochrome.webp` is the single-color mask for Android themed icons.
- Density-specific mipmap XML aliases point to a single `drawable-nodpi` master, keeping every pre-adaptive launcher density and build variant consistent.

## Color

The launcher background is Wolf Red `#8B071D`, matching the established WolfBoard brand artwork. Stable, Beta, and Debug intentionally use the same wolf identity.

## Updating the artwork

Generate every launcher variant from the canonical source image. Keep the complete drawing inside the adaptive icon safe area and retain the monochrome mask so Android's themed icon mode works. Do not substitute generic icons or modify upstream source/license notices when refreshing branding.

The source illustration was supplied by the project owner; generated assets preserve the submitted drawing and red signature.
