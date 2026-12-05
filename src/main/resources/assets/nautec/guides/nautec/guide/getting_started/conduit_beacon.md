---
navigation:
  title: Conduit Beacon
  icon: nautec:conduit_beacon
  position: 19
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:conduit_beacon
---

# <Color id="light_purple">Conduit Beacon</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="conduit_beacon" scale="2"/>
  A laser-powered Conduit that keeps mobs from spawning around your base.
</Column>

Build the frame like you would for a vanilla Conduit. Surround the beacon with water in a 3 x 3 x 3 space and use Prismarine, Prismarine Bricks, Dark Prismarine, or Sea Lanterns for the frame. It takes at least 16 frame blocks to activate. A full frame has 42.

The frame size sets how far Conduit Power reaches. Spawn prevention has its own radius.

* If you're in water or rain, a 16-block frame gives you Conduit Power within 32 blocks. A full frame reaches 96 blocks.
* The beacon prevents natural spawns of hostile, passive, and ambient mobs within 128 blocks horizontally. That protection extends all the way above and below the beacon. Spawners, spawn eggs, breeding, raids, and water creatures such as fish and squid aren't affected.

***

## <Color id="gold">Power</Color>

Leave a gap in the frame and aim the beam through it at the beacon. The beam counts as a frame block where it passes through, so you can still reach the full 96 blocks.

The beacon stores up to 5,000 AP and uses 50 AP per tick. A full store keeps it running for about 5 seconds after the beam stops. Any purity works.

A redstone signal on the beacon or on any of its frame blocks turns it off. Since the beacon is always surrounded by water, put a lever or a redstone line on a frame block.

Look at it through a <ItemLink id="prism_monocle"/> to see its status, frame size, reach, and stored power.

<RecipeFor id="conduit_beacon"/>
