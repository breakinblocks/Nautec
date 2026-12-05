---
navigation:
  title: Armor Module
  icon: nautec:armor_module
  position: 8
  parent: submarine/submarine-index.md
item_ids:
  - nautec:armor_module
---

# <Color id="light_purple">Armor Module</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="armor_module" scale="2"/>
  Fit heavier plating to resist heavy hits and knockback.
</Column>

The Armor Module raises hull toughness and prevents knockback when the Sea Scout takes a hit.

***

## <Color id="gold">What It Changes</Color>

| | Without | With |
|---|---|---|
| Armor | 20 | 20 |
| Armor toughness | 8 (diamond) | 12 (netherite) |
| Knockback | Normal | None |

Toughness reduces the damage that heavy hits deal through armor. Without knockback, those hits won't push you off course.

Fit the module in any slot. It uses no power, and fitting a second one adds no additional toughness. Remove it to return to the values in the Without column. You can configure the toughness bonus with `submarineArmorModuleToughness`.

Pair it with a [Shield Module](shield_module.md) to soak what the armor lets through. See [Hull and Repair](submarine_hull.md) for the rest of the hull's defenses.

***

### <Color id="aqua">Armor Module Recipe</Color>

<Recipe id="nautec:armor_module"/>
