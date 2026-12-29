# JASS Integrations

An add-on for [Just Another Stamina System](https://github.com/mahghuuuls/jass) (JASS) for Minecraft 1.12.2. It gives Spartan Weaponry and Spartan Shields items stamina values by weapon type and shield tier, makes the Spartan shield bash and crossbow loading cost stamina, adds stamina attributes for Quality Tools qualities and stamina properties for Just Another Food System (JAFS) foods, Setworks set bonuses and Statusworks statuses, pools and marks, turns Reskillable skill levels into stamina stats by configurable rules, makes flying with Wings cost stamina, gives CraftTweaker scripts a class to check, change and spend stamina, and shows JASS tooltip values as an icon row in Quark: RotN Edition's style. It uses only the public JASS API.

- Player-facing description: [MOD-PAGE.md](MOD-PAGE.md)
- Release history: [CHANGELOG.md](CHANGELOG.md)
- License: [MIT](LICENSE). Build tooling notices: [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)

## Identity and installation

- Mod ID `jassintegrations`, version 1.7.0, Forge 1.12.2 artifact. Developed and tested on Cleanroom.
- Required on the server and on every client.
- Required: JASS 1.6.0 or later and MixinBooter 10.7 or later (Cleanroom includes it). With JASS 1.2.0 to 1.5.0, use JASS Integrations 1.5.0.
- Every other mod is optional. An integration runs only when its mod is installed. The startup log has one line per integration: running, switched off in the config, or target mod not installed. With a version older than the needed one in the table, that integration is off with one warning and the others run.

| Optional mod | Needed version | Tested version |
| --- | --- | --- |
| Spartan Weaponry | no minimum set | 1.6.1 |
| Spartan Shields | no minimum set | 1.5.5 |
| Quality Tools | no minimum set | 1.0.7 |
| Quark: RotN Edition | no minimum set | r1.6-194 |
| JAFS | no minimum set | 1.2.1 |
| Setworks | 1.1.0 or later | 1.1.0 |
| Statusworks | 1.2.0 or later | 1.7.0 |
| CraftTweaker | 4.1.20 or later | 4.1.20.719 |
| Reskillable | 1.13.0 or later | 1.13.0 |
| Wings | 1.1.6 or later | 1.1.6 |

Tested with JASS 1.6.0 on Cleanroom 0.7.21-alpha, in singleplayer and on a dedicated server. A tested version is not a limit, and other versions were not checked for this release.

## What JASS does alone

JASS 1.6.0 gives every player 14 stamina attributes, `jass.<field>`. A mod that adds attribute bonuses can use them without this mod: Quality Tools qualities, Socketed and SocketedBaubles gems, and attribute effects of Setworks and Statusworks.

| Wanted | Needs JASS Integrations |
| --- | --- |
| A stamina bonus on a quality, a gem, or any other attribute bonus | no, use `jass.*` |
| Existing qualities and items with `jassintegrations.*` attributes | yes |
| Stamina properties on JAFS foods | yes |
| The stamina effect kinds in Setworks and the stamina contribution types in Statusworks | yes |
| Reskillable skill rules, the CraftTweaker class, the Quark row | yes |
| Spartan Weaponry and Spartan Shields values, bash cost, crossbow loading cost | yes |
| Stamina cost for flying with Wings | yes |

Use `jass.*` for new qualities. In Setworks and Statusworks both forms are supported: `.attribute("jass.maximum_increase", 0.1, "add")` in a set bonus and `.contributeAttribute("jass.maximum_increase", "add", "fixed", 0.1)` in a status work without this mod. This mod's effect kinds and contribution types write 10 percent as `10`, and a positive amount always helps the player. The ten `jassintegrations.*` attributes stay supported: existing quality files and saved items need no change. Switching an integration off here does not switch off the `jass.*` attributes.

Write each bonus in one way only. JASS and this mod do not read each other's attributes, so the same bonus written both as `jassintegrations.*` and as `jass.*` counts twice. So does a set bonus or a status that has both this mod's form and the `jass.*` attribute. Bonuses from different sources, such as a food and a quality, add up as intended.

## Configuration

All settings live in `config/jassintegrations.cfg`. A JASS config entry for a single item wins over the weapon and shield values here.

| Category | Keys |
| --- | --- |
| `general` | `debug_logging` (logs shield bash charges and refusals, crossbow loading, quality attribute changes, JAFS stamina bonus changes, Setworks, Statusworks and Reskillable stamina bonus changes, the Reskillable skill rules in use, each CraftTweaker script change, spend or start check, and each Wings flight that stamina stops or refuses, with the end of its safe fall) |
| `spartan_weaponry` | `enabled`, `weapon_types` |
| `spartan_shields` | `enabled`, `shield_tiers`, `shield_materials`, `bash_cost` (default 8) |
| `crossbow` | `loading_drain` (default 10 per second) |
| `quality_tools` | `enabled` |
| `quark` | `quark_row` (client) |
| `jafs` | `enabled` |
| `setworks` | `enabled` |
| `crafttweaker` | `enabled` |
| `statusworks` | `enabled` |
| `reskillable` | `enabled`, `skill_rules` |
| `wings` | `enabled`, `flight_cost` (default 5 per second, 0 to 1000) |

Line formats, one entry per line:

- `weapon_types`: `type=swing_cost,held_weight,draw_per_second`, for example `dagger=6,1,6`. An empty field gives no value, so JASS uses its default.
- `shield_tiers`: `tier_<1-5>_<basic|tower>=stability,melee_block,projectile_block,held_weight`, for example `tier_3_tower=80,1.0,1.0,8`.
- `shield_materials`: `material=tier`, for example `iron=3`.

A rejected line logs one warning and keeps the default. An edit of the file needs a restart. In the in-game config screen, the `enabled` switches, `quark_row` and `skill_rules` also need one; other settings apply at once.

Weapon types are found from Spartan Weaponry's weapon classes, so add-ons that extend those classes (Spartan Netherite, Spartan and Fire, Spartan Defiled) get the values of their weapon type. A crossbow's aiming drain is the `draw_per_second` of the `crossbow` line; loading uses `loading_drain`. Loading cannot start at 0 stamina, even when `loading_drain` is 0.

## Quality attributes

These attributes are usable by name in the `attributes` list of any Quality Tools quality, operation `0` only. They stay supported; for new qualities use the JASS attributes below.

| Attribute | Positive amount |
| --- | --- |
| `jassintegrations.max_stamina_flat` | adds Maximum Stamina |
| `jassintegrations.max_stamina_percent` | raises Maximum Stamina, in percent |
| `jassintegrations.regeneration_flat` | adds regeneration per second |
| `jassintegrations.regeneration_percent` | raises regeneration, in percent |
| `jassintegrations.delay_reduction_flat` | shortens the regeneration delay, in seconds |
| `jassintegrations.delay_reduction_percent` | shortens the regeneration delay, in percent |
| `jassintegrations.stamina_efficiency` | adds Stamina Efficiency |
| `jassintegrations.shield_stability` | adds Stability to every shield block (JASS's Stability Bonus) |
| `jassintegrations.weight_reduction_flat` | lowers the player's weight, in weight points |
| `jassintegrations.weight_reduction_percent` | lowers the player's weight, in percent |

### The same bonus with a JASS attribute

The numbers are not the same, so do not change only the name. JASS writes 10 percent as `0.1`, and its flat delay and flat weight are lowered with a negative amount. All entries use operation `0`.

| Old attribute | Example | JASS attribute | Same bonus |
| --- | --- | --- | --- |
| `jassintegrations.max_stamina_flat` | 10 | `jass.flat_maximum` | 10 |
| `jassintegrations.max_stamina_percent` | 10 | `jass.maximum_increase` | 0.1 |
| `jassintegrations.regeneration_flat` | 5 | `jass.flat_regeneration` | 5 |
| `jassintegrations.regeneration_percent` | 20 | `jass.regeneration_increase` | 0.2 |
| `jassintegrations.delay_reduction_flat` | 0.5 | `jass.flat_delay` | -0.5 |
| `jassintegrations.delay_reduction_percent` | 50 | `jass.delay_reduction` | 0.5 |
| `jassintegrations.stamina_efficiency` | 20 | `jass.efficiency` | 20 |
| `jassintegrations.shield_stability` | 5 | `jass.stability` | 5 |
| `jassintegrations.weight_reduction_flat` | 2 | `jass.flat_weight` | -2 |
| `jassintegrations.weight_reduction_percent` | 50 | `jass.weight_reduction` | 0.5 |

A penalty in percent has its own JASS attribute with a positive amount: `jass.maximum_reduction`, `jass.regeneration_reduction`, `jass.delay_increase` and `jass.weight_increase`. For example, `jassintegrations.max_stamina_percent` -10 is `jass.maximum_reduction` 0.1. A negative total on a `jass.*_reduction` attribute does nothing.

Each row is exact for one bonus. Several percent bonuses can combine differently: a raise and a penalty of the old kind are added first (+20 and -10 give +10 percent), while JASS multiplies its increase and reduction (1.2 x 0.9 gives +8 percent). A reduction of the old kind and one of the new kind also multiply.

Rewriting a quality changes only the items that get it afterwards. Quality Tools saves the attributes on the item, so older items keep the old attribute until they are reforged and need this mod until then.

### Rules of the old attributes

A negative amount has the opposite effect. Percent amounts below -100 count as -100. JASS adds the Stability Bonus to the blocking item's Stability, and the Stability of a block never goes below 0. Weight changes only the cost of sprinting, jumping, dodging and flying with Wings; a weight reduction of 100 percent or more leaves no weight. Several qualities add up. An entry with another operation is ignored with one warning. The values reach JASS through a contextual provider, `jassintegrations:quality_tools`, which `/stamina inspect` lists.

The attributes are registered on every player and saved with the player like any attribute. A world saved with them logs vanilla "Ignoring unknown attribute" warnings when it is loaded with the Quality Tools integration switched off or without this mod. The warnings are harmless.

## JAFS properties

These properties are registered with JAFS at startup and usable by id in the `modifiers` of any food in `config/jafs/foods.json`:

| Property | Operations | Positive amount | Range per entry |
| --- | --- | --- | --- |
| `jassintegrations:max_stamina` | flat, percent | raises Maximum Stamina | flat -1000 to 1000, percent -100 to 1000 |
| `jassintegrations:stamina_regeneration` | flat (per second), percent | raises regeneration | flat -1000 to 1000, percent -100 to 1000 |
| `jassintegrations:regeneration_delay_reduction` | flat (seconds), percent | shortens the regeneration delay | flat -60 to 60, percent -100 to 100 |
| `jassintegrations:stamina_efficiency` | flat | adds Stamina Efficiency | -1000 to 1000 |
| `jassintegrations:shield_stability` | flat | adds Stability to every shield block | -1000 to 1000 |
| `jassintegrations:weight_reduction` | flat (weight points), percent | lowers the player's weight | flat -100 to 100, percent -100 to 100 |

The units and signs are the same as the quality attributes. JAFS adds the amounts of all active foods, flat and percent separately, and checks each entry against its range when it loads the definitions; a percent total below -100 counts as -100. A bonus applies while JAFS keeps the food active, including after a reconnect and, with JAFS's `keepFoodsOnDeath`, after a respawn. This mod saves nothing; JAFS saves the foods. The values reach JASS through a contextual provider, `jassintegrations:jafs`, which `/stamina inspect` lists. With the JAFS integration switched off, the properties do not exist and JAFS reports foods that name them.

## Setworks effects

The same stats, registered with Setworks as effect kinds under the same ids and ranges as the JAFS properties. A set bonus names them with two parameters, `operation` (`flat` or `percent`; `stamina_efficiency` and `shield_stability` are flat only) and `amount` (a plain decimal number), for example `.effect("jassintegrations:max_stamina", {operation: "percent", amount: "10"})`.

- Setworks checks each effect when it loads the definitions. An unknown operation, a number it cannot read, or an amount outside the range disables the bonus and, by Setworks' rule, every set that bonus requires; the game log names the reason.
- Active bonuses add up, flat and percent separately; a percent total below -100 counts as -100.
- A bonus applies while Setworks counts it as active and ends when the bonus ends, also when it ends at a respawn or dimension change (Setworks 1.1.0 withdraws it then). Death ends every bonus; the respawn applies the active ones again.
- A bonus without its own description shows each effect by name, for example "+10% Maximum Stamina" (two decimal places at most).
- The values reach JASS through a contextual provider, `jassintegrations:setworks`. With the Setworks integration switched off, Setworks reports these effects as unknown and disables their bonuses and sets.

## Statusworks contribution types

Registered with Statusworks 1.2.0 or later as contribution types, so a status, pool or mark definition can name them (`contributeType(id, form, value)` in scripts, `Contribution.type(id, form, value)` in Java). The flat ids, units and signs are the same as the JAFS properties; a percent type is the flat id with `_percent`.

| Contribution type | Unit of the value |
| --- | --- |
| `jassintegrations:max_stamina`, `jassintegrations:max_stamina_percent` | points, percent |
| `jassintegrations:stamina_regeneration`, `jassintegrations:stamina_regeneration_percent` | points per second, percent |
| `jassintegrations:regeneration_delay_reduction`, `jassintegrations:regeneration_delay_reduction_percent` | seconds, percent |
| `jassintegrations:stamina_efficiency` | points |
| `jassintegrations:shield_stability` | points |
| `jassintegrations:weight_reduction`, `jassintegrations:weight_reduction_percent` | weight points, percent |

- The values of all of a player's contributions add up (statuses, pools and marks together), flat and percent separately; a percent total below -100 counts as -100. There is no per-entry range, because Statusworks scales each value by stacks, amount or fill.
- A contribution counts while Statusworks keeps it on the player and changes with its value; the next stamina read uses the new totals. After a login, respawn or dimension change exactly the contributions Statusworks then has count.
- The types apply to players only; on other entities nothing changes. This mod adds no status, pool, mark or cooldown and saves nothing; Statusworks owns and saves the values.
- The values reach JASS through a contextual provider, `jassintegrations:statusworks`. With the Statusworks integration switched off, Statusworks reports every definition that names these types as invalid (unknown contribution type). With a Statusworks older than 1.2.0 the integration is off with one warning naming 1.2.0.

## Reskillable skill rules

With Reskillable 1.13.0 or later, a player's Reskillable skill levels give the stamina stats by the rules in `reskillable.skill_rules`, one per line, `<skill id>=<stat>,<amount per level>`:

- The skill id is a Reskillable registry id (`reskillable:agility`, `reskillable:mining`, or a skill another mod registers in Reskillable).
- The stat is one of the Statusworks contribution type names without `jassintegrations:` (`max_stamina`, `max_stamina_percent`, `stamina_regeneration`, `stamina_regeneration_percent`, `regeneration_delay_reduction`, `regeneration_delay_reduction_percent`, `stamina_efficiency`, `shield_stability`, `weight_reduction`, `weight_reduction_percent`), with the same units and signs.
- The amount is a finite decimal number given for each level above the first, `amount x (level - 1)`, so level 1 gives nothing; a negative amount is a penalty. There is no per-entry range.
- Default: `reskillable:agility=max_stamina,1`.
- A skill may have several rules, and identical lines each count. Rules add up per stat, flat and percent separately; a percent total below -100 counts as -100.
- A line that cannot be read logs one warning. A rule whose skill is not registered, or is switched off in Reskillable's config, is skipped with one warning once every mod is loaded. With `debug_logging` on, one line lists the rules in use. Rule changes need a restart.
- The bonus follows every level change Reskillable makes (the level-up button, `/reskillable setskilllevel`, `incrementskill`, `resetskill`, `resetall`) at once, and the player's current levels count after a login, respawn or dimension change. A level set by another mod without Reskillable's level event counts from JASS's next profile rebuild.
- The values reach JASS through a contextual provider, `jassintegrations:reskillable`. This mod saves nothing; Reskillable owns and saves the levels. Players only.

## Wings flight

With Wings 1.1.6 or later, a flying player pays `wings.flight_cost` stamina per second as a JASS continuous action.

- The rules are those of a movement cost, as for sprinting: weight raises the cost, Stamina Efficiency lowers it, stamina does not regenerate while it is paid, and there is no cost in Creative or while JASS gating (Inhibited) pauses spending. It never goes into debt.
- The cost is the same for all wings, in the chest slot and in the Baubles body slot. Taking off has no extra cost.
- While the flight cost is paid, JASS's sprint cost is not charged.
- At 0 stamina the flight stops, also when another action took the last of it. A flight cannot start at 0 stamina or below.
- The fall after a flight that stamina stopped does no fall damage at any food level. This ends on the ground, in water, when the wings come off, at death, and with a new flight of more than one second. It is not saved: after leaving and joining again during such a fall, Wings' own rules count.
- Every other fall, and the food and durability costs of flying, are left to Wings.
- With `flight_cost=0` or `enabled=false` this mod does nothing to flying, and sprinting in flight costs what JASS sets. The server's values count for every player, whatever the client's file says.
- With an older Wings the integration is off with one warning naming 1.1.6.

## CraftTweaker class

With CraftTweaker 4.1.20 or later, scripts of the main `crafttweaker` loader and later loaders (such as Setworks') can use `mods.jassintegrations.Stamina`; `#loader preinit` scripts cannot. Every method is static and takes the player (`IPlayer`) first.

| Method | Returns |
| --- | --- |
| `getStamina(player)` | stored stamina, below 0 in debt |
| `getVisibleStamina(player)`, `getDebt(player)`, `getMaxStamina(player)` | as `/stamina inspect` shows |
| `getRegeneration(player)`, `getRegenerationDelay(player)` | per second, seconds |
| `getEfficiency(player)`, `getWeight(player)` | Stamina Efficiency, Effective Weight |
| `getWeightBeforeModifiers(player)` | the weight before bonuses and penalties |
| `getStabilityBonus(player)` | the points added to the Stability of the blocking item; below 0 for a penalty |
| `isSpendingPaused(player)` | true while JASS gating (Inhibited) pauses spending |
| `setStamina(player, value)`, `restoreStamina(player, amount)`, `removeStamina(player, amount)` | the change made (positive for a gain) |
| `spendStamina(player, action, cost)`, `spendStamina(player, action, cost, movement)` | true when allowed, false when JASS refused |
| `canStartAction(player, action)` | whether such an action may start now |

- The direct changes work like JASS's `set`, `restore` and `spend`: clamped to the debt floor and the maximum, with no refusal, efficiency, cost event, Creative exemption or gating.
- `spendStamina` charges `cost` as an action with the id `action` under every JASS rule: refused at 0 stamina or below, Stamina Efficiency, the minimum cost, the cost event, debt, the Creative exemption and gating (true and nothing paid in Creative or while gated). `movement` true applies the weight multiplier. `canStartAction` does not pay and shows JASS's refusal feedback when it returns false.
- An action id must be a lower-case `namespace:path` id. A value or amount that is not a finite number, a negative amount or cost, or an invalid id changes nothing, returns 0 or false, and writes one warning to the CraftTweaker log.
- The methods act on the server. On the client, and for a player without a stamina session, every check returns 0 or false and nothing changes.
- With `crafttweaker.enabled=false` the class is not registered, and CraftTweaker reports scripts that name it.

## Compatibility notes

- Spartan Shields: the bash cost is charged by a Mixin into Spartan Shields' bash packet handler; a client Mixin skips the arm swing when the bash will be refused. If either target method is missing, the bash cost stays off with one warning and the rest of the integration runs.
- JASS refuses a mouse attack aimed at an entity or at air at 0 stamina, so a bash in that case is refused by JASS before Spartan Shields sees it.
- Quark row: needs Quark's Visual Stat Display on. It replaces only the JASS value lines; JASS's modifier lines stay as text. With JASS's `item_tooltips=shift`, the row is not drawn and JASS's "Hold Shift" hint stays. With JASS's `weight_system=ETERNALLY_OVERBURDENED`, the row has no weight icon.
- Action ids for JASS: `jassintegrations:shield_bash`, `jassintegrations:crossbow_load`, `jassintegrations:wings_flight`. Provider ids: `jassintegrations:spartan_weaponry`, `jassintegrations:spartan_shields`, `jassintegrations:quality_tools`, `jassintegrations:jafs`, `jassintegrations:setworks`, `jassintegrations:statusworks`, `jassintegrations:reskillable`. Scripts choose their own action ids for `spendStamina`.

## License

MIT. See [LICENSE](LICENSE). The icon atlas includes a copy of the JASS stamina bolt (same author, MIT).
