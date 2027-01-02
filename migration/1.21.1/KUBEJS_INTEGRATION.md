# KubeJS Integration Status

KubeJS is optional. HBM has no compile-time dependency on it and runs without it.

## What works

Checked on a dedicated server with KubeJS 2101.7.2-build.382:

- KubeJS loads alongside HBM.
- Scripts can add recipes to all 43 HBM recipe types, and the recipes are present
  in the recipe manager afterwards:

  ```js
  ServerEvents.recipes(event => {
    event.recipes.hbm.shredding('3x minecraft:gravel', 'minecraft:cobblestone')
    event.recipes.hbm.pressing('minecraft:iron_bars', '#c:ingots/iron')
    event.recipes.hbm.pressing('minecraft:chain', '#c:ingots/iron').stamp('#hbm:stamps/wire')
    event.recipes.hbm.assembling('minecraft:piston', ['4x minecraft:cobblestone', '#c:ingots/steel']).duration(200)
    event.recipes.hbm.alloying('minecraft:netherite_scrap', ['minecraft:gold_ingot', '#c:ingots/steel'])
    // item results, fluid results, item ingredients, fluid ingredients
    event.recipes.hbm.chemistry(['2x minecraft:diamond'], [], ['3x minecraft:dirt'], [Fluid.of('minecraft:water', 1000)]).duration(40)
    event.recipes.hbm.centrifuging(['minecraft:diamond', '2x minecraft:dirt'], 'minecraft:cobblestone')
    event.recipes.hbm.gas_centrifuging(['minecraft:diamond', 'minecraft:dirt'], Fluid.of('hbm:uf6', 100)).weights([1, 3])
    event.recipes.hbm.soldering('minecraft:comparator').components(['2x minecraft:redstone']).board(['minecraft:stone'])
      .fluid(Fluid.of('minecraft:water', 300)).duration(50).power(60)
    // refinery, cracking tower, fraction tower, boilers
    event.recipes.hbm.refining([Fluid.of('minecraft:lava', 60), Fluid.of('hbm:oil', 40)], Fluid.of('minecraft:water', 100)).byproduct('minecraft:diamond')
    event.recipes.hbm.cracking([Fluid.of('hbm:diesel', 50)], Fluid.of('minecraft:lava', 100))
    event.recipes.hbm.fractioning([Fluid.of('hbm:oil', 50)], Fluid.of('minecraft:water', 100))
    event.recipes.hbm.boiling(Fluid.of('hbm:steam', 100), Fluid.of('hbm:lubricant', 1), 200)
    event.recipes.hbm.heat_exchanging('10x minecraft:water', '1x minecraft:lava', 200)
    // late oil machines; the last fluids of hydrotreating and coking are optional
    event.recipes.hbm.vacuum_distilling([Fluid.of('minecraft:lava', 10)], Fluid.of('minecraft:water', 50))
    event.recipes.hbm.reforming([Fluid.of('minecraft:lava', 10), Fluid.of('hbm:oil', 10)], Fluid.of('minecraft:water', 50))
    event.recipes.hbm.hydrotreating([Fluid.of('minecraft:lava', 10)], Fluid.of('hbm:ender', 50), Fluid.of('hbm:steam', 5))
    event.recipes.hbm.coking('minecraft:emerald', Fluid.of('minecraft:lava', 500), Fluid.of('hbm:oil', 50))
    event.recipes.hbm.liquefying(Fluid.of('minecraft:lava', 10), 'minecraft:stick')
    event.recipes.hbm.solidifying('2x minecraft:stick', Fluid.of('hbm:steam', 10))
    event.recipes.hbm.mixing(Fluid.of('minecraft:lava', 10), [Fluid.of('minecraft:water', 50)], '2x minecraft:stick').duration(30)
    // anvil
    event.recipes.hbm.anvil_construction(['2x minecraft:diamond', 'minecraft:emerald'], ['10x minecraft:dirt', '#c:ingots/steel']).chances([1, 0.25]).tier(2)
    event.recipes.hbm.anvil_smithing('minecraft:netherite_ingot', '4x minecraft:gold_ingot', '4x minecraft:netherite_scrap').tier(3)
    // arc welder
    event.recipes.hbm.welding('2x minecraft:diamond', ['4x minecraft:iron_ingot', '#minecraft:planks'], Fluid.of('minecraft:water', 500)).duration(40).power(300)
    // ore acidizer
    event.recipes.hbm.crystallizing('2x minecraft:diamond', 'minecraft:stick', Fluid.of('minecraft:water', 300)).duration(40)
    // foundry; 144 is one ingot
    event.recipes.hbm.crucible_smelting([{ material: 'hbm:gold', amount: 1152 }], 'minecraft:golden_apple')
    event.recipes.hbm.crucible_alloying([{ material: 'hbm:steel', amount: 16 }], [{ material: 'hbm:gold', amount: 8 }, { material: 'hbm:iron', amount: 8 }]).interval(4)
    event.recipes.hbm.casting('3x minecraft:diamond', 'hbm:mold_ingot', 'hbm:steel')
  })
  ```

