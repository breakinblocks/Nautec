---
navigation:
  title: Atlantean Rifle
  icon: nautec:atlantean_rifle
  position: 5
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:atlantean_rifle
---

# <Color id="light_purple">Atlantean Rifle</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="atlantean_rifle" scale="2"/>
  Fire a continuous particle beam using the rifle's stored AP.
</Column>

Charge the rifle, then hold use and aim. After half a second, the beam will start hitting every 2 ticks. Its damage increases as long as you hold use.

***

## <Color id="gold">Damage and Power</Color>

Damage and power drain rise together over the first 10 seconds of continuous fire. If you release the trigger, both will return to their starting values.

| | At first | After 10 seconds |
|---|---|---|
| Damage per hit | 4 | 20 |
| Damage per second | 40 | 200 |
| AP per hit | 125 | 625 |
| AP per second | 1,250 | 6,250 |

* Each hit ignores the target's damage cooldown.
* The beam reaches 128 blocks. It passes through water, stops at the first solid block, and hits the first creature in its line.
* A full charge lasts about 164 seconds (roughly 2 minutes 45 seconds) of continuous fire. Short bursts consume less AP per hit, extending total firing time.
* If there isn't enough AP for the first hit, you'll see "The Atlantean Rifle has no charge". If the rifle runs dry mid-shot, the beam will cut out.

***

## <Color id="gold">Charging</Color>

A freshly crafted rifle is empty and holds up to 1,000,000 AP. Check the charge bar under the item or hover for the exact amount.

* Aim a beam at a <ItemLink id="charger"/> to recharge the rifle. A stronger beam will fill it faster, up to 20,000 AP/t.
* A <ItemLink id="prismatic_battery"/> worn in its Curios slot with its ability switched on charges the rifle from the battery's own store at up to 100 AP per tick.

***

## <Color id="gold">Enchantments</Color>

The rifle accepts Infinity and curses. Infinity halves the power drain, bringing continuous firing time to about 324 seconds (roughly 5 and a half minutes). With its low enchantability, it's easier to apply a book at an anvil.

With Apotheosis installed, the rifle counts as a bow for affixes and gems, and the bow stats apply to the beam:

* Draw speed shortens the charge before the beam fires. +50% draw speed charges it in two thirds of the time.
* Arrow velocity and arrow damage multiply the beam's damage. +50% arrow velocity is 1.5 times the damage.
* Protection pierce and shred ignore some of the target's Protection, and armor pierce and shred ignore some of its armor, scaling with the gem.
* Critical strike chance and damage apply to the beam as they do to any attack.

***

## <Color id="gold">Getting One</Color>

Craft the rifle with materials from the [Abyssal Pressure Forge](pressure_forge.md). For their recipes, see [Deep Materials](materials.md).

<Recipe id="nautec:atlantean_rifle"/>
