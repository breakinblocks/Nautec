---
navigation:
  title: Ocean Generators
  icon: nautec:tidal_rotor
  position: 16
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:tidal_rotor
  - nautec:thermal_vent_tap
---

# <Color id="light_purple">Ocean Generators</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="tidal_rotor" scale="2"/>
    <ItemImage id="thermal_vent_tap" scale="2"/>
  </Row>
  Draw Forge Energy (FE) from open water or the heat beneath the seabed.
</Column>

Connect a cable or place a machine against either generator to draw FE. If you're growing oil with bacteria, use a [Combustion Dynamo](nautec:getting_started/combustion_dynamo.md) to burn it. Later you can build a [Fusion Plant](nautec:deep_engineering/fusion_plant.md).

***

<Row>
  <ItemImage id="tidal_rotor"/>
  ### <Color id="aqua">Tidal Rotor</Color>
</Row>

A cast iron turbine for the early game, 40 to 80 FE/t with no fuel.

Submerge the rotor in an ocean biome. It makes at least 40 FE/t in a working spot. For the full 80 FE/t, leave water on all sides and 24 blocks of water above it. Burying the rotor in the seabed or crowding it against another rotor cuts its output. Space them out across the ocean floor.

***

<Row>
  <ItemImage id="thermal_vent_tap"/>
  ### <Color id="aqua">Thermal Vent Tap</Color>
</Row>

A mid-game generator that boils Salt Water over magma or lava, 350 to 1,250 FE/t.

* **Heat.** The tap checks the nine blocks directly beneath it for Magma Blocks or lava. One hot block gives 350 FE/t, and all nine give 1,250 FE/t. A <ItemLink id="hydrothermal_vent"/> from a vent field counts as three hot blocks on its own. In the Hydrothermal Vents biome the seabed adds three more, as long as at least one hot block is there.
* **Fuel.** Pipe Salt Water into any side. The tap boils 10 mB every tick while it runs, so one [Deep Sea Drain](nautec:laser_chemistry/drain.md) keeps two taps going with a little to spare.
* **Salt.** Every 1,000 mB boiled leaves one <ItemLink id="salt"/>. Place a chest next to the tap or extract the salt from any side with a pipe or hopper. If the slot fills, you'll still get power, but no more salt until you empty it.

If a generator stops, check Jade for its output and any missing supplies.

<RecipeFor id="tidal_rotor"/>

<RecipeFor id="thermal_vent_tap"/>
