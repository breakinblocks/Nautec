---
navigation:
  title: Mutator
  icon: nautec:mutator
  position: 6
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:mutator
---

# <Color id="light_purple">Mutator</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="mutator" scale="2"/>
  Change a colony's strain or refine its stats.
</Column>

**To raise Production Rate**, keep your best colony as a backup. Refine copies and keep the ones that improve. A successful attempt can still lower stats. Start with [Stat Breeding](mutator.md#stat-breeding) below.

Put the colony in the left bacteria slot, add the catalyst, and leave the right bacteria slot empty. The Mutator tries every 12 seconds until it succeeds. Remove the new colony from the right slot to start another run.

One catalyst lasts through any number of attempts. Hoppers and pipes can insert it through any face by default ([Side Configuration](nautec:getting_started/utilities.md)).

For automation, insert the catalyst first, then send colonized dishes into the left slot of the bottom-left Dish Port. The port accepts a dish only if the catalyst matches and the left bacteria slot is free. The dish waits in the port while its colony mutates, then collects the new colony from the right bacteria slot. Extract the filled dish from the port's right slot. Hoppers and pipes keep dishes the port can't use.

Look up a dish under **Bacteria Mutations** in JEI for its catalysts and base chances. **Strain Lineage** gives the route to a target strain. The [Strain Tree](strain_tree.md) walks through example routes.

With a colony loaded, hover over the empty catalyst slot to see possible strains, catalysts, and chances. The progress arrow shows incoming power, anything blocking a run, the chance after size, Mutation Resistance, and booster adjustments, the cost of a failure, and the number of failed tries.

***

## <Color id="gold">Power</Color>

Aim a beam into the top or bottom of the Mutator. If you use both faces, the beams add together. You'll need at least 10 AP in total or the machine will pause.

***

## <Color id="gold">Success</Color>

The chance shown in JEI is the best case. Two things lower it:

* Mutation Resistance: at the resistance cap the chance is halved.
* Size: at the size cap the chance is a quarter lower.

A 25% mutation on a fresh colony of 400 with 0.05 resistance succeeds about 24% of the time. The same mutation on a full 40,000 colony drops to about 18%.

When a mutation succeeds, the parent colony is used up. You'll find the new strain in the right slot at its own starting size and full Vitality. It inherits the parent's four stats with a small random shift. Analyze the new colony to see them.

***

## <Color id="gold">Failure</Color>

A failed attempt can kill a quarter of the colony. The higher its Mutation Resistance, the less you'll lose. At the resistance cap, you won't lose any bacteria. Even with no resistance, enough of the colony survives for another try. Add a [booster](mutator.md#booster) to protect the whole colony if an attempt fails.

Mutate while the colony's small. Growing it first reduces its chance of success and increases the number lost on failure without increasing the new strain's starting size.

***

## <Color id="gold">Stat Breeding</Color>

Growth Rate, Production Rate, and Lifespan can fall on a successful mutation or refinement. If you keep refining your only colony, you can lose earlier gains.

### Keep the best, refine the copies

1. Analyze your colony in the [Bacterial Analyzer](bacterial_analyzer.md) and keep your best one as a template.
2. Make spare colonies in the [Colony Replicator](colony_replicator.md). Copies can lose stats too, so compare each result against the original template.
3. Refine a spare in the Mutator and analyze it. Replace your template only if the new colony has better stats.
4. Repeat until the stats you care about reach their caps. Grow the finished colony in the [Incubator](incubator.md) for production.

To breed stats within a strain, use its product's storage block as the catalyst (Iron Blocks for Ferrophiles, Hay Bales for Rhizobacteria). Use the product itself if it has no storage block. JEI shows these refinements as mutations into the same strain.

A refinement has a 25% base success chance, reduced by colony size and Mutation Resistance. A success keeps the strain and colony size while rolling the stats. A failed attempt follows the normal colony-loss rules.

### What the numbers mean

You can breed any strain up to the same Production Rate cap, **2.0 by default**. The strain's starting range applies only to the initial roll.

**Strain Yield is separate.** The reactor multiplies Production Rate by Strain Yield, colony size, and the machine's speed factors. A strain with 0.12 Strain Yield can still reach 2.0 Production Rate, but produces 12% as fast as a yield-1 strain with the same colony stats and reactor setup. See [Production Rates](production_rates.md) for the full calculation.

Without serum protection, Production Rate rolls equally toward an increase or a decrease, by up to roughly 10% divided by (1 + Mutation Resistance) each time. Higher resistance makes those changes smaller. It also makes replication more faithful, reaching perfect copies at the resistance cap, but lowers the Mutator's success chance.

The Colony Replicator's splicing mode can combine good stats from two parents. It can't raise a stat above the better parent's value, so use mutation or refinement to reach new highs.

***

## <Color id="gold">Booster</Color>

Put Electrolyte Algae Serum Vials in the slot to the right of the catalyst. A vial triples the chance of a mutation or refinement and prevents colony loss on failure. Each success consumes one vial, regardless of the number of tries. Pipes and hoppers can restock the slot.

On a successful boosted mutation or refinement, serum also gives **each stat that would decrease a separate 50% chance to keep its parent's value**. Improvements are kept as rolled. Protection doesn't guarantee an improvement or protect every stat together, so keep a backup template.

Serum won't protect copies made in the Colony Replicator.

***

## <Color id="gold">Recipe</Color>

<Recipe id="nautec:mutator"/>

***

## <Color id="gold">Stronger Beams</Color>

The Mutator needs 10 AP. To find out how much faster it'll make attempts on a stronger beam, take the square root of (incoming AP ÷ 10).

| Beam | Speed |
|---|---|
| 10 AP | ×1 (normal) |
| 40 AP | ×2 |
| 90 AP | ×3 |
| 160 AP | ×4 |

At 10 AP a try takes 12 seconds. More power gives you more tries per minute at the same chance per try.

Compare machines in [Stronger Beams](nautec:getting_started/stronger_beams.md).
