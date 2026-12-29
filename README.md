<img src="src/main/resources/assets/baseless/icon.png" width="96" alt="">

# Baseless

[Türkçe](README.tr.md)

Minecraft turns stone, dirt, grass, sand and many other blocks at random, and moves flowers and bamboo a little inside their block. That randomness comes from nothing but the coordinates, so anyone with a picture or a video of your base can search for the one place in the world that looks like it.

Baseless mixes the coordinates with a secret before the game uses them. The world looks as varied as in vanilla, but it no longer says where you are. The secret is made anew every time the game starts and is never saved.

![The same patch of grass in vanilla and with Baseless, seen from above, with an arrow for the direction of every block](docs/blocks.png)

*The same 12 × 8 blocks of grass from above, drawn with the game's texture and the directions the mod really gives them.*

## Why it matters

Every block can lie in four directions, so every block you can see leaves only a quarter of the places. About 28 blocks are enough to be left with one spot in the whole world, and a single picture of a meadow shows hundreds.

![Number of places in the world that fit a picture, against the number of blocks read from it](docs/places.png)

*Worked out for a world of 60 million × 60 million blocks when the height is known.*

## In numbers

| | Vanilla | Baseless |
|---|---|---|
| Base found in 200 simulated hunts | **200** | **0** |
| Blocks that agree with the real place | 100% | 25%, the same as guessing |
| Hunt with a real screenshot | found, 54 of 54 blocks fit | not found, 16 of 53 fit |

- **Covered**: all 38 blocks that the game turns or varies at random, and all 39 that it moves
- **Cost**: about 40 nanoseconds for each block that is drawn, less than 0.2 ms for a full 16 × 16 × 16 section
- **Collision**: the same as vanilla in every state of every block, checked by a test

The simulated hunts search 2,000 × 2,000 blocks for a picture of 30 blocks. For the screenshot, the directions were read from the pixels of the grass.

## What it hides

- **Turned blocks**: all of them, including bamboo, chorus plants, fire, lily pads, sea pickles and turtle eggs, and blocks that fall or are pushed by a piston
- **Moved plants**: flowers, grass, bamboo, dripstone and every other plant that does not stand in the middle of its block
- **Clouds**: their pattern repeats and tells where in it you are
- **Swamp grass**: its light and dark patches
- **Rain and snow**: how fast every column falls and where its pattern starts
- **Banners**: the moment in their wave

It works inside the game and not as a resource pack, so no other pack and no server can undo it. Sodium is supported.

## What it does not hide

- Bedrock. Its pattern comes from the world seed, so it can be searched for if the seed is known.
- The world border. If its size is known, the distance to the wall gives away one coordinate.
- The F3 screen, maps, and the shape of the land itself.

Bamboo and dripstone are drawn in the middle of their block, but you still bump into them where the server has them, up to a quarter of a block to each side. Anything else would make the server pull you back.

## Settings

Open Baseless in [Mod Menu](https://modrinth.com/mod/modmenu):

| | |
|---|---|
| **Like vanilla** | As mixed as vanilla, without giving anything away. The default. |
| **All the same way** | No block is turned, and plants stand in the middle. |
| **Off** | Plain vanilla. |

Without Mod Menu, set `look` in `config/baseless.json` to `natural`, `same` or `off`.

## Installing

Needs Fabric and [Fabric API](https://modrinth.com/mod/fabric-api), for Minecraft 26.3 or 26.4. Only you need it, the server does not.

## Building

```
gradlew build            Minecraft 26.3
gradlew build -Pmc=26.4.1
```

The jar is in `build/<version>/libs`. Needs Java 25.

## Licence

[MIT](LICENSE)
