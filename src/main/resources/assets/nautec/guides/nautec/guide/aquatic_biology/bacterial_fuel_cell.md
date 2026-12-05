---
navigation:
  title: Bacterial Fuel Cell
  icon: nautec:bacterial_fuel_cell
  position: 13
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:bacterial_fuel_cell
---

# <Color id="light_purple">Bacterial Fuel Cell</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bacterial_fuel_cell" scale="2"/>
  The Bacterial Fuel Cell burns a colony to fire a laser beam.
</Column>

Right-click the Fuel Cell with a <ItemLink id="petri_dish"/> to load the colony into it. Right-click with an empty dish to take back whatever is left. To merge a new colony with the one already inside, their strains and stats must match exactly.

To automate the Fuel Cell, pipe in colonized dishes and extract the empties. It accepts a dish when the cell is empty or has room for more of the same strain with identical stats. Pipes keep empty dishes or colonies the cell can't accept yet. By default, you can use any face. Use a wrench for [Side Configuration](nautec:getting_started/utilities.md) since the cell has no screen.

You can burn an unanalyzed colony, even a strain that produces nothing in the [Bio Reactor](bio_reactor.md).

***

## <Color id="gold">Placing It</Color>

When placed, the Fuel Cell fires away from you. Look up, down, or sideways to aim it.

Aim the cell at a beam receiver within 16 blocks. If there's no receiver in its firing line, the cell won't burn any of the colony.

***

## <Color id="gold">Output</Color>

| Stat | Effect |
|---|---|
| Production Rate | Each point gives 24 AP and burns 0.5 colony size per tick. At the cap of 2, the cell supplies 48 AP. |
| Mutation Resistance | Purity is 2.5 at the resistance cap and scales down to 0 with no resistance. |
| Size | A larger colony burns for longer. |

Increasing Production Rate burns the same colony faster for the same total energy. A size 40,000 colony lasts about 67 minutes at Production Rate 1 (24 AP), or about 33 minutes at Production Rate 2 (48 AP).

Most [Item Transformation](nautec:getting_started/item_transformation.md) recipes NauTec ships need a purity of 2.0 or less, which a colony reaches at 0.8 Mutation Resistance. That runs them without building a Prismarine Crystal core. Gears from a Cast Iron Block need 2.5, so only a colony at the resistance cap runs that one.

***

## <Color id="gold">Choosing Between Matter and Energy</Color>

A Senescent colony (One that is old/dying) burns just as well as a fresh one. The Fuel Cell ignores Vitality and doesn't age its fuel. Use an old colony for power when you'd prefer to keep a younger one producing items in the Bio Reactor.

***

## <Color id="gold">Recipe</Color>

<Recipe id="nautec:bacterial_fuel_cell"/>
