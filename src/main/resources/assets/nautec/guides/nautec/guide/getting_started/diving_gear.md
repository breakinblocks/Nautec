---
navigation:
  title: Diving Suit and Oxygen
  icon: nautec:diving_helmet
  position: 10
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:brown_polymer
  - nautec:diving_chestplate
  - nautec:diving_helmet
  - nautec:diving_leggings
  - nautec:diving_boots
  - nautec:air_bottle
---

# <Color id="light_purple">Diving Suit and Oxygen</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="diving_helmet" scale="2"/>
  Wear the full four-piece suit to breathe underwater for up to ten minutes.
</Column>

With all four pieces on, the chestplate spends one second of stored air for each second underwater and keeps your air bar full. Once the tank is empty, your air drains normally.

The full suit lets you mine underwater as fast as on land, even while swimming or floating with no solid block beneath your feet.

The suit's armor is close to a full set of iron, and you can repair it with Copper Ingots.

***

## <Color id="gold">The Pieces</Color>

<Row>
  <ItemImage id="diving_helmet"/>
  ### <Color id="aqua">Diving Helmet</Color>
</Row>

Clears the underwater fog so you can see much further. This works on its own, without the rest of the suit.

<Recipe id="nautec:diving_helmet"/>

<Row>
  <ItemImage id="diving_chestplate"/>
  ### <Color id="aqua">Diving Chestplate</Color>
</Row>

A new chestplate comes with 10 minutes of air by default. Check its tooltip for the amount left. Underwater, bubbles above your hotbar show the tank level. Empty bubbles mean it's time to refill.

<Recipe id="nautec:diving_chestplate"/>

<Row>
  <ItemImage id="diving_leggings"/>
  ### <Color id="aqua">Diving Leggings and Boots</Color>
</Row>

Wear the leggings and boots along with the helmet and chestplate to use the air tank.

<Recipe id="nautec:diving_leggings"/>

<Recipe id="nautec:diving_boots"/>

***

## <Color id="gold">Filling the Tank</Color>

<Row>
  <ItemImage id="air_bottle"/>
  ### <Color id="aqua">Pressurized Air Bottle</Color>
</Row>

Right-click a bubble column with an empty Glass Bottle to fill it with pressurized air. Any bubble column works, from soul sand or from magma.

Surround the chestplate with eight Air Bottles in the crafting grid for a full ten-minute tank. You get the empty bottles back. Crafting makes a new chestplate and loses the old enchantments. If you want to keep those, refill by drinking instead.

<Recipe id="nautec:diving_chestplate_oxygen"/>

You can also drink a bottle while wearing the chestplate. Each bottle adds 2 minutes of air whenever the tank isn't full, up to the full 10 minutes. Drinking also makes you float upward for a few seconds.

### <Color id="aqua">Oxygen Fluid</Color>

The chestplate also supports oxygen fluid from other mods, such as Stellaris, Modern Industrialization, Mekanism (fluid) or Advanced Rocketry oxygen. Put it in any machine or tank slot that fills items with fluid. Each mB of oxygen adds one second of air, so around 600 mB fills an empty tank.

***

<Row>
  <ItemImage id="brown_polymer"/>
  ### <Color id="aqua">Brown Polymer</Color>
</Row>

The Diving Suit uses Brown Polymer. Craft it from Dried Kelp and Brown Dye, or find it in crates and geode barrels. You can use spare polymer for books or item frames. Check Brown Polymer’s Uses in JEI for other recipes.

<Recipe id="nautec:brown_polymer"/>

***

## <Color id="gold">With Stellaris</Color>

With Stellaris are Advanced Rocketry installed, you can wear the full Diving Suit on an airless planet. Outside a breathable area, the tank spends one second of air per second, and the bubbles above your hotbar show what's left. An Oxygen Distributor stops that drain while you're in range.

Drinking an Air Bottle while wearing a Stellaris space suit helmet with an oxygen module adds 120 mB of oxygen to the helmet, the same 2 minutes of air it gives the diving tank.

***

## <Color id="gold">Other Ways to Breathe</Color>

* The [Sea Scout](nautec:submarine/submarine.md) keeps everyone inside breathing while it has power.
* Holding thrust on the [Wave Jet](nautec:submarine/wave_jet.md) stops your air bar draining.
* A full Stellaris or Advanced Rocketry space suit lets you breathe underwater while its helmet has oxygen.
* The Drowned Lungs augment keeps your air full whenever you're underwater: see [Mob Augments](nautec:laser_augmentation/mob_augments.md).