- Standard `event.remove({ type: 'hbm:shredding', output: '...' })` filters run
  on HBM recipes.

The schemas are plain JSON in `src/main/resources/data/hbm/kubejs/recipe_schema/`.
KubeJS 2101 reads them from the data pack, so no Java plugin is needed. A new
HBM recipe type needs one more JSON file there.

- `pressing`: `.stamp(...)` is optional. Without it, any item in
  `#hbm:press_stamps` works.
- `assembling`: up to 12 ingredients with counts. `.duration(ticks)` defaults to
  100. Added recipes get their own template in the template folder.
- `alloying`: exactly two ingredients, used in the blast furnace.
- `chemistry`: up to 4 items and 2 fluids each way; pass `[]` for none. At least
  one result is needed. `.duration(ticks)` defaults to 100. Added recipes get a
  template like the ones for the assembler.
- `centrifuging`: one ingredient, 1 to 4 results, all of them every time.
- `gas_centrifuging`: one fluid, 1 to 4 results, of which one is picked each time.
  `.weights([...])` sets the odds (even by default); `.enriching(true)` makes the
  recipe need the enriching upgrade.
- `soldering`: `.components` (up to 3), `.board` (up to 2), `.solder` (1) and
  `.fluid` are all optional, but at least one item is needed. `.duration(ticks)`
  defaults to 200 and `.power(energy per tick)` to 100.

- `refining`: one fluid into 1 to 4 fluids, with an optional `.byproduct(item)`
  that appears once every 50 runs.
- `cracking`: one fluid into 1 or 2 fluids. The steam the tower uses is fixed.
- `fractioning`: one fluid into 1 or 2 fluids.
- `boiling`: result, fluid, temperature in °C. `.power(energy per tick)` is what
  the electric boiler uses and defaults to 400.

- `heat_exchanging`: result, fluid, heat in TU given off per run.
- `heat_boiling`: result, fluid, heat in TU used per run. For the large boiler.
- `turbine`: result, fluid, energy in HE made per run. For all steam turbines; the
  Leviathan only takes the four kinds of steam its lever can be set to.

- `vacuum_distilling`: one fluid into 1 to 4 fluids.
- `reforming`: one fluid into 1 to 3 fluids, with a catalytic converter in the machine.
- `hydrotreating`: 1 or 2 fluids made, the fluid, and a second fluid such as hydrogen.
- `coking`: result, fluid, and a fluid made on the side.
- `solidifying`: result, fluid.

The fluid is the key of these twelve types: a second recipe for the same fluid
does not run, so remove the HBM one first.

- `liquefying`: fluid made, one ingredient.
- `mixing`: fluid made, up to 2 fluids, and one ingredient with a count. Both inputs
  are optional. `.duration(ticks)` defaults to 100. The player picks the recipe on
  the mixer, so several may make the same fluid; they are listed by id.

- `anvil_construction`: up to 12 results and 12 ingredients. `.tier(n)` and
  `.maxTier(n)` limit the anvils, `.chances([...])` (0 to 1) makes results
  uncertain, and `.kind('construction' | 'recycling' | 'smithing' | 'none')` picks the mark on
  the icon.
- `anvil_smithing`: result, left stack, right stack. `.pattern(true)` keeps the
  left stack.
- `welding`: up to 3 ingredients and an optional fluid. `.duration(ticks)`
  defaults to 100 and `.power(energy per tick)` to 1000.
- `crystallizing`: result, one ingredient, fluid. `.duration(ticks)` defaults to 600.
- `crucible_smelting`: metals, then the item that melts into them. If several
  recipes take an item, the one with the fewest matching items runs.
- `crucible_alloying`: metals made, metals used; runs every `.interval(ticks)`.
  `.icon(item)` is shown on its crucible template.
- `casting`: result, mold, metal. The mold sets the amount.

## Metals and molds

Metals are files in `kubejs/data/<namespace>/hbm/foundry_material/<name>.json`:

```json
{ "name": "Testium", "light_color": "#FF88FF", "dark_color": "#440044", "molten_color": "#FF00FF" }
```

`"castable": false` makes a metal an additive: it goes into alloys but cannot be
poured. Minecraft asks once per world to
confirm "experimental settings" when a pack adds such files; HBM's own do not
cause that. The data map `hbm:molds` makes any item a mold:
`{ "capacity": 144, "large": false }`, where large ones go in the deep basin.

