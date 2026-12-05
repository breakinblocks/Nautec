---
navigation:
  title: Crates and Etching
  icon: nautec:rusty_crate
  position: 6
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:etching_acid_bucket
  - nautec:crate
  - nautec:rusty_crate
---

# <Color id="light_purple">Crates and Etching</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="rusty_crate" scale="2"/>
  A Crate opens like a chest. If it's rusted shut, drop it in Etching Acid first.
</Column>

***

<Row>
  <ItemImage id="crate"/>
  ### <Color id="aqua">Crate</Color>
</Row>

Look for this container in geodes and in vanilla shipwreck and ruin loot. Right-click to open it like a chest. Hoppers can insert or remove items.

Break the crate to pick it up. Its contents stay inside even if you've already opened it.

***

<Row>
  <ItemImage id="rusty_crate"/>
  ### <Color id="aqua">Rusty Crate</Color>
</Row>

You'll find these in ruins. A Rusty Crate won't open or let hoppers reach the loot. Drop it in Etching Acid to get an ordinary Crate with the same contents. The tooltip and the message when you try to open it both point you to the acid. JEI shows the recipe under Item Etching.

Rusty Crates hold better salvage than plain ones. You can break one to carry its loot to your etching pool.

***

## <Color id="gold">Etching</Color>

Drop an item into Etching Acid and it comes out cleaned after the recipe time, 8 to 10 seconds. The whole dropped stack converts at once.

| Input | Output | Time |
|---|---|---|
| Rusty Crate | Crate, loot kept | 10 s |
| <ItemLink id="rusty_gear"/> | <ItemLink id="gear"/> | 8 s |
| <ItemLink id="ancient_valve"/> | <ItemLink id="valve"/> | 10 s |

JEI lists these under Item Etching.

Each etching has a one-in-three chance to use up the acid source the item sits in. Flowing acid and the block under the pool stay in place. A pit one block deep works. Keep a spare bucket handy to refill it.

***

<Row>
  <ItemImage id="etching_acid_bucket"/>
  ### <Color id="aqua">Etching Acid</Color>
</Row>

<RecipeFor id="etching_acid_bucket"/>

In a [Mixer](nautec:laser_chemistry/mixer.md), mix Salt Water and Bone Meal with a Pufferfish and Gunpowder, or use 2 <ItemLink id="crude_glycerin"/> from [refining biodiesel](nautec:getting_started/combustion_dynamo.md) in place of the fish and Gunpowder. You'll sink and move slowly in the acid. Mobs walk around it. The [Abyssal Pressure Forge](nautec:deep_engineering/pressure_forge.md) also uses it.
