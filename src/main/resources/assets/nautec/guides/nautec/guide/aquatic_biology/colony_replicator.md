---
navigation:
  title: Colony Replicator
  icon: nautec:colony_replicator
  position: 15
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:colony_replicator
---

# <Color id="light_purple">Colony Replicator</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="colony_replicator" scale="2"/>
  Use spare colonies as biomass to copy a colony of the same strain.
</Column>

Once you've bred the colony you want through [mutations](mutator.md) or refinements, keep it as your template. The Replicator can make copies from cheap colonies of the same strain, including fresh grafts.

***

## <Color id="gold">Replicate</Color>

* Template (top left): insert your best [analyzed](bacterial_analyzer.md) colony. It stays in the machine when you make a copy.
* Fodder (middle): a colony of the template's strain immediately turns into biomass, whatever its stats. If the strains differ, the colony stays in the slot and the machine waits.
* Fodder items (above the fodder colony): the item the template's strain makes, or that item's storage block. Each one is broken down into biomass, so a reactor's own output can pay for copies.
* Output (right): the new colony.

Each copy takes 20,000 biomass. A fodder colony supplies its size in biomass, so ten colonies of 2,000 give as much as one of 20,000. For fodder items, divide 100 by the strain's [Strain Yield](production_rates.md) to get the biomass per item. A storage block supplies nine times as much.

| Item | Biomass | For one copy |
|---|---|---|
| Stone (Strain Yield 1) | 100 | 200 stone |
| Iron Ingot (0.6) | 167 | 120 ingots, or 14 Iron Blocks |
| Diamond (0.12) | 833 | 25 diamonds, or 3 Diamond Blocks |

Check the biomass bar before adding fodder. The Replicator holds 200,000 biomass. If you add more than will fit, it'll still consume the fodder and you'll lose the excess. Switching to a different strain will discard the stored biomass.

A copy starts analyzed at size 10,000, half its biomass cost, with stats copied from the template subject to the errors below. You can put it straight to work or grow it in the [Incubator](incubator.md).

### Copy Errors

A copy can come out slightly worse than the template. Each stat has its own chance of an error, and an error takes up to a tenth off that stat. A copy is never better than the template.

Mutation Resistance decides how faithful the copy is. With no resistance, each stat has a 50% chance of an error. The chance and the size of the error both shrink as resistance rises, and at the resistance cap every copy is perfect. Breed resistance up first if you want a line of identical colonies.

***

## <Color id="gold">Splice</Color>

Press the mode button to switch to Splice. Put a second analyzed colony of the same strain in the partner slot (bottom left). Neither parent is used up.

For each of the four stats, the child has a 70% chance to inherit the better parent's value. Pair a high Production Rate with a long Lifespan for a chance at both. No stat can exceed the better parent's value. The child's own Mutation Resistance sets its chance of a copy error.

Splicing uses the same biomass as replicating.

***

## <Color id="gold">Power</Color>

Send a laser beam through any face except the front. The Replicator needs at least 80 AP at a purity of 2.0 or higher. It takes 30 seconds per colony. With a weaker beam it pauses and keeps its progress.

***

## <Color id="gold">Automation</Color>

Load dishes into the left slot of the bottom-left Dish Port. Finished copies come out in the middle and empties on the right. Fit a template before supplying fodder. The port accepts filled dishes of that strain into the fodder slot, and empty dishes only when a finished copy is ready to collect. Pipes and hoppers can load and extract dishes, including fodder from a line of grafting machines.

***

## <Color id="gold">Stronger Beams</Color>

Copy speed scales with the square root of (incoming AP ÷ 80).

| Beam | Speed |
|---|---|
| 80 AP | ×1 (normal) |
| 320 AP | ×2 |
| 720 AP | ×3 |
| 1,280 AP | ×4 |

A colony takes 30 seconds at 80 AP. Keep the beam at purity 2.0 or higher. Extra purity doesn't shorten the cycle.

Compare power requirements in [Stronger Beams](nautec:getting_started/stronger_beams.md).

<RecipeFor id="colony_replicator"/>
