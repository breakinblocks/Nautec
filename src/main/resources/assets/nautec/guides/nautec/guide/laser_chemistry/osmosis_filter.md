---
navigation:
  title: Osmosis Filter
  icon: nautec:osmosis_filter
  position: 5
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:osmosis_filter
---

# <Color id="light_purple">Osmosis Filter</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="osmosis_filter" scale="2"/>
  Makes Water on its own, with no fuel, inputs, or beam.
</Column>

## <Color id="gold">Using It</Color>

Place the filter anywhere for 1,000 mB (1 bucket) of Water per second. Its front panel glows while it's filtering. Without a beam, it stops at 16,000 mB (16 buckets).

* Right-click with an empty Bucket to take 1,000 mB out. Other fluid containers work too.
* Attach a pipe to any face to draw Water. The filter won't accept incoming fluid.
* Every face gives Water by default. [Side Configuration](nautec:getting_started/utilities.md) turns faces off or on separately.

Right-click it with an empty hand to see the tank, how much Water it makes each second, and the AP arriving. Jade shows the tank and the rate too.

Mix the Water with Salt in a [Mixer](mixer.md) to make Salt Water, or supply the Water to a [Combustion Dynamo](nautec:getting_started/combustion_dynamo.md).

***

## <Color id="gold">Stronger Beams</Color>

Aim a beam at any face to speed up filtering. Every 40 AP doubles output, up to 1,024,000 mB per second.

| Beam | Water each second |
|---|---|
| none | 1,000 mB |
| 40 AP | 2,000 mB |
| 80 AP | 4,000 mB |
| 160 AP | 16,000 mB |
| 320 AP | 256,000 mB |
| 400 AP | 1,024,000 mB |

If the filter makes more than 16,000 mB per second, its tank expands to hold a full second of output between pulls. A weaker beam won't empty the tank. If the water already inside exceeds the new capacity, drain some before filtering resumes.

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for every machine a stronger beam speeds up.

<RecipeFor id="osmosis_filter"/>