Firebox and heating oven fuels are the data map `hbm:firebox_fuels` (item to
factors for burn `time` and `heat`).

Engine fuels are the data map `hbm:combustion_fuels` (fluid to `grade` and
`energy` in HE per bucket):
`{ "values": { "hbm:diesel": { "grade": "high", "energy": 1370000 } } }`.
Grades are `low`, `medium`, `high`, `aero` and `gas`; each engine lists in its
tooltip how well it burns which.

What the flare stack burns is the data map `hbm:flare_fuels` (fluid to energy).
Which fluids fit a canister, gas tank or cell is set by the fluid tags
`#hbm:containers/canister`, `#hbm:containers/gas_canister` and
`#hbm:containers/cell`.

Blast furnace fuels are the NeoForge data map `hbm:blast_furnace_fuels` (item to
burn time in ticks), so a data pack can change them.

## Isotope machines

- `cyclotron`: result, target item, particle box. `.antimatter(mB)` defaults to 0.
- `transmuting`: result, ingredient. `.power(energy)` defaults to 5,000,000.
- `breeding`: result, ingredient. `.heat(level)` defaults to 1; fuel of that heat
  takes 1,000 ticks and hotter fuel is faster.
- `waste_cooling`: result, ingredient. `.duration(ticks)` defaults to 72000, the
  average with water on one side.
- `waste_decaying`: result, ingredient. `.duration(ticks)` defaults to 18000, and
  `.liquid(mB)` and `.gas(mB)` to 0.
- `isotope_separating`: 1 to 9 results, of which one is picked each time, and an
  ingredient, or `.fluid(...)` in its place. `.weights([...])` sets the odds,
  `.solution(mB)` (900) is what one input makes, `.consumption(mB)` (100) what one
  result takes, and `.laser('radio' | 'micro' | 'ir' | 'visible' | 'uv' | 'xray' | 'gamma' | 'drx')`
  the weakest laser that does it.
- `outgassing`: result and ingredient, or only the ingredient together with
  `.fluidResult(...)`. `.flux(amount)` defaults to 1000.

```js
event.recipes.hbm.isotope_separating(['minecraft:diamond', '3x minecraft:dirt'], 'minecraft:netherrack').laser('ir').weights([1, 9])
event.recipes.hbm.outgassing('minecraft:brick').flux(300).fluidResult(Fluid.of('hbm:tritium', 50))
```

Breeding reactor fuels are the data map `hbm:breeder_fuels` (item to `heat` and
how many `operations` it lasts).

## Guns and ammunition

Guns and ammunition are two item data maps, `hbm:guns` and `hbm:ammunition`.
Both work for any item, also one of your own or from another mod, and both are
synced to clients. Add entries from a server script; `/reload` applies them.

```js
// kubejs/startup_scripts/guns.js, for a gun of your own
StartupEvents.registry('item', event => {
  event.create('flintlock').maxDamage(500)
})
```

```js
// kubejs/server_scripts/guns.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/ammunition', { values: {
    // flint as a slow, weak bullet
    'minecraft:flint': { damage: 7, velocity: 3 },
    // a shell with 8 pellets that set fire to what they hit
    'minecraft:blaze_powder': {
      damage: { min: 3, max: 5 }, projectiles: 8, spread: 0.05, lifetime: 60,
      look: { shape: 'pellet' }, hit: { fire: 5 }
    },
    // a homing rocket
    'minecraft:firework_rocket': {
      damage: 10, velocity: 2, lifetime: 300, homing: { range: 64, angle: 60 },
      look: { shape: 'rocket' }, impact: { explosion: { radius: 3, breaks_blocks: false } }
    }
  }})

  event.json('hbm:data_maps/item/guns', { values: {
    'kubejs:flintlock': {
      primary: {
        ammo: ['minecraft:flint', '#hbm:gun_ammo/9mm'],
        interval: 8, magazine: { capacity: 4, reload_time: 15, single: true },
        sounds: { shot: 'hbm:weapon.revolvershoot', loaded: 'hbm:weapon.revolverreload' }
      },
      crosshair: 'circle'
    }
  }})

  // every gun that takes .44 Magnum now takes flint as well
  event.json('hbm:tags/item/gun_ammo/44_magnum', { values: ['minecraft:flint'] })
})
```

Notes:

- An entry replaces the built-in one for that item completely.
- **Gun**: `primary`, optional `secondary` (use button) and `crosshair` (`none`,
  `cross`, `fluted_cross`, `classic`, `circle`, `split`, `arrows`, `box`,
  `circumflex`, `radiation`).
