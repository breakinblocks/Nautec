---
navigation:
  title: Deep Sea Reservoir
  icon: nautec:deep_sea_reservoir
  position: 15
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:deep_sea_reservoir
  - nautec:reservoir_upgrade_2
  - nautec:reservoir_upgrade_3
  - nautec:reservoir_upgrade_4
---

# <Color id="light_purple">Deep Sea Reservoir</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="deep_sea_reservoir" scale="2"/>
  The 3x3x3 Deep Sea Reservoir holds 500,000,000 buckets of a single fluid before upgrades.
</Column>

## <Color id="gold">Placing It</Color>

Place the Reservoir on the block where you want the center of its base. It fills the 3x3x3 space above that block, with the gauge facing you. The space can contain air, water, or plants you could normally build over, so you can place it on the sea floor.

If you flood the area after placing the Reservoir, water can enter the frame from above or the sides. It won't flow up into the frame from underneath.

Break any part of the Reservoir to pick up the whole tank as one item. You can move it full without losing the fluid or its upgrades.

***

## <Color id="gold">Filling and Emptying</Color>

* Every outside face of every block in the 3x3x3 reaches the same tank, so pipes can connect wherever they touch it.
* Right-click with a bucket or other fluid container to fill or empty it.
* Right-click with an empty hand to open it. Clicking the gauge in the screen with a fluid container on your cursor fills or empties it too.
* The glass strip on the front shows the fluid inside, filled to its current level.
* A Comparator reads how full it is.

Empty the Reservoir before switching to a different fluid.

***

## <Color id="gold">Tiers</Color>

| Tier | Holds | Upgrade |
|---|---|---|
| I | 500,000,000 buckets | the base Reservoir |
| II | 2,000,000,000 buckets | <ItemLink id="reservoir_upgrade_2"/> |
| III | 10,000,000,000 buckets | <ItemLink id="reservoir_upgrade_3"/> |
| IV | 50,000,000,000 buckets | <ItemLink id="reservoir_upgrade_4"/> |

Apply the upgrades in tier order. Right-click the Reservoir with the next upgrade, or put it in the upgrade slot on its screen.

Click **Remove Upgrade** to take back the top upgrade and drop the Reservoir one tier. If the fluid won't fit, the screen tells you how much you'll lose. Click again to confirm. Any fluid above the lower tier's capacity is lost.

***

## <Color id="gold">Crafting</Color>

<Recipe id="nautec:deep_sea_reservoir"/>

<Recipe id="nautec:reservoir_upgrade_2"/>

<Recipe id="nautec:reservoir_upgrade_3"/>

<Recipe id="nautec:reservoir_upgrade_4"/>
