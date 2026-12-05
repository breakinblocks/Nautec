---
navigation:
  title: Reactor Upgrades
  icon: nautec:reactor_speed_upgrade
  position: 11
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:reactor_speed_upgrade
  - nautec:reactor_yield_upgrade
  - nautec:reactor_efficiency_upgrade
  - nautec:reactor_fusion_upgrade
---

# <Color id="light_purple">Reactor Upgrades</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="reactor_speed_upgrade" scale="2"/>
  Trade extra beam power for more items or longer-lasting nutrients.
</Column>

The [Bio Reactor](bio_reactor.md) has 2 upgrade slots, the [Industrial Bio Reactor](industrial_bio_reactor.md) 4. Fit one upgrade per slot in any combination. The bonuses apply to every colony and duplicates stack. Hoppers and pipes put upgrades only into these slots.

Check an upgrade's tooltip for its effect and the power multiplier in your pack.

***

## <Color id="gold">The Upgrades</Color>

<Row>
  <ItemImage id="reactor_speed_upgrade"/>
  ### <Color id="aqua">Reactor Speed Upgrade</Color>
</Row>

Each Speed Upgrade adds 50% of the reactor's base production speed and multiplies the power draw by 1.6. Two upgrades double the speed, and four triple it.

<Row>
  <ItemImage id="reactor_yield_upgrade"/>
  ### <Color id="aqua">Reactor Yield Upgrade</Color>
</Row>

Each upgrade adds one item per completed cycle. One upgrade gives 2 items, two give 3, and four give 5. Multiplies the power draw by 1.8. The colony's output slot needs room for the whole batch before a cycle can finish.

<Row>
  <ItemImage id="reactor_efficiency_upgrade"/>
  ### <Color id="aqua">Reactor Efficiency Upgrade</Color>
</Row>

Each Efficiency Upgrade cuts [nutrient buffer](colony_feeding.md) use by 25% of the remaining rate without slowing production. A nutrient that normally lasts a minute will last 80 seconds with one upgrade, 107 with two, or 190 with four. Each upgrade multiplies the required power by 1.2.

Speed and Yield Upgrades also save nutrients per item. The reactor feeds by time worked, so faster production gets more items from the same food. One Yield Upgrade doubles output for 1.8 times the power. One Speed Upgrade gives 1.5 times the output for 1.6 times the power.

<Row>
  <ItemImage id="reactor_fusion_upgrade"/>
  ### <Color id="aqua">Reactor Fusion Upgrade</Color>
</Row>

Craft a Fusion Upgrade from one Speed, one Yield, and one Efficiency Upgrade. It gives all three effects in one slot and stacks with individual or Fusion Upgrades. Its power multiplier is 2.5, compared with 3.46 for the three separate upgrades.

With all four slots filled by Fusion Upgrades, an Industrial Bio Reactor runs at 3 times base speed, yields 5 items per cycle, and uses 32% of the usual nutrient per tick. Allow about 39 times the base power.

***

## <Color id="gold">Power Math</Color>

AP needed = (base + per colony x filled colony slots) x 1.6 per Speed Upgrade x 1.8 per Yield Upgrade x 1.2 per Efficiency Upgrade x 2.5 per Fusion Upgrade, rounded up

Every upgrade multiplies the whole total again, so the cost climbs fast. The base and per-colony values are on the [Production Rates](production_rates.md) page.

A Bio Reactor with 3 colonies:

| Upgrades | AP needed |
|---|---|
| none | 50 |
| 1 Yield | 90 |
| 1 Speed, 1 Yield | 144 |

An Industrial Bio Reactor with 9 colonies:

| Upgrades | AP needed |
|---|---|
| none | 550 |
| 4 Efficiency | 1,141 |
| 4 Fusion | 21,485 |

***

## <Color id="gold">Recipes</Color>

The ingredients are covered on the [Deep Materials](nautec:deep_engineering/materials.md) page.

***

## <Color id="gold">Stronger Beams</Color>

Calculate the upgraded reactor's power requirement first. Beam speed increases only above that amount, and multiplies the speed bonus already supplied by upgrades.

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for beam speed calculations.

<RecipeFor id="reactor_speed_upgrade"/>

<RecipeFor id="reactor_yield_upgrade"/>

<RecipeFor id="reactor_efficiency_upgrade"/>

<RecipeFor id="reactor_fusion_upgrade"/>
