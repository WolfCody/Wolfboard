# WolfMeji companion integration

WolfBoard's in-app home screen includes a small animated companion based on the owner's supplied DZW wolfmeji v1.2 project and original wolf artwork.

## Included
- The owner's supplied paired wolf artwork, using the **left near-black Jack panel** (not the lighter right-hand variation), cropped to its non-transparent bounds and optimized to WebP while preserving the original drawing.
- An in-app-only Compose card styled with Wolfmeji's black, red, and monospace visual language.
- A lightweight Android View that animates walking, turning, bobbing, and a soft red aura behind the wolf (the glowing-eye overlay was removed in Stage 5).

## Explicitly excluded
- `OverlayService`, `WindowManager.TYPE_APPLICATION_OVERLAY`, `HitView`, touch-through windows, and overlay touch handling.
- Any foreground service, persistent notification, overlay settings, or special window access.
- All Wolfmeji audio/synth/asset-vault code, because the home-screen companion does not need it.

The companion is a normal child view inside the existing WolfBoard Activity. It does not declare or request any Android permissions. Its frame callback starts only while the view is attached and visible, and stops when the view is hidden or detached.