- **Mode**: `ammo` (items and `#tags`, first match is used first), `interval` in
  ticks (10), `automatic`, `rounds_per_shot`, `magazine` (without one the gun
  shoots straight from the inventory), `charge_time`, `spin_up`, `sounds`
  (`shot`, `pitch`, `every`, `reload`, `loaded`, `start`, `stop`) and `modifiers`
  (`damage`, `velocity`, `spread`, `fire`, `guided`, `projectiles`, `homing`,
  `look`, `particle`, `impact`), which change the ammunition for this gun only.
  Also `ammo_use` (items per shot from the inventory, 1; fractions add up, 0 needs
  none), `recoil` (pushes the shooter back) and `backfires` (kills the shooter).
  `sounds.every` is the least number of ticks between two shot sounds.
- **Beam**: a mode with `beam` hits at once instead of firing projectiles:
  `damage` (the ammunition's own damage does not count), `damage_type`, `range`
  (100), `bounces`, `pierces`, `splash`, `splinters`, `growth` (multiplies the
  damage while it stays on a target), `sways`, `color`, `width`, `duration`.
- **Overcharge**: with `overcharge` next to `beam`, holding the button takes one
  item every `interval` ticks, up to `max`, and releasing it shoots with `damage`
  for each. After `limit` ticks it blows up in the shooter's hands.
- **Ammunition**, in flight: `damage`, `rounds` per item, `projectiles`, `wear`
  (10), `velocity` (5), `spread` (0.005), `gravity`, `lifetime` (100), `pierces`,
  `breaks_glass`, `breaks_blocks`, `guided`, `drag`, `ricochet`, `homing`, `split`,
  `particle`, `look`.
- On a creature, `hit`: `fire`, `effects`, `true_damage`, `radiation`,
  `armor_damage`, `kill_chance`, `cures`, `empties_inventory`, `drops`. Where it ends,
  `impact`: `explosion`, `nuclear`, `energy_sphere`, `annihilates`, `emp`,
  `shrapnel`, `mushroom_cloud`, `burst`, `gas`, `barrage`, `black_hole`, `freezes`, `jolt`,
  `particles`, `lightning`, `places` (blocks it leaves behind). `energy_sphere`
  is a radius, or `{ radius, cleansing: true }` for a solinium explosion.
  The built-in files show each of them in use:
  `data/hbm/data_maps/item/ammunition.json` and `guns.json`.
- Each shot costs the gun `wear` points of durability. A worn-out gun stops
  firing but does not break. An item without durability never wears out.
- Calibres are tags: `#hbm:gun_ammo/<calibre>`, for example `44_magnum`, `5_56`,
  `9mm`, `12_gauge`, `rocket`, `grenade`, `mini_nuke`.
- Held guns of this mod are drawn from `assets/<namespace>/gun_models/<item>.json`
  in a resource pack. Items from KubeJS use their normal item model.

```js
// kubejs/server_scripts/beams.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/ammunition', { values: { 'minecraft:redstone': {} } })
  event.json('hbm:data_maps/item/guns', { values: {
    // a ray that bounces off three walls and gets 20 shots out of each redstone
    'minecraft:blaze_rod': {
      primary: {
        ammo: ['minecraft:redstone'], ammo_use: 0.05, interval: 2, automatic: true,
        beam: { damage: 3, damage_type: 'minecraft:magic', range: 48, bounces: 3, color: '#FF4020' }
      }
    }
  }})
  // dropping a nether star opens a small black hole that soon closes again
  event.json('hbm:data_maps/item/volatile_items', { values: {
    'minecraft:nether_star': { black_hole: { size: 0.3, kind: 'singularity' } }
  }})
})
```

`hbm:volatile_items` is a data map of items that go off when they are dropped and
touch the ground or burn. An entry takes the same fields as `impact` above. The
server config option `volatile_items` turns all of them off. Black holes are
`singularity`, `counter_resonant`, `super_heated`, `raging` or `black_hole`; only
the last one stays until something from the item tag
`#hbm:collapses_black_holes` falls in. `lifts: { radius: 25, height: 75 }` takes
the ground and everyone on it up into the air.

## Grenades

`hbm:grenades` is an item data map, synced to clients. Any item with an entry can
be thrown with the use button.

```js
// kubejs/server_scripts/grenades.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/grenades', { values: {
    'minecraft:snowball': {
      fuse: 30,
      impact: {
        explosion: { radius: 2, breaks_blocks: false },
        places: [{ block: 'minecraft:snow', radius: 3, on_ground: true }]
      },
      fragments: [{ item: 'minecraft:spectral_arrow', count: 12, direction: 'up' }]
    }
  }})
})
```

- `fuse` in ticks; without one it goes off when it hits something. `speed` (1.5),
  `bounce` (0.375, above 1 it gains speed), `arming_time` (hits something earlier:
  it drops as an item), `persistence` (chance to go on after going off), `fire`,
  `loosens` (blocks in this radius fall), `erases` (deletes everything in this
  range, bedrock too), `sound`, `flare` (`duration`, `color`) and `model`
  (`model`, `texture`, `scale`).
- `impact` is the same as for ammunition.
- `fragments` is a list of `item`, `count`, `direction` (`any`, `up`, `down`,
  `along`), `speed`, `spread` and `damage` (arrows only). The item can be
  ammunition, another grenade or an arrow. `sputters` (`after`, `fragments`)
  throws fragments in every tick before it goes off.
- Dispensers throw the grenades of this mod, not items that became one by data.

## Turrets

`hbm:turrets` is a **block** data map, synced to clients. It decides how each of
the mod's turrets sees, turns and shoots. An entry replaces the built-in one.

```js
// kubejs/server_scripts/turrets.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/ammunition', { values: {
    'minecraft:iron_nugget': { damage: 1, rounds: 5 }
  }})
  event.json('hbm:data_maps/block/turrets', { values: {
    'hbm:turret_light': {
      sight: { range: 48, min_range: 0, yaw_speed: 30, pitch_speed: 20, elevation: 60 },
      fire: { interval: 4, height: 0.87, barrel: 1.4, sound: 'hbm:weapon.rifleshoot' },
      ammo: ['hbm:turret_light_ammo', 'minecraft:iron_nugget']
    }
  }})
})
```

- `sight`: `range` (32), `min_range` (3), `player_range`, `elevation` and
  `depression` (30), `yaw_speed` (4.5) and `pitch_speed` (3) per tick,
  `tolerance` (5), all angles in degrees; `thermal` (sees the invisible, true),
  `through_walls` and `only` (a `#tag` of entity types).
- `energy`: `capacity`, `per_tick` (100), `per_shot`. Without it the turret needs
  no power. The small turrets have no connection for power.
- `fire`: `interval`, `spin_up`, `velocity` (multiplies that of the ammunition),
  `height` and `barrel` (where shots come from), `sound`, `volume`, `pitch`,
  `start_sound`, `reload_sound`.
- `ammo`: items and `#tags`. Each needs an entry in `hbm:ammunition`, whose
  `rounds` says how many shots an item has. `magazine` (`capacity`,
  `reload_time`) adds a pause.
- `hitscan` hits at once instead of firing projectiles: `damage`, `chance`,
  `damage_type`, `relentless`, `fire`, `beam` (`color`, `width`, `duration`).
- `fluid` burns a fluid of the data map `hbm:flare_fuels` instead: `capacity`,
  `per_shot`, `ammunition`, `damage` (for each unit of heat), `refills`.
- `upgradable` puts upgrades where the ammunition goes, `autonomous` makes the
  turret shoot at everyone without a menu.
- Entity type tags: `hbm:turret_machines` (what the button for machines means) and
  `hbm:turret_ignored` (never shot at). `hbm:missiles` is what the CIWS shoots at.
- Ammunition has a `fuse` now: it goes off that many blocks from a creature.

## Missiles

`hbm:missiles` is an **item** data map, synced to clients. Any item with an entry
can stand on a launch pad and fly. An entry replaces the built-in one.

```js
// kubejs/server_scripts/missiles.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/missiles', { values: {
    'minecraft:firework_rocket': {
      label: 'Homemade',
      acceleration: 2,
      health: 5,
      warhead: { impact: { explosion: { radius: 4 } }, ignites: 6 },
      debris: [{ item: 'minecraft:paper', count: 3 }],
      model: { model: 'hbm:models/missile_v2.obj', texture: 'hbm:textures/models/missiles/missile_v2.png' }
    }
  }})
})
```

- `label` (a text component) is shown in the tooltip, which lists the rest itself.
- `acceleration` decides how fast it gets to speed, `health` how much damage it
  takes before it falls apart into `debris`.
- `warhead`:
  - `blast`: `radius`, `fallout`, `fire`, `mushroom_cloud`, `depth` (repeats the
    blast that far into the ground).
  - `ignites` and `burns`: radius of the fire, on what can burn or on everything.
  - `heat`: `radius` (up to 128) and `cold`, a wave that scorches or freezes.
  - `builds`: a list of `block` (a block state) and `reach`, cubes around the point
    of impact.
  - `impact`: the same as `impact` of ammunition.
- `split`: `count` bomblets, `spread`, `early` (on the way instead of above the
  target) and `into`: `warhead`, `gravity`, `scale`, and `sheds` for bomblets
  that drop bomblets.
- `interceptor` (`range`, `radius`, `damage`) hunts entities of the tag
  `hbm:missiles` and needs no target.
- The item component `hbm:missile_target` (`{x: 0, z: 0}`) marks the target. Any
  item that has it works in the launch pad, not just designators.

## Fusion reactor and combination oven

```js
ServerEvents.recipes(event => {
  // heat does the work; the item, the fluid or both come out
  event.recipes.hbm.combination('minecraft:dirt').result('minecraft:mud').byproduct('50x minecraft:water')
  event.recipes.hbm.combination('minecraft:gravel', 'minecraft:flint')
  event.recipes.hbm.combination('minecraft:ice').byproduct('1000x minecraft:water')
  // plasma heater: exactly two fuels; the last number is the HE for one run, and up to 50 runs fit in a tick
  event.recipes.hbm.plasma_heating('4x hbm:plasma_dt', ['2x hbm:deuterium', '1x minecraft:lava'], 5000)
  // fusion reactor: the last number is the breeding level the plasma needs
  event.recipes.hbm.fusion_breeding('minecraft:diamond', 'minecraft:coal_block', 2)
})

ServerEvents.generateData('after_mods', event => {
  // any item that can wear out can line the reactor; it loses one point of durability a tick
  event.json('hbm:data_maps/item/fusion_shields', { values: {
    'minecraft:elytra': { max_temperature: 40000, texture: 'hbm:textures/models/iter/torus_desh.png' }
  } })
})
```

- `hbm:fusion_plasmas` is a **fluid** data map with what a plasma does in the
  reactor: `steam`, `breeding_level`, `byproduct` with `byproduct_time` (the
  average number of ticks for one) and the `color` of the glow. Its temperature
  is that of the fluid. A plasma at or above the `max_temperature` of the shield,
  in °C, makes the reactor burst.

## Watz reactor

Pellets and absorbers are in the item data map `hbm:watz_fuels`, and what the rivet gun bolts together is in the block
data map `hbm:bolting`. Both can be extended, and the tooltip and the hint in the world follow along. The reactor cools
itself with everything in the fluid tag `#hbm:watz_coolants` that has a `heat_boiling` recipe.

```js
// A custom pellet: gives off some flux by itself, and reacts to the flux around it
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/watz_fuels', { values: {
    'minecraft:nether_star': {
      yield: 1000000,                 // flux until it is used up, 500,000,000 by default
      passive_flux: 500,
      heat_per_flux: 20,              // TU
      mud_per_flux: 0.001,            // mB
      reaction: { type: 'linear', factor: 1.2 },
      heat_divisor: { type: 'square_root', factor: 0.05, offset: 400 },
      depleted: 'minecraft:coal'
    },
    // an absorber has an absorption instead of a reaction
    'minecraft:lapis_lazuli': { absorption: { type: 'square_root', factor: 20 }, depleted: 'minecraft:gravel' }
  } })
  // what the rivet gun does to a block
  event.json('hbm:data_maps/block/bolting', { values: {
    'minecraft:iron_block': { into: 'minecraft:smithing_table', bolts: { tag: 'c:ingots/iron', count: 2 } }
  } })
})

// another coolant; it also needs a heat_boiling recipe
ServerEvents.tags('fluid', event => event.add('hbm:watz_coolants', 'minecraft:water'))
```

A curve is `factor * f(x / divisor + offset) + base`, where `x` is the flux around the pellet, or the heat of the
reactor for `heat_divisor`, and `f` is one of `linear`, `square_root`, `quadratic`, `logarithmic` and `constant`. Items
that are not pellets of this mod work too, one per slot, but only the mod's own pellets show their values in the tooltip.

## Dark fusion core

```js
// kubejs/server_scripts/dark_fusion.js
ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/item/dfc_cores', { values: {
    'minecraft:nether_star': { power: 300, heat: 2, fuel: 1 }
  }})
  event.json('hbm:data_maps/item/dfc_catalysts', { values: {
    'minecraft:blaze_powder': { color: '#FF8000', power_bonus: 5000, power: 1.2, heat: 1.5, fuel: 1 }
  }})
  event.json('hbm:data_maps/item/dfc_lenses', { values: {
    'minecraft:glass': { durability: 100000, field: 0.25, drain: 2 }
  }})
  event.json('hbm:data_maps/fluid/dfc_fuels', { values: {
    'minecraft:lava': { efficiency: 0.5 }
  }})
  // what protects from the heat of a running core, as a full suit
  event.json('hbm:tags/item/core_protection', { values: [
    'minecraft:netherite_helmet', 'minecraft:netherite_chestplate', 'minecraft:netherite_leggings', 'minecraft:netherite_boots'
  ]})
})

ServerEvents.recipes(event => {
  event.recipes.hbm.spark_infusion('minecraft:netherite_ingot', '#c:ingots/gold', 5000000)
})
```

- `hbm:spark_infusion` is what an emitter's beam does to a tungsten crate: result,
  ingredient and the sparks for one item, which may be more than an `int` holds.
  Everything else in the crate is smelted with the vanilla smelting recipes.
- `hbm:dfc_cores`, `hbm:dfc_catalysts` and `hbm:dfc_lenses` are item data maps and
  `hbm:dfc_fuels` is a **fluid** data map; all are synced, so the values show up
  in the tooltips. `power`, `heat`, `fuel`, `field`, `drain` and `efficiency` are
  factors; `power_bonus` is in sparks and may be negative. Colors are `'#RRGGBB'`.
- A core that gets more heat than its field holds for a second breaks out.
- `#hbm:core_protection` holds the armor that keeps the heat of a running core
  off, and `#hbm:heavy_core_protection` what helps close to it.

## Particle accelerator, S.A.F.E. reactor and Book of Boxcars

```js
// kubejs/server_scripts/collider.js
ServerEvents.recipes(event => {
  // one or two results, the two items to shoot, the momentum, and whether it takes a linear accelerator
  event.recipes.hbm.particle_collision(['minecraft:diamond', 'minecraft:emerald'], ['minecraft:coal', 'minecraft:dirt'], 1000, true)
  event.recipes.hbm.particle_collision(['2x minecraft:coal'], ['minecraft:stone', 'minecraft:apple'], 500)
  // result, one to four ingredients in reading order
  event.recipes.hbm.book_crafting('minecraft:elytra', ['minecraft:feather', '#minecraft:planks'])
})

ServerEvents.generateData('after_mods', event => {
  event.json('hbm:data_maps/block/collider_coils', { values: { 'minecraft:gold_block': 20 } })
  event.json('hbm:tags/block/collider_plating', { values: ['minecraft:iron_block'] })
  event.json('hbm:data_maps/item/safe_cores', { values: {
    'minecraft:nether_star': { power: 100000000, antimatter: 20, antischrabidium: 20, coolant: 100, coolant_recovery: 400, kind: 'black_hole', size: 0.3 }
  }})
})
```

- The momentum of a particle is the sum of the strengths of all the coils it has
  passed, eight for each block of the way. If several recipes fit, the one with
  the highest momentum that was reached is made.
- `hbm:collider_coils` is a **block** data map; the strength is shown in the
  tooltip. `#hbm:collider_plating` and `#hbm:collider_analysis` hold the blocks
  for the outer wall and for the analysis chamber.
- `hbm:safe_cores` is an item data map, also shown in the tooltip: `power` in HE
  per tick, the rest in mB per tick. `kind` is one of `singularity`,
  `counter_resonant`, `super_heated`, `black_hole` and `raging`; `size` and `pull`
  are optional, and so is `grows_into`, an item it becomes some time.

## Radiation, bombs and kits

What an item does to whoever carries it is the data map `hbm:hazards`:
`{ "values": { "minecraft:emerald": { "radiation": 5, "heat": 3, "blinding": true } } }`.
Radiation is in RAD/s per item, heat in seconds of fire. `"digamma"` is in DRX/s
per item: every DRX halves the health of a player for good, and 10 kill.
`"explosion_radius"` makes an item unstable: after 72,000 ticks divided by the
radius, in an inventory or on the ground, it sets off a nuclear explosion. All of
them are optional. `"asbestos"` and `"coal"` are what the dust of an item does to
the lungs. A full suit of `#hbm:digamma_protection` keeps digamma off.

What radiation turns a creature into is the entity type data map
`hbm:radiation_mutations`: `{ "into": "minecraft:mooshroom", "rads": 500, "chance": 1 }`.

Tags: `#hbm:radiation_immune` (entity types) and `#hbm:supports_waste_plants`
(blocks). What protects from blinding items, gases and dust is the data map
`hbm:hazard_protection`, see below.

What the power fist's decontaminator turns blocks into is the **block** data map
`hbm:decontamination`: `{ "into": "minecraft:grass_block", "chance": 0.67 }`.

Bombs and their parts are made with `hbm:assembling` recipes. Which part goes in
which slot is fixed. Kits hold what the loot tables `hbm:kits/<kit>` list.

The electric furnace uses vanilla smelting recipes, which KubeJS already covers.

## Tools, armor, catalogs and other content

```js
// kubejs/server_scripts/more.js
ServerEvents.recipes(event => {
  // an offer in a Bobmazon catalog: what, in which catalog, for how many bottle caps
  event.recipes.hbm.bobmazon('3x minecraft:diamond', 'tools', 7)
  event.recipes.hbm.bobmazon('minecraft:elytra', 'tools', 64)
    .requirement({ advancement: 'hbm:boboil', icon: 'hbm:bob_oil' })
    .review({ comment: 'Would fly again', rating: 9, author: 'Steve' })
    .position(-5)
})

ServerEvents.generateData('after_mods', event => {
  // what a tool does besides digging and hitting
  event.json('hbm:data_maps/item/tool_abilities', { values: {
    'minecraft:netherite_pickaxe': {
      break: [{ type: 'hammer', level: 1 }, { type: 'vein_miner', level: 4 }, { type: 'silk_touch' }],
      hit: [{ type: 'stun', level: 3 }]
    }
  }})
  // what a full suit does; the key is its chestplate
  event.json('hbm:data_maps/item/armor_sets', { values: {
    'minecraft:netherite_chestplate': {
      effects: [{ effect: 'minecraft:strength', amplifier: 1 }],
      protection: { threshold: 2, modifier: 0.8, explosions: 0.5 },
      features: ['fireproof', 'geiger']
    }
  }})
  // what a helmet or mask keeps off
  event.json('hbm:data_maps/item/hazard_protection', { values: { 'minecraft:turtle_helmet': ['sand', 'light'] } })
  // what a custom missile can be built from
  event.json('hbm:data_maps/item/missile_parts', { values: {
    'minecraft:compass': { type: 'chip', inaccuracy: 0.05 }
  }})
  event.json('hbm:data_maps/block/meteorite_ores', { values: { 'minecraft:ancient_debris': 2 } })

  event.json('kubejs:hbm/siren_track/bell', {
    name: 'Bell', sound: 'minecraft:block.bell.use', type: 'loop', color: '#FFCC00', range: 200
  })
  event.json('kubejs:hbm/guide_book/rules', {
    title: 'House Rules', pages: [{ title: 'First', text: 'No bombs indoors.' }]
  })
  event.json('hbm:tags/item/bottle_caps', { values: ['minecraft:gold_nugget'] })
  event.json('hbm:tags/block/lockable', { values: ['minecraft:chest'] })
})
```

- `bobmazon`: the catalogs are `materials`, `machines`, `weapons`, `tools` and
  `hidden`. Everything after the price is optional. Offers with a lower position
  come first. Customers pay with anything in `#hbm:bottle_caps`.
- `hbm:tool_abilities`: to `break` belong `hammer`, `vein_miner`, `silk_touch`,
  `fortune`, `smelter`, `shredder`, `centrifuge`, `crystallizer`, `mercury` and
  `explosion`, to `hit` `beheader`, `chainsaw`, `fire`, `phosphorus`, `radiation`,
  `stun` and `vampire`. `depth_rock: true` lets a tool mine depth rock.
- `hbm:armor_sets`: `threshold` is taken off every hit, `modifier` is a factor for
  the rest, `cap` the most damage that one hit does and `yield` the damage that
  breaks through. `resistances` maps damage types or their tags to factors, and
  `sounds` has `step`, `jump` and `land`. Features are `fireproof`, `geiger`,
  `hud`, `vats`, `thermal`, `life_support`, `jetpack`, `rocket_boots`, `glider`,
  `deflects`, `sprint_boost`, `slow_fall`, `fast_fall` and `hard_landing`.
- `hbm:hazard_protection`: `light`, `sand`, `bacteria`, `nerve_agent`, `rad_gas`,
  `particle_coarse`, `particle_fine`, `gas_chlorine`, `gas_corrosive` and
  `gas_monoxide`.
- `hbm:missile_parts`: a `type` of `chip`, `warhead`, `fuselage`, `fins` or
  `thruster`. The entries in `data/hbm/data_maps/item/missile_parts.json` show the
  other fields. What flies on which fluid is in the fluid tags
  `#hbm:missile_fuel/<fuel>` and `#hbm:missile_oxidizer/<fuel>`, and solid fuel is
  the item tag `#hbm:missile_solid_fuel`.
- `hbm:meteorite_ores` is a **block** data map with the weight of each ore.
- Siren tracks, airstrikes and manuals are data pack registries: files in
  `data/<namespace>/hbm/siren_track`, `airstrike` and `guide_book`. Each of them
  becomes a variant of the siren cassette, the airstrike designator or the manual.
- Loot tables: `hbm:supply_crates/<crate>`, `hbm:supply_drop` and
  `hbm:duds/<dud>` besides the kits.
- Tags: `#hbm:lockable` (blocks that take a padlock), `#hbm:crate_openers`,
  `#hbm:burglar_clothes` and `#hbm:chainsaw_drops`.
- How worn armor looks is a resource pack matter: `assets/hbm/armor_models/<item>.json`.
- The solar tower boiler runs the same `hbm:heat_boiling` recipes as the boiler
  that stands on a heater.

## Testing it

```
./gradlew runServer -Pwith_kubejs
./gradlew runClient -Pwith_kubejs -Pquickplay_world=<save name>
```

Scripts go in `runs/server/kubejs/server_scripts/` or the client equivalent.

## Not done

- Machines that are not ported yet have no recipe type, so there is nothing to script.
- No HBM-specific KubeJS events (radiation, reactor meltdown).
