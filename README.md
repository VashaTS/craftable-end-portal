# Custom End Portals

Fabric mod for Minecraft **26.2**. The project name is Custom End Portals. Craft your own End portal frames, light a custom portal with lava, travel to The End, and retarget a portal with an End Location Selector.

Vanilla End portal frames and vanilla End portals are unchanged.

## Requirements

- Minecraft 26.2
- Fabric Loader 0.19.5 or newer
- Fabric API
- Java 25

Cloth Config and Mod Menu are optional. The mod runs without them. If both are installed, Mod Menu can open a config screen for the maximum portal interior size (1–10, default 10). The same value lives in `config/craftableendportal.json`.

## Crafted End Portal Frame

This is a new block, not a recipe for the vanilla frame. The Eye of Ender is already in the recipe, so the placed frame always looks filled.

**Recipe** (unlocked after you have been inside a stronghold, the same trigger as the vanilla “Eye Spy” advancement):

```
End Rod          Eye of Ender     End Rod
End Stone Bricks End Crystal      End Stone Bricks
End Stone Bricks End Stone Bricks End Stone Bricks
```

- Pickaxe-mineable, hardness 40, blast resistance 1200, needs a diamond pickaxe.
- Breaking it without Silk Touch drops nothing. Silk Touch drops the frame.
- Placement is directional on all six faces, like a piston: `FACING` is the opposite of the direction you are looking, so the eye face points toward you.

## Portal shape

A valid portal is a rectangle of crafted frames around an empty interior from 1×1 up to the configured maximum (10×10 by default). **All four corners must be frames.**

Every frame in one portal must have the **same** facing:

- **Horizontal portal** (the ring lies flat): every frame faces **UP**, or every frame faces **DOWN**.
- **Vertical portal in the XY plane** (constant Z): every frame faces **NORTH**, or every frame faces **SOUTH**.
- **Vertical portal in the ZY plane** (constant X): every frame faces **EAST**, or every frame faces **WEST**.

Mixed facings, a missing corner, a hole in a side, or an interior larger than the configured maximum will not form a portal.

## Lighting and deactivation

Place a **lava source** anywhere in the interior of a complete, valid, otherwise empty frame (a lava bucket is the usual way). The lava source is consumed, any flowing lava in the interior is removed, the interior fills with Crafted End Portal blocks, and the portal spawn sound plays. If the frame is not valid, the lava stays.

The portal closes (portal blocks become air, lava is not returned) when:

- any solid block is placed into the interior, or
- any frame block that belongs to that portal is broken, corners included.

Breaking a stray frame, or a frame from another unlit structure, does not close a nearby lit portal.

Closing the portal clears any custom destination stored on its portal blocks.

### Lava reset

A lava bucket can be used on an active crafted portal, or lava can be placed into a portal cell. The portal blocks are removed, which clears the custom destination, and that lava source immediately relights the portal. The lava is consumed and the new portal blocks use the default destination, vanilla End spawn. The action bar shows “Portal destination reset”.

If the frame is no longer valid, the portal stays closed and the lava remains. In survival, the lava bucket becomes an empty bucket, same as normal lava placement.

## Teleport

Entities that enter a crafted portal are sent **to The End only**, from any dimension, including The End itself.

The default destination is the vanilla End spawn. Arrival uses the vanilla End platform at `(100, 49, 0)` area, so the dragon fight continues to work as vanilla. Vanilla End portals still handle the return trip and credits.

## End Location Selector

**Recipe:**

```
Purpur Block  Eye of Ender  Purpur Block
Purpur Block  Diamond       Purpur Block
              End Rod
```

Stack size 1.

- Right-click in the air or on a block **while in The End** to save your current block position. Right-click again to replace it.
- Outside The End it does nothing and shows “Only works in The End”.
- The tooltip shows the saved coordinates, or “No location saved”.
- Saving plays a chime and End Rod particles.

## Retargeting

Right-click a lit Crafted End Portal with a selector that has a saved location. That portal’s destination becomes the saved spot. The selector is not consumed. Vanilla End portals ignore the selector.

A green spiral vortex travels from your hand to the clicked portal, a sound plays, and the action bar shows the coordinates. Destinations are stored on the portal block entities and survive server restarts. Deactivating the portal clears that stored destination.

## Safety check

Before a custom teleport, the destination must have a solid block under the saved position, and the saved position plus the block above must be free, non-suffocating space. If that check fails, the portal is deactivated and the player is told why. The default vanilla spawn does not use this check, because the obsidian platform provides a floor.

## Portal blocks

Crafted End Portal blocks have no item form, emit light level 15, and have no collision.

## Building

```
./gradlew build
```

`./gradlew check` also runs portal-shape unit tests and a language-key parity check across `en_us`, `pl_pl`, `zh_cn`, `de_de`, and `fr_fr`.

## Guide book

Since 1.1.0 the mod adds a **Custom End Portals Guide** book. Right-click it to open an illustrated guide with a contents page, clickable links, Home and Back buttons, and crafting grids drawn with real item icons. It covers the Crafted End Portal Frame, building a portal, lighting and closing it, the End Location Selector, destinations and the configuration.

**Recipe** (shapeless, unlocked when you have an Eye of Ender): Book + Eye of Ender.

The guide book is also in the Custom End Portals creative tab. It is translated into English, Polish, Simplified Chinese, German and French.
