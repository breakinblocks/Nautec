---
navigation:
  title: Strain Tree
  icon: nautec:mutator
  position: 2
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Strain Tree</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="mutator" scale="2"/>
  Follow a mutation route from a wild colony to the resource you want.
</Column>

Start with a grafted colony. In the [Mutator](mutator.md), combine it with the catalyst for the next strain on your route. Catalysts are reusable. Look up the target strain's dish in JEI. **Strain Lineage** traces the fastest route from a graftable strain in your pack, and **Bacteria Mutations** gives each parent, catalyst, and base chance.

***

## <Color id="gold">How Long a Mutation Takes</Color>

On a 10 AP beam, the Mutator gets one try every 12 seconds. The table shows how long a fresh colony takes to mutate on average.

| Chance | Tries | Time | With a booster vial |
|---|---|---|---|
| 75% | 1 or 2 | about 15 seconds | 1 try |
| 30% | 3 or 4 | about 40 seconds | 1 or 2 tries |
| 15% | about 7 | under 1.5 minutes | 2 or 3 tries |
| 9% | about 11 | about 2 minutes | about 4 tries |
| 5% | 20 | 4 minutes | about 7 tries |
| 3% | 33 | about 7 minutes | about 11 tries |

A 40 AP beam halves the time per attempt. Add an Electrolyte Algae Serum Vial to triple the chance of success. If the attempt fails, you'll keep the vial and your colony won't shrink.

***

## <Color id="gold">Starting Strains</Color>

| Strain | Graft from | Where |
|---|---|---|
| Thermophiles | Netherrack | the Nether |
| Lithophiles | <ItemLink id="budding_prismarine"/> | Prismarine Reef, Bioluminescent Grove, Abyssal Trench, Warm Ocean, Deep Lukewarm Ocean |
| Halobacteria | Sand | any beach |

See [Bacteria Grafting](bacteria_grafting.md) for the tool and biome requirements. Some deep ocean strains can be grafted directly, skipping the first mutation.

***

## <Color id="gold">Stone, Minerals, and Metals</Color>

Grafting Lithophiles from Budding Prismarine skips the first mutation. The steps through iron, redstone, and lapis each have a 15% base chance. The gold, diamond, and emerald steps each have a 5% chance.

| Strain | Makes | Parent | Catalyst | Chance |
|---|---|---|---|---|
| Carbophages | Coal | Lithophiles | Coal | 15% |
| Metallophiles | Copper Ingot | Carbophages | Copper Ingot | 15% |
| Ferrophiles | Iron Ingot | Metallophiles | Iron Ingot | 15% |

Sulfurophiles can also be grafted from a Vent Tubeworm in the Hydrothermal Vents.

Reaching iron from grafted Lithophiles takes three mutations. Start with Thermophiles and you'll need one extra mutation to get Lithophiles first. Bring one of each catalyst on your route. A single Iron Ingot can produce any number of Ferrophiles colonies.

For crystal enrichment, mutate Smaragdophiles with an Atlantic Gold Ingot (5% base chance). The [Bacterial Enrichment Catalyst](nautec:deep_engineering/bacterial_enrichment_catalyst.md) consumes the resulting Prismatophiles. They make nothing in a Bio Reactor. Use a Prismarine Crystal Shard to refine them (25%).

***

## <Color id="gold">Other Mods' Materials</Color>

Strains for modded metals and gems appear only when your pack includes that material. Use its ingot or gem as the catalyst. For example, tin comes from Lithophiles at a 30% base chance, while platinum comes from Aurrophiles at 5%. Find the parent for another material in JEI’s **Bacteria Mutations** category.

See [Production Rates](production_rates.md) to work out what a colony will yield.

***

## <Color id="gold">Ocean Plants and Oil</Color>

| Strain | Makes | Parent | Catalyst | Chance |
|---|---|---|---|---|
| Halotrophs | Kelp | Halobacteria | Kelp | 75% |
| Lipophiles | Algal Lipid | Halotrophs | Kelp Slurry | 30% |

Process the lipids from Lipophiles into oil to run a [Combustion Dynamo](nautec:getting_started/combustion_dynamo.md).

***

## <Color id="gold">Crops</Color>

For wheat, use Wheat on Phototrophs to breed Rhizobacteria (15%). From there, use a Carrot for Carotophyles (30%) or Bamboo for Bamboophages (30%). Look up a crop in JEI's **Bio Reactor** category to identify the strain that produces it, then use **Strain Lineage** for its route.

***

## <Color id="gold">Wood, Fungi, and Flesh</Color>

Use an Oak Log on Methanogens for Lignocytes (15%) or Rotten Flesh for Carnivorous Bacteria (15%). If you want Brown Mycotrophic Bacteria, use a Brown Mushroom Block (60%). The colony will produce ordinary mushrooms.

***

## <Color id="gold">Refining</Color>

To refine a productive strain, use the storage block of its product (an Iron Block for Ferrophiles or a Hay Bale for Rhizobacteria). Use the product itself if it has no storage block. A successful refinement keeps the strain and size and shifts the stats slightly. The base chance is 25%. See [Mutator](mutator.md).
