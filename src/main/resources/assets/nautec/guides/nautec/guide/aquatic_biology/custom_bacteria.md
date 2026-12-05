---
navigation:
  title: Custom Bacteria
  icon: minecraft:command_block
  position: 14
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Custom Bacteria</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="minecraft:command_block" scale="2"/>
  Generate a new bacterial strain for an item in your pack.
</Column>

You need level 2 operator permission to run these commands.

***

## <Color id="gold">Making a Strain</Color>

`/nautec bacteria generate <name> <item> [rarity]`

The new strain, `<name>`, produces `<item>`. The command creates recipes that use the item as its incubation nutrient, reactor food, and mutation catalyst. Rarity determines the parent strain, starting stats, incubation growth, mutation chance, and [Strain Yield](production_rates.md).

| Rarity | Mutates from | Strain Yield |
|---|---|---|
| common | Lithophiles | 1 |
| uncommon (default) | Metallophiles | 0.8 |
| rare | Ferrophiles | 0.6 |
| epic | Aurrophiles | 0.4 |
| legendary | Adamantophiles | 0.12 |

`/nautec bacteria generate-tag <name> <item> <tag> [rarity]` does the same but uses a whole item tag as the nutrient.

Append `preview` to either command to see the files in chat before writing them. Click the text to copy it.

***

## <Color id="gold">Grafting Source</Color>

`/nautec bacteria obtain <name> <block> <biometag> <chance>`

Players can graft the strain from `<block>` in a biome matching `<biometag>`. Set the chance from 0 to 1 and choose a block NauTec doesn't already use for grafting.

***

## <Color id="gold">Managing Them</Color>

* `/nautec bacteria list-generated` lists every generated strain, what it makes, and which recipes it has.
* `/nautec bacteria delete-generated <name>` removes a strain's files and its grafting entries.

Generated strains are shared by every world in this instance. You'll find their files in `config/nautec/generated_pack`. Run `/reload` for new recipes and grafting sources. To load a new strain, leave the world and rejoin.
