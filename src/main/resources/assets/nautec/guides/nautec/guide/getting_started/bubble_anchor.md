---
navigation:
  title: Bubble Anchor
  icon: nautec:bubble_anchor
  position: 17
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:bubble_anchor
  - nautec:bubble_capsule
---

# <Color id="light_purple">Bubble Anchor</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bubble_anchor" scale="2"/>
  The Bubble Anchor clears a 15 x 15 x 15 cube of water so you can build underwater on dry ground.
</Column>

Fuel the anchor and it holds back the water so you can walk, mine, and build inside the cube. Water outside can't flow in. Look for the faint ring of bubbles marking its edge.

The field will remove kelp, seagrass, and bubble columns and drains waterlogged blocks. You can place blocks in the cleared space.

***

## <Color id="gold">Fuel</Color>

Put fuel in its slot. You can also load fuel with a hopper or pipe.

| Fuel | Time |
|---|---|
| Dried Kelp Block | 2 minutes |
| Sea Pickle | 30 seconds |
| Dried Kelp | 12 seconds |
| Kelp | 6 seconds |

Check the bar beside the slot to see how much fuel is left. You'll get a warning 10 seconds before the last fuel runs out.

***

## <Color id="gold">When the Field Ends</Color>

If you switch the anchor off or let it run out of fuel, you'll see the field collapse from the edges inward. If you break the anchor, the whole field will collapse at once.

The **Ends as** button chooses what fills the space you left open:

* Water: the sea comes back into every space you didn't build in. Anything you built stays.
* Air: the space stays empty. Use this once you've walled your room in, so it stays dry for good. If you leave it open, the sea outside flows back in by itself.

Use the **Cube** button to position the field. Centered puts the anchor in the middle. On top puts the field above the anchor, useful when it's sitting on the sea floor.

***

## <Color id="gold">Laser Power</Color>

Aim at least 20 AP into any face to keep the anchor running without fuel. The field lasts another 2 seconds after the beam cuts out. Higher purity widens it.

| Purity | Field |
|---|---|
| below 1.5 | 15 x 15 x 15 |
| 1.5 | 17 x 17 x 17 |
| 2.0 | 21 x 21 x 21 |
| 2.5 | 25 x 25 x 25 |

For a large dry dock, keep the anchor powered with a [Prismarine Crystal](laser_power.md) beam. Its purity is enough for the largest field.

<RecipeFor id="bubble_anchor"/>

***

## <Color id="gold">Bubble Capsule</Color>

<Row>
  <ItemImage id="bubble_capsule"/>
  ### <Color id="aqua">For When You Are Out of Air</Color>
</Row>

Use this single-use capsule with your head underwater. It'll refill your air bar and clear a 5 x 5 x 5 pocket around your head for 30 seconds.

The pocket works like a small anchor field where water outside stays out, and anything you build inside stays when you turn it off or the field ends. Five seconds before it collapses you get a warning, then water comes back into every space that was left open. Placing a block where your head was when you used it ends the pocket early.

<RecipeFor id="bubble_capsule"/>
