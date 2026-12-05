---
navigation:
  title: Life in the Deep
  icon: nautec:luminous_membrane
  position: 12
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:deep_kelp
  - nautec:luminescent_algae
  - nautec:glow_polyp
  - nautec:prismarine_frond
  - nautec:vent_tubeworm
  - nautec:abyssal_coral
  - nautec:silt_skipper
  - nautec:silt_skipper_bucket
  - nautec:silt_skipper_spawn_egg
  - nautec:lantern_jelly_spawn_egg
  - nautec:vent_crawler_spawn_egg
  - nautec:abyssal_maw_spawn_egg
---

# <Color id="light_purple">Life in the Deep</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="luminous_membrane" scale="2"/>
  There are several unique plants and creatures in the NauTec oceans. Their habitats are listed below.
</Column>

## <Color id="gold">Plants</Color>

Harvest any of the six plants with Shears. Other tools break them without a drop. You can also use the <ItemLink id="grafting_tool"/> on all six to collect bacteria. See [Bacteria Grafting](nautec:aquatic_biology/bacteria_grafting.md) for the technique. Look up a plant’s Uses in JEI to see which strain you can graft.

| Plant | Biome | Light |
|---|---|---|
| <ItemLink id="deep_kelp"/> | Bioluminescent Grove | none |
| <ItemLink id="luminescent_algae"/> | Bioluminescent Grove | 9 |
| <ItemLink id="glow_polyp"/> | Bioluminescent Grove | 7 |
| <ItemLink id="prismarine_frond"/> | Prismarine Reef | none |
| <ItemLink id="vent_tubeworm"/> | Hydrothermal Vents | 3 |
| <ItemLink id="abyssal_coral"/> | Abyssal Trench | none |

Deep Kelp grows upward in water like kelp, up to 40 blocks tall by default. Only the top block of a strand drops, so shear the tip. Glow Polyp clings to any face of a block the way glow lichen does, and Bone Meal will work to allow it to spread. 

Lucky fishing zones in each biome also turn up that biome's plants. See [Fishing](fishing.md).

***

## <Color id="gold">Silt Skipper</Color>

<GameScene zoom="3.2" background="#333333" interactive={true}>
  <Entity id="nautec:silt_skipper"/>
</GameScene>

A small passive fish that swims in schools of up to eight, in the Abyssal Trench, the Bioluminescent Grove, and the Prismarine Reef.

* Kill it for a <ItemLink id="silt_skipper"/> item, which you can eat.
* Right-click one with a Water Bucket to scoop it into a <ItemLink id="silt_skipper_bucket"/>, and empty the bucket to release it again.

***

## <Color id="gold">Lantern Jelly</Color>

<GameScene zoom="2.4" background="#333333" interactive={true}>
  <Entity id="nautec:lantern_jelly"/>
</GameScene>

A slow, glowing jellyfish that drifts through the Bioluminescent Grove. It's passive and has little health.

Drops 1 to 2 <ItemLink id="luminous_membrane"/> (more with Looting), used for the Photophore Skin augment.

***

## <Color id="gold">Vent Crawler</Color>

<GameScene zoom="2.4" background="#333333" interactive={true}>
  <Entity id="nautec:vent_crawler"/>
</GameScene>

Look for this armored creature walking along the Hydrothermal Vents floor. It flees when hurt, is highly resistant to knockback and is immune to fire.

Drops 1 to 3 <ItemLink id="chitin_plate"/> (more with Looting).

***

## <Color id="gold">Abyssal Maw</Color>

<GameScene zoom="1.8" background="#333333" interactive={true}>
  <Entity id="nautec:abyssal_maw"/>
</GameScene>

The Abyssal Maw spawns in dark water below Y 40 in the Abyssal Trench. It spots players up to 24 blocks away and chases them through the water. It has 24 health and deals 6 damage per bite.

Drops one <ItemLink id="abyssal_organ"/> (more with Looting), used for the Abyssal Eyes augment.

***

## <Color id="gold">Augments</Color>

For the augments made with these drops, see [Deep Fauna Augments](nautec:laser_augmentation/deep_fauna_augments.md).