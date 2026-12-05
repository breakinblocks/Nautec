---
navigation:
  title: Combustion Dynamo
  icon: nautec:combustion_dynamo
  position: 16
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:combustion_dynamo
  - nautec:kelp_slurry
  - nautec:algal_lipid
  - nautec:biodiesel_bucket
  - nautec:crude_glycerin
  - nautec:fiery_crystal
  - nautec:crystalline_combustion_booster
  - nautec:stellar_combustion_booster
---

# <Color id="light_purple">Combustion Dynamo</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="combustion_dynamo" scale="2"/>
  </Row>
  Supply oil or biodiesel and water to generate Forge Energy (FE).
</Column>

Connect the Combustion Dynamo to a cable or machine and supply it with water. On oil it'll produce 320 FE/t. Refine the oil into biodiesel for 640 FE/t. You can grow your own oil supply with kelp and a Bio Reactor.

***

## <Color id="gold">Running It</Color>

* **Fuel.** The dynamo burns 1 mB of oil every 10 ticks or 1 mB of biodiesel every 12 ticks. A bucket of oil lasts over 8 minutes and gives 3.2 million FE. A bucket of biodiesel lasts 10 minutes and gives about 7.7 million FE. Check JEI for compatible fuels, including oils from other mods.
* **Water.** Supply 20 mB of water per second.
* **Tanks.** The fuel and water tanks each hold 8,000 mB. One pipe can fill both tanks from any side, and the dynamo sorts the fluids into their tanks. Let the fuel tank run dry before switching between oil and biodiesel.
* **Additive.** Put a booster in the item slot to increase output. If you run out of fuel, water, or somewhere to send the power, the booster timer will pause until the engine starts again.

| Example booster | FE/t on oil | Fuel and water use | Active time |
|---|---|---|---|
| Redstone Dust | 480 | 1.1 times base | 1 minute |
| Fiery Crystal | 960 | 2 times base | 5 minutes |
| Stellar Combustion Booster | 3,200 | 5 times base | 1 hour |

On biodiesel each booster multiplies 640 FE/t instead of 320.

Compare all boosters in JEI under **Combustion Additive**. Open a booster's crafting recipe for its ingredients.

<RecipeFor id="fiery_crystal"/>
<RecipeFor id="crystalline_combustion_booster"/>
<RecipeFor id="stellar_combustion_booster"/>

Check the dynamo's screen for its output, any missing supplies, and the remaining boost time. Jade shows these without opening it.

***

## <Color id="gold">Making Oil</Color>

<Row>
  <ItemImage id="kelp_slurry"/>
  ### <Color id="aqua">Kelp Slurry</Color>
</Row>

Mix 4 Kelp with 1,000 mB of Salt Water in the [Mixer](nautec:laser_chemistry/mixer.md) to make 2 Kelp Slurry.

<Row>
  <ItemImage id="algal_lipid"/>
  ### <Color id="aqua">Lipophiles and Algal Lipid</Color>
</Row>

To get Lipophiles, put Halotrophs in the [Mutator](nautec:aquatic_biology/mutator.md) and use Kelp Slurry as the catalyst. The mutation has a 30% base chance. Grow the Lipophiles on Kelp Slurry, then keep a colony fed with it in a [Bio Reactor](nautec:aquatic_biology/bio_reactor.md) for a steady supply of Algal Lipid.

### <Color id="aqua">Oil</Color>

Mix 1 Algal Lipid with 250 mB of Salt Water in the Mixer to make 1,000 mB of oil.

***

## <Color id="gold">Refining Biodiesel</Color>

<Row>
  <ItemImage id="biodiesel_bucket"/>
  ### <Color id="aqua">Biodiesel</Color>
</Row>

Mix 1,000 mB of oil with 1 <ItemLink id="salt"/> in the [Mixer](nautec:laser_chemistry/mixer.md) for 750 mB of Biodiesel and 1 Crude Glycerin. The biodiesel gives about 5.8 million FE in the dynamo. Burning the original oil gives 3.2 million.

<Row>
  <ItemImage id="crude_glycerin"/>
  ### <Color id="aqua">Crude Glycerin</Color>
</Row>

Mix 2 Crude Glycerin and 1 Bone Meal with 1,000 mB of Salt Water to make 1,000 mB of [Etching Acid](nautec:getting_started/etching.md). A biodiesel line makes the acid for the [Abyssal Pressure Forge](nautec:deep_engineering/pressure_forge.md) along the way, with no pufferfish needed.

<RecipeFor id="combustion_dynamo"/>
