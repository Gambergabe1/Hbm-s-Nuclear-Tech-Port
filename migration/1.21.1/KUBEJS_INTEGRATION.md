# KubeJS Integration Status

KubeJS is optional. HBM has no compile-time dependency on it and runs without it.

## What works

Checked on a dedicated server with KubeJS 2101.7.2-build.382:

- KubeJS loads alongside HBM.
- Scripts can add recipes to all four HBM recipe types, and the recipes are present
  in the recipe manager afterwards:

  ```js
  ServerEvents.recipes(event => {
    event.recipes.hbm.shredding('3x minecraft:gravel', 'minecraft:cobblestone')
    event.recipes.hbm.pressing('minecraft:iron_bars', '#c:ingots/iron')
    event.recipes.hbm.pressing('minecraft:chain', '#c:ingots/iron').stamp('#hbm:stamps/wire')
    event.recipes.hbm.assembling('minecraft:piston', ['4x minecraft:cobblestone', '#c:ingots/steel']).duration(200)
    event.recipes.hbm.alloying('minecraft:netherite_scrap', ['minecraft:gold_ingot', '#c:ingots/steel'])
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

Blast furnace fuels are the NeoForge data map `hbm:blast_furnace_fuels` (item to
burn time in ticks), so a data pack can change them.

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
