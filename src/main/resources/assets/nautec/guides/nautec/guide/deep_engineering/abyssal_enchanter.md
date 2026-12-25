---
navigation:
  title: Abyssal Enchanter
  icon: nautec:abyssal_enchanter
  position: 16
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:abyssal_enchanter
---

# <Color id="light_purple">Abyssal Enchanter</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="abyssal_enchanter" scale="2"/>
  Choose an enchantment for a book or item with a reagent, then supply liquid experience and a laser beam.
</Column>

## <Color id="gold">Placing It</Color>

Leave a 3x3 space two blocks tall, centered on the block you place the Enchanter in. It can form underwater. If you break any part, the whole Enchanter and its contents will drop.

When enchanting starts, the ring animates, lifting and turning as the pillar's core lights up and then a column of light rises over the pedestal.

***

## <Color id="gold">Enchanting</Color>

1. Put a book, or any item that can take the enchantment, in the top slot.
2. Choose a reagent for the lower slot. Quartz gives Sharpness, redstone gives Efficiency, and obsidian gives Unbreaking. Check **Laser Enchanting** in JEI for the others.
3. Pick the level with the arrows in the screen. It starts at the highest level.
4. Fill the tank with liquid experience, then aim a beam at any outside face of any block of the Enchanter.

Each level uses one set of reagents, so Sharpness V takes five times as much quartz as Sharpness I. Take the finished book or item from the output. If it already had a lower level of that enchantment, you'll get the level you picked.

If more than one enchantment uses the same reagent, the **»** button switches between them.

***

## <Color id="gold">Overenchanting</Color>

The Enchanter can go up to five levels past an enchantment's normal max, so Sharpness can reach X. Raise the level past the max with the arrows and the level shows in gold.

Total AP and liquid experience rise with the level as usual, and each level past the normal max multiplies both by four on top of that. In practice each extra level costs about five to seven times as much as the one before. Sharpness X takes over 8,000 times as much as Sharpness V.

| Sharpness | Experience points | Total AP |
|---|---|---|
| V | 1,089 | 250,000 |
| VI | 7,588 | 1,728,000 |
| VII | 49,952 | 10,976,000 |
| VIII | 289,472 | 65,536,000 |
| IX | 1,681,152 | 373,248,000 |
| X | 8,878,080 | 2,048,000,000 |

The minimum beam strength keeps rising on its usual curve, but the reagent cost stays at the normal maximum.

For the top levels, run several [Confined Spawners](nautec:laser_chemistry/confined_spawner.md) on strong beams and collect their experience in a large tank.

Only items can be overenchanted. With a book in the top slot the level stops at the normal max, so put the sword, pickaxe, or armor piece itself in the Enchanter.

***

## <Color id="gold">Liquid Experience</Color>

The tank holds about 2.1 million buckets. Fill it with Experience Algae or a compatible liquid experience from another mod. Each 20 mB counts as one experience point. You can pipe any excess back out.

***

## <Color id="gold">Beam Power</Color>

An enchantment has two costs in AP:

* The minimum **beam** strength needed to start enchanting.
* The **total** AP needed to finish the enchantment. A beam stronger than the minimum finishes sooner.

Both rise steeply with the level and with how rare the enchantment is. Sharpness I needs a 10 AP beam, Sharpness V a 250 AP beam and 250,000 AP in total, and Thorns III a 720 AP beam. Treasure enchantments such as Mending cost double. The screen and JEI show the exact figures.

***

## <Color id="gold">Purity</Color>

At beam purity **3.0** or higher, you'll get the enchantment and level you picked. The lower the purity, the more likely one of these changes becomes.

* The level can drift, usually down by one and sometimes up by one.
* It can become a different enchantment that fits the same item.
* It can give you the enchantment you picked plus a random extra one at level I.

Below purity **0.5**, you might also get a curse. You'll keep the book or item either way. Check the screen for your beam's stability.

***

## <Color id="gold">Crafting</Color>

<Recipe id="nautec:abyssal_enchanter"/>

If your pack disables an enchantment here, it won't appear in JEI or turn up as a low-purity result. 