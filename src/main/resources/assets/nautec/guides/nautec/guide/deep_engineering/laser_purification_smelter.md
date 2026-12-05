---
navigation:
  title: Laser Purification Smelter
  icon: nautec:laser_purification_smelter
  position: 13
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:laser_purification_smelter
---

# <Color id="light_purple">Laser Purification Smelter</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="laser_purification_smelter" scale="2"/>
  Power the smelter with a laser to smelt up to nine stacks side by side.
</Column>

The Laser Purification Smelter accepts the same inputs as a vanilla furnace. Each of its nine input slots has a matching output. Fit a conduit upgrade to open more slots and smelt faster. A purer beam uses less AP for the same job.

***

## <Color id="gold">Power</Color>

Aim the beam at the top, back, or either side of the smelter. You don't need fuel.

Each tick the smelter draws this much AP:

**busy slots × the upgrade's AP per slot ÷ the beam's purity**, rounded up.

Count an open slot if it has something to smelt and room for the result. The smelter only draws AP for those slots.

* If your beam falls below that cost, smelting will pause. Restore the beam and it'll pick up where it left off.
* A stronger beam won't speed up the smelter. The fitted upgrade sets its speed.
* A purity 2.0 beam halves the AP cost. A beam below purity 1.0 will work at the same cost as purity 1.0.

***

## <Color id="gold">Upgrades and Speed</Color>

Put a [Current Conduit](current_conduits.md) tap upgrade in the upgrade slot. An <ItemLink id="eddy_upgrade"/> opens two extra furnace slots. Check JEI for the upgrade recipes.

| Upgrade | Open slots | Smelts | AP per busy slot |
|---|---|---|---|
| None | 1 | 8 items every 20 ticks | 1 |
| Eddy | 3 | 16 items every 10 ticks | 2 |
| Surge | 5 | 32 items every 5 ticks | 4 |
| Riptide | 7 | 64 items every 2 ticks | 8 |
| Maelstrom | 9 | 64 items every tick | 16 |

All the slots share the speed shown in the table. At the end of each interval the smelter processes one item per busy slot, cycling through them until it reaches its limit or runs out of work. With a Maelstrom Upgrade and all nine slots busy, that's about 7 items per slot each tick. The beam needs to supply 144 AP at purity 1.0 or 72 AP at purity 2.0.

Each input has its own output slot. If the output holds a different item or the whole result won't fit, only that input will stop smelting.

***

## <Color id="gold">Locked Slots</Color>

Hover over a padlock to see which upgrade opens the slot. Neither you nor a pipe can put items into a locked input.

If you remove an upgrade, any items in the slots it opened will stay there. You can still take them out. To smelt them in place, reinstall the upgrade.

***

## <Color id="gold">Auto-Distribute</Color>

The Auto button between the two grids turns auto-distribute on and off. When it's on, the smelter spreads its input items evenly over the open input slots every half second, so every slot smelts at once.

* One kind of item is split as evenly as it can be. 10 Cobblestone over 3 open slots becomes 4, 3, and 3.
* Several kinds share the open slots in proportion to how many of each there are. Every kind keeps at least one slot, and each kind is then spread evenly over its own slots.
* Auto-distribute leaves items in locked slots where they are.

Auto-distribute starts off. A <ItemLink id="configuration_card"/> copies the setting and the fitted upgrade onto another smelter.

***

## <Color id="gold">Using It</Color>

Right-click the smelter empty-handed. The input grid sits on the left and the output grid on the right. Between them, an arrow shows progress through the current interval. The panel below shows:

* incoming beam power and the power the active slots need
* the beam's purity and the discount it gives
* how many items it smelts per interval with the fitted upgrade
* how many slots are open

Look beside the Inventory label to see whether the smelter is running. The status reads Smelting, Waiting for beam, Outputs full, or Idle. Hover over a line in the panel for details or click the arrow to see every smelting recipe in JEI.

Hoppers and pipes can load inputs and empty outputs through any face by default. Use [Side Configuration](nautec:getting_started/utilities.md) to set up the faces. Fit or remove the upgrade by hand.

Smelting here doesn't give experience.

***

### <Color id="aqua">Laser Purification Smelter Recipe</Color>

<Recipe id="nautec:laser_purification_smelter"/>
