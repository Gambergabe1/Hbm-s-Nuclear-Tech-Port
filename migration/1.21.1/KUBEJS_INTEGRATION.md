# KubeJS Integration Status

KubeJS is optional. HBM has no compile-time dependency on it and runs without it.

## What works

Checked on a dedicated server with KubeJS 2101.7.2-build.382:

- KubeJS loads alongside HBM.
- Scripts can add recipes to all 36 HBM recipe types, and the recipes are present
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

## Radiation, bombs and kits

What an item does to whoever carries it is the data map `hbm:hazards`:
`{ "values": { "minecraft:emerald": { "radiation": 5, "heat": 3, "blinding": true } } }`.
Radiation is in RAD/s per item, heat in seconds of fire; all three are optional.

What radiation turns a creature into is the entity type data map
`hbm:radiation_mutations`: `{ "into": "minecraft:mooshroom", "rads": 500, "chance": 1 }`.

Tags: `#hbm:radiation_immune` (entity types), `#hbm:shields_eyes` (helmets that
protect from blinding items) and `#hbm:supports_waste_plants` (blocks).

Bombs and their parts are made with `hbm:assembling` recipes. Which part goes in
which slot is fixed. Kits hold what the loot tables `hbm:kits/<kit>` list.

The electric furnace uses vanilla smelting recipes, which KubeJS already covers.

## Testing it

```
./gradlew runServer -Pwith_kubejs
./gradlew runClient -Pwith_kubejs -Pquickplay_world=<save name>
```

Scripts go in `runs/server/kubejs/server_scripts/` or the client equivalent.

## Not done

- Machines that are not ported yet have no recipe type, so there is nothing to script.
- No HBM-specific KubeJS events (radiation, reactor meltdown).
