---
navigation:
  title: Sonar Module
  icon: nautec:sonar_module
  position: 11
  parent: submarine/submarine-index.md
item_ids:
  - nautec:sonar_module
---

# <Color id="light_purple">Sonar Module</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="sonar_module" scale="2"/>
  Scan for ore veins and hostile creatures on the far side of rock.
</Column>

Ping to see ore veins within 48 blocks and hostile creatures within 32 blocks, even through rock. Everyone aboard also gets night vision.

***

## <Color id="gold">Using It</Color>

| | Default |
|---|---|
| Power per ping | 30,000 |
| Ore range | 48 blocks |
| Hostile range | 32 blocks |
| Cooldown | 45 seconds |

Fire it and a sphere of light will sweep out from the hull through the terrain. Each ore vein is outlined as the scan reaches it, colored by the kind of ore, and stays marked through the rock for 45 seconds, fading at the end. Anything that counts as ore in the common ore tag shows up, so ores from other mods appear too.

Hostile creatures within 32 blocks of the ping are outlined in red for the same 45 seconds, following them as they move, and also glow for 15 seconds.

Everyone aboard gets 45 seconds of night vision with each ping.

Both ranges are measured from where the hull was when it pinged, so ping again after moving to scan new ground. Your pack can change the cost per ping, hostile detection radius, and cooldown.

***

### <Color id="aqua">Sonar Module Recipe</Color>

<Recipe id="nautec:sonar_module"/>
