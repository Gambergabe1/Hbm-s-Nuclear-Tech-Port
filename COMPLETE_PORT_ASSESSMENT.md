# HBM Nuclear Tech - Complete Port Assessment

## Session update (2027-01-02)

**Numbers, counted on a running server:** 3,406 items, 868 blocks, 139 block
entity types, 102 menus, 47 entity types and 43 recipe types of its own are
registered, with 6,668 recipes. The numbers in the sections below are older.

**Build and run status:** `./gradlew build` succeeds. The dedicated server starts
without errors, with and without KubeJS, and no recipe fails to load.

**Items:** every legacy item that was a real item now has a counterpart. Some of
them still wait for a source or for the machine they belong to. Machines that are
missing below also count as missing items, as their blocks do not exist yet.

**Blocks:** 143 legacy names have no block of the same name. Around a third of
these are not needed any more: the filler blocks of old multiblock machines and
the lit twins of furnaces. The large pieces that are missing are
the AMS, conveyors and cranes, the industrial generator, the mining laser and the excavator, and some RBMK parts.

**Survival progression:** 2,634 of 3,394 items can be obtained, according to the
same static check as before, which now also counts what creatures drop. 259 have a
recipe but are out of reach, mostly because of the runes and the last exotic metals.

**New since the last update, tried in game unless noted:**
- **Remaining bombs, lamps and jungle bricks:** the custom nuke, the balefire bomb
  with its timer, the multi purpose bomb, the firework battery, the demon lamp, the
  spinny light, the turret telemetry linker, and the glyph and trap bricks.
  - The custom nuke was set off with a conventional and with a nuclear charge, and it
    fell through a hole with the falling part in it. The thermonuclear, salted,
    schrabidium, solinium and last stages of it have not been set off.
  - All fifteen traps were sprung once. The dungeon they belong to is still missing,
    so they only come from the creative menu, like the glyphs.
  - New data maps, which packs and KubeJS can extend: `modular_bomb_items`,
    `modular_bomb_fluids` (what goes into a custom nuke and what it does) and
    `multi_bomb_fillers`. Tags: `balefire_bomb_batteries` and `drops_modular_bomb`.
  - Not tried: the sounds, and crafting these blocks in survival.
- **Furnaces, generators and tanks:** the iron, steel, nuclear and arc furnaces, the
  microwave, the turbofan, the radiation-powered engine, the Tesla coil, the Big-Ass
  Tank 9000 and the magnetic tank Orbus.
  - Antimatter blows up the Big-Ass Tank but not Orbus. The fastest setting still blows
    up the microwave. The turbofan pulls creatures into its blades and burns what stands
    behind it with an afterburner.
  - New data maps, which packs and KubeJS can extend: `iron_furnace_fuels` (how much
    longer a fuel burns), `steel_furnace_bonus` (extra output in percent) and
    `fluid_dangers` (the signs on the Big-Ass Tank). Tags: `arc_electrodes` and
    `tesla_power_sources`.
  - Not tried: the sounds, and crafting the machines in survival.
- **Creatures:** the mask man, the radiation elemental, the FBI agent, the duck and
  Quackos, the Tesla crab, the taint crab and the thermonuclear cat, with their
  drops. The cyber crab was rewritten, and twelve spawn eggs were added.
  - Who comes by themselves: the mask man to irradiated players who hide
    underground, elementals after a reactor meltdown, and FBI raids, which are off
    by default. How often and how many is in the common config.
  - The duck comes with a key (O by default), once per player.
  - The meteor and the glowing spawner block make crabs and glowing ones.
  - Not tried: cats changed by a real nuclear explosion (the change itself works),
    the rare drops in a normal fight, and sounds.
- For scripts: what creatures shoot is a datapack registry (`hbm/projectile`). What
  agents break (`hbm:raided`), which armor insulates (`hbm:faraday_armor`), loot
  tables and radiation mutations can be changed as well. A projectile, a mutation
  and a raided block were added on a server with KubeJS.
- **Small nuclear reactor:** twelve rods, water and coolant in, three grades of
  steam out. What stands at its open sides changes how it works, water next to it
  flows in, a breeder next to it gets heat, and it glows blue in water. Without
  coolant it melted down.
  - Two small reactors that drive each other have not been tried.
- **Big nuclear reactor:** built in layers around the reactor computer, with
  hatches, an inserter and an ejector for chests. It ran with uranium at different
  rod positions, gave steam to pipes and to hatches, and melted down without
  coolant. Filling empty rods with waste in its window has not been seen.
  - Unlike the original, it also takes blocks of MOX fuel.
- **Reactor remote control and sensor:** shows a reactor, moves its rods, switches
  with redstone, and shuts the reactor down when coolant runs low. The number keys
  and the mouse wheel have not been tried.
- **Titanium and advanced factories:** smelt two or four stacks at once and get
  faster with every batch. They were watched up to speed 3, not at full speed.
- **Structure wand:** builds both factories, the big reactor, the particle
  accelerator and the S.A.F.E. reactor for players in creative mode. All five
  work as built.
- For scripts: rods (`reactor_rods`) and side blocks (`reactor_side_blocks`) are
  data maps; fuels of the big reactor (`hbm/reactor_fuel`) and structures of the
  wand (`hbm/wand_structure`) are datapack registries. One of each was added on a
  server with KubeJS.
- **Bosses:** the hunter chopper, the martian ship and Balls-O-Tron Prime, with
  their weapons, drops and spawn items. Each was fought and killed in game.
  - Not tried: saving and loading the worm in the middle of a fight, sounds, and
    the chopper's mines under a player.
- **Satellites:** all eight, with the ID manager that links them to chips, the
  control interface and the designator.
  - The interface shows a live map of the surface, of ores or of creatures, and a
    click on the map fires the death ray. The designator teleports with the
    resonator and brings Gerald down. His crater was tried with a quarter of its
    radius, not at the full 600 blocks.
  - On flat worlds the crater is at the height of the ground. The original puts it
    at sea level, where it would hang in the air.
  - Scripts can turn any item into a satellite, a Soyuz skin or a colored ore
    through the data maps `satellites`, `soyuz_rockets` and `ore_scan_colors`.
    One of each was added on a server with KubeJS.
- **Ways into orbit:** the carrier rocket takes a satellite up from the launch pad
  and drops its boosters. The Soyuz launcher is built around its core, shows a
  hologram of what is missing, and takes satellites or cargo.
  - Seen in game: building it, the countdown, the launch, a satellite in orbit,
    and a capsule that lands with its contents. A whole cargo flight has not been
    run, nor has the fire under a Soyuz been tried on a player.
  - Unlike the original, a launch also needs the oxygen that the screen asks for,
    and the launcher drops exactly the blocks it was built of.
- **Cargo landing pad:** the mining ship lands and leaves ore powders. Gerald's own
  delivery shares that code, but has not been run.
- **Radar:** shows missiles and players with speed and distance, and gives a
  redstone signal by range or by tier. The pocket detector uses the same code; it
  has not been worn in a test.
- **Large doors:** all 16 of them, from the small hatch to the transition seal of
  26 by 24 blocks, with their animations and sounds.
  - Most open by hand or for as long as they get a redstone signal. Blast doors
    change with each pulse and move together with their neighbours. Sliding blast
    doors ignore redstone. Padlocks hang on the whole door and also keep out
    redstone and detonators.
  - The keypad door takes a code of up to six digits, the other sliding blast
    door has three skins, and the vault door 32 looks (sneak and click).
  - The silo hatch opener fills a flat square of silo hatch frames with hatches
    and takes them away. Breaking a side of the frame removes the hatches. Breaking
    only a corner does not, unlike in the original; they stay until the corner is
    back or a side breaks.
  - The original recipe of the small QE containment door asks for welded lead
    plates, which do not exist. It takes cast ones here.
  - Not tried in game: the sounds, climbing in the open small hatch, the 32 looks of the
    vault door except one, and crafting in survival. Radiation goes through walls
    in this port in general, so the doors do not stop it either.
- **Gases, geysers and vents:**
  - Eight invisible gases drift through the air: three kinds of radon, carbon
    monoxide, asbestos and coal dust, flammable and explosive gas. They
    irradiate, suffocate, settle in the lungs, or burn and blow up at a torch.
    Ash glasses make them visible and the gas sensor warns of them.
  - Ores and blocks give off gas by themselves or when broken, such as uranium
    ore, coal and ancient scrap. Which block releases what is a data map
    (`hbm:outgassing`) that KubeJS can extend.
  - Vents blow chlorine, corrosive or pink clouds on a redstone signal, and the
    chlorine seal fills a closed room. Corrosive clouds leave residue on walls.
  - Water, chlorine, vapor and Nether geysers, oily coal ore and pockets of
    flammable and explosive gas generate in the world. The test made them more
    common than they are to find them; the real rarities were not checked.
  - Unlike the original, chlorine geysers appear in wet biomes, since its
    rainfall condition can never be met in this version, and Nether geysers
    throw rocks and flames, which the original had code for but never used.
  - Not tried in game: whether a gas mask protects from each gas, and the
    message for every gas on the sensor (only the radioactive one was seen).
- **Ambience radiation generator**, which makes power from the contamination of
  its chunk and uses it up. **Geothermal generators** now also run on geysers;
  how much each block gives is a data map (`hbm:geothermal_heat`).
- **Hardness and blast resistance** of about 35 ores, concretes and meteor blocks
  are back to the values of the original.
- **76 smaller blocks:**
  - Land mines (anti-personnel, anti-tank, shrapnel, nuclear) that a defuser
    takes apart, six kinds of barbed wire, and spikes.
  - Explosive, kerosene, LOX, taint and nuclear waste barrels.
  - Semtex, mining, balefire, endothermic, exothermic, EMP and levitation
    charges, and the Flame War in a Box.
  - Radiation absorbers, decontaminators and the radiation sensor.
  - Ore clusters, depth ores in the overworld and the Nether, burning coal,
    smoldering netherrack and porous stone, which all generate in the world
    (porous stone is so rare that the test did not find any).
  - Railings, red ladder, chain, chainlink fence, sand bags, asbestos and pink
    wood stairs and slabs, antenna parts, the tape recorder and the redstone lamp.
  - Not tried in game: whether ladders feel right to climb, the warning texts of
    the marked bricks, block of lithium in water, and crafting in survival.
- **Balefire explosions** dig their own crater with molten rock and green fire
  under a green mushroom cloud. Until now they were a schrabidium sphere with
  fire. Duds, warheads, the cyclotron and two meals use them as well; only the
  explosion itself was tried.
- **Ladders can be climbed.** The tag for that was missing for every ladder of the mod.
- **Watz reactor:** stacked segments, pump, pellets, casings bolted with the rivet
  gun, and the meltdown when the mud overflows. Two segments ran with
  schrabidium and plutonium pellets, lead, boron and uranium absorbers until heat and flux settled.
- **Liquids in the world:** Watz mud, toxic waste, radioactive water, schrabidic
  acid, corium and volcanic lava now hurt, irradiate and change the blocks around
  them. Until now they acted like water.
- **Teleporter and telelinker.** Without a destination it kills.
- **Power lines:** wooden poles, steel pylons, substations and the cable drum.
  They belong to the same network as cables. Power went through two pylons and
  two substations into a battery.
- **Solar tower boiler, mirrors and the adjustment tool.** 25 mirrors boiled water
  at noon. That it sets fire to creatures near an idle, hot boiler has not been
  seen.
- **Infinite fluid barrel:** gives more of whatever a tank already holds.
- **Bobmazon catalogs** with 179 offers, and the manuals. The offer of the telelinker
  machine waits for its block.

## Session update (2027-01-01)

This replaces the 2026-11-03 section, which was written without a compiler.

**Build and run status (checked by running it):**
- `./gradlew build` succeeds and produces `build/libs/hbm-1.0.0-1.21.1.jar`.
- The dedicated server starts with no HBM registry, recipe, loot table or tag
  errors, both with and without KubeJS.
- The client starts, loads a world and renders the ported blocks (checked with
  an in-game screenshot of 453 blocks).
- There are no automated tests in the repository. Checked by scripted runs on a
  live server and client: shredder, both presses, electric furnace, assembler,
  chemical plant, both centrifuges, soldering station, blast furnace, foundry,
  arc welder, anvils, heaters, steam power, generators, a generator fed by pipe and wired to a battery, template folder, the oil machines and fluid containers below, the nuclear bombs and radiation, the isotope machines, and the RBMK reactor with
  its GUIs. Armor, mobs, larger cable and pipe networks and most other GUIs have **not**
  been exercised in game.

**Coverage:** 1,983 / 2,322 legacy item declarations (85.4%) and 668 / 990
block declarations (67.5%) have a registered counterpart. **Registered does not
mean working:** many bulk-ported items are inert, and large systems (custom
missiles, satellites, many machines, worldgen structures) are still missing.

**Survival progression:** 2,121 of 2,865 mod items can now be obtained in
survival, up from 205 at the start of this session, according to a script that
follows ores, drops and recipes. It is a static check, not a playthrough. 347
items have a recipe but are still out of reach. Silicon, microchips, the gas
centrifuge and enriched uranium can now be made. What holds back most of the
rest is the missing Watz reactor: its mud is the only way to combine steel and to
the quantum circuit, which the cores of the particle accelerator, the S.A.F.E.
reactor and the dark fusion chain need. Balefire comes next.
- **Particle accelerator:** linear and circular, with plugs, coils of nine
  strengths, diodes, access blocks, the analysis chamber, menu, error messages
  and all 18 recipes of the original. In scripted runs a linear one made
  antiprotons and positrons and a ring a Higgs boson, also through a diode, and a
  diode the wrong way round and too little charge stopped the particle with the
  right message. Branches of diodes have not been tried.
- **Digamma radiation:** the particle halves the health of whoever carries it
  again and again. In a scripted run a player fell from 20 to under 2 health
  within 11 seconds. Nothing in the game protects from it yet, as the FAU and DNS
  armor are missing.
- **S.A.F.E. reactor (FWatz):** 1,330 blocks around a core that shows the lowest
  layer that is still missing. In a scripted run a tiny black hole made 3 GHE per
  tick from antimatter and antischrabidium, charged a battery at a hatch, and
  pulled at creatures once the hull was broken. Its pause for cooling down and the
  growth of the core have not been waited for.
- **The Book of Boxcars** opens its crafting grid, with the 13 recipes of the
  original. New with it are the Rod of Discord, Balefire and Steel, the Brittle
  Spade, and the unstable U-238-2 and electronium ingots, which blow up after a
  while. The book, the rod, the spade, the fire and the U-238-2 explosion were
  tried in game. The dirt that the spade digs in is creative only for now.
The first schrabidium comes from a nuclear bomb, as in the original: fallout
turns some of the uranium ore it reaches into schrabidium ore. In a scripted run
Little Boy made 40 scorched and 1 schrabidium ore out of 86 that survived it.
- **Dark fusion core:** emitter, receiver, injector, stabilizer and the core, with
  their menus, beams and glow, 4 cores, 15 catalysts, 5 lenses and the tungsten
  crate that the beam turns into a furnace. In scripted runs the core multiplied
  the beam, the receiver turned it into power, lenses wore out, the crate smelted
  and infused items, an uncooled receiver melted into lava, creatures nearby
  burned, and without a field the core broke out.
  - In survival it cannot be built yet: the emitter and the stabilizer need
    welded osmiridium plates, which depend on machines that are still missing.
  - Sounds have not been heard. The crucible sword and the "glitch", which
    the crate also handled, are not ported.
- **Artificial xen crystal and infinite water tanks:** dropped, the crystal lifts
  the ground and everyone on it 75 blocks up, seen in game. Unlike the original,
  bedrock stays, and chests keep their contents.
- **Advancements:** 25 that could not be earned work again, since their items
  exist by now, and so do radiation poisoning, death by radiation, the burst of
  a fusion reactor and the tainted creeper under a boxcar. 10 still show a
  placeholder icon, and more wait for bosses, satellites and machines. Those for
  radiation poisoning and the burst reactor have not been triggered in a test.
- **Fusion reactor:** the reactor and the plasma heater are built around their
  cores out of 372 and 135 blocks; a core shows what is still missing. In scripted
  runs the heater turned deuterium and tritium into plasma, and the reactor made
  steam from water, wore its shield and irradiated a meteorite sword.
  - With plasma inside and no power for the magnets, no shield or plasma that is
    too hot for it, it bursts back into its blocks, with an explosion, fire and
    radiation. The core now drops: left in place, it put an undamaged reactor
    back together at once.
  - It also made its byproduct: 4 charged pellets in about 3,000 ticks. The Watz
    and ICF reactors are still missing.
- **Combination oven:** chars coal, wood, glowstone and others over a heater and
  catches the fluid that comes out. It is the first source of chlorine, and with
  that of PVC, polycarbonate and the launch pad. Checked with glowstone.
- **Decorative pipes:** all 24, in all three directions.
- **Missiles:** the launch pad, the three designators and 26 standard missiles
  work, with 3D models, smoke, debris, menu and tooltips. They fly through
  unloaded chunks, can be shot down, and are fired by redstone or a detonator.
  In scripted runs missiles flew to the coordinates they were given, an
  anti-ballistic missile and a CIWS turret each shot others down, cluster and
  doomsday missiles split, and these warheads were set off: HE I, incendiary I,
  buster I, both thermal ones, tectonic, taint, black hole, schrabidium and EMP.
  - Not set off: the nuclear ones (N2, nuclear, hydrogen, micro) and the larger versions of
    the above, which share their code with others. Sounds have not been heard.
  - The launch pad has a recipe, but it needs polycarbonate or PVC, which cannot
    be made yet. The endothermic, exothermic, EMP and taint missiles have no
    recipe yet.
  - Taint and the volcano are in as well.
- **Turrets:** all 18 are in, with their 3D models in the world and in hand, the
  menu with its list of friends, chips, and the handheld controller. In scripted
  runs 16 of them turned to a target, shot and hurt it.
  - The small CIWS only shoots at missiles, and does. Turret
    "Brandon" does nothing, as in the original.
  - Not tried: multiplayer and the biometric scanner. Sounds have not been heard.
- **Grenades:** all 42 thrown grenades of the original work; before, only the
  plain one did. They bounce, roll, stick or go off on impact, and dispensers
  throw them. In a scripted run 38 of them were thrown and did what they should.
  Not thrown: Jar of Pink Cloud, IF Grenade, IF HE Grenade and IF S.-Grenade,
  which share their code with others.
  - Gas is one cloud with effects instead of hundreds of small ones, and a gas
    mask does not protect from it yet. The mystery grenade does not clean the
    ground as solinium does, and the schrabidium grenade leaves no waste earth.
- **Guns:** 74 guns and 165 kinds of ammunition shoot, reload, wear out and show
  their crosshair, ammunition counter and tooltip, with the old 3D models in
  hand, on the ground and in frames. New are the super and occult shotguns, both
  miniguns, the CZ33 Abaddon and the Overwatch pulse rifle. Ammunition pierces,
  ricochets, homes in, splits, burns, poisons, drains batteries, drops boxcars
  and sets off nuclear explosions, as its item did in the original.
  - In scripted runs eight guns were fired and reloaded, and some 20 kinds of
    ammunition were tried on a target. All 52 were looked at in first and third
    person. The rest of the guns and ammunition use the same code and the values
    of the original, but have not been fired one by one. Sounds have not been
    heard, and nobody has played with them in multiplayer.
  - The energy and special guns are in: tau cannon with its overcharge, gluon gun,
    Vortex and Brimstone shoot beams; B92 and B93 are pumped up charge by charge;
    the Cryolator freezes water, earth and wood; the dart gun tracks players; the
    two flipped guns kill their shooter. In scripted runs the beams, overcharge,
    B93 charges 1 to 3 and 5 to 9, freezing, recoil and backfiring did what they
    should. Not fired: Spark Plug, both Stingers, Euthanasia, Saturnite Rifle, the
    joke weapon, the CC plasma gun, the B93's nuclear tenth charge and the
    explosion of an overcharged tau cannon.
  - The Folly only fired a test bullet in the original. Its three shells have
    values chosen for this port, after their descriptions.
  - Black holes and vortices tear up the land. Singularities and antimatter open
    one or explode when dropped, and one cyclotron explosion in ten leaves one
    behind. A server option switches the dropped items off.
  - Missing: reload and lever animations, aiming down sights, and repair kits. Gas masks
    do not protect from gas rounds yet.
  - The Thompson was unfinished in the original, with a black texture and a cat
    for a model. It has its own model and a new texture here.
  - Ammunition of every basic calibre can be crafted in survival. It could not
    before, because the recipe converter skipped everything with a casing.
- **Isotope machines:** cyclotron, schrabidium transmutator, breeding reactor,
  spent fuel pool drum, nuclear waste storage drum, SILEX with the free electron
  laser and its crystals, and the RBMK irradiation channel (outgasser), with
  their menus, 610 recipes and 52 waste items.
  - In scripted runs every machine turned its input into the right product, the
    laser reached the SILEX, tritium came out of the irradiation channel, the
    RBMK console showed it, and breaking a machine dropped it with its contents.
    An uncooled cyclotron overheated and exploded.
  - The rare nuclear blast after a cyclotron explosion, the gas and liquid the
    storage drum gives off through pipes, and the sounds have not been seen or
    heard in game.
  - In survival all of them can be crafted; the transmutator needs schrabidium
    from ore first. The charged pellet, which the cyclotron also makes
    schrabidium from, comes from the fusion reactor.
  - Left out: the SILEX recipe for electronium and three irradiation recipes
    (lithium block, tiny gold and lead dust), whose items do not exist here.
- **Nuclear bombs:** The Gadget, Little Boy, Fat Man, Ivy Mike, Tsar Bomba,
  F.L.E.I.J.A., The Prototype, The Blue Rinse and the N² Mine, with their parts,
  menus and recipes, plus det cord and the explosive, N² and nuclear charges.
  They go off by redstone or by the three detonators (single, multi, laser).
  - In scripted runs Little Boy dug its crater at full server speed, with flash,
    shockwave, mushroom cloud, falling ash, sellafite and contaminated land. The
    Blue Rinse cleaned that land up again; F.L.E.I.J.A. and the N² charge left
    their craters. The other bombs were placed and opened but not set off.
  - All nine can be completed in survival; F.L.E.I.J.A., The Blue Rinse and The
    Prototype need schrabidium from an earlier explosion.
  - Radii, fallout and time per tick are in `hbm-bombs-server.toml`.
  - Not ported: balefire bomb, custom nuke, naval mine, multi-purpose bomb,
    mines, defuser, dead man's detonators, mining charge.
- **Radiation:** contaminated blocks irradiate their chunk, which spreads, decays,
  kills grass and harms creatures. 520 items are radioactive, hot or blinding to
  carry, with the original's values. Creepers, cows, villagers and horses mutate.
  44 new blocks in all, among them contaminated soil, sand, snow, ice, logs and
  leaves, fallout and sellafite. Not ported: toxic, explosive, cryogenic, asbestos and coal dust hazards.
- **Geiger counter** (item and block, readable by a comparator), dosimeter,
  digamma diagnostic and survey scanner. Their sounds have not been heard: the
  test machine has no audio.
- **Kits:** 14 starter and bomb kits can be opened; they did nothing before. What
  they hold are loot tables. Contents that are not ported are left out.
- Status effects have icons now.
- **Steam power:** large boiler (sits on a heater), steam turbine, industrial
  and Leviathan turbines, steam condenser and its powered version, both cooling
  towers and the 256-bucket tank. In a scripted run a heated boiler turned water
  into steam, the turbine made power from it, and the condenser turned the spent
  steam back into water. 9 boiling and 4 turbine recipes, all data. The turbines
  and the tank have no fluid identifier slots. Not ported: solar boiler.
- **Generators:** combustion, diesel, radial engine, RTG, three isotope cells and
  geothermal, plus the RTG furnace and RTG boiler. 41 fluids have a fuel grade
  and energy, as in the original, in a data map. The geothermal generator needs
  corium, volcanic lava or a geyser next to it.
  The actinium and polonium cells have recipes, but their pellets cannot be made
  in survival yet. The turbofan and the radiation generator followed later.
- **Cables and pipes** now reach out to what they are connected to, have a
  matching outline, and pipes take the color of what flowed through them last.
  They were plain cubes before. The coated and sealed cable blocks are new, which
  gives the cable switches their recipes.
- Breaking a very large machine could leave some of its blocks behind, because
  every part removed all the others again. Only the first one does so now.
- **Ore acidizer** (crystallizer): 68 recipes, among them mercury and six
  chemical dyes, from which the other ten are mixed. Like the centrifuge and shredder it also takes raw iron, gold and
  copper, since those ores no longer drop themselves. The bedrock ore chain is
  not ported.
- **Foundry:** crucible on a heat source, channels, outlets with filter and
  redstone lock, shallow and deep basins, 24 molds and scraps. 76 metals, 659
  smelting, 14 alloying and 361 casting recipes, all data. Metal is drawn while
  it flows. Raw iron, copper and gold melt as well, which the original could not
  have. Not ported: the strand caster.
- **Arc welder:** shells, pipes, welded plates, motors, missile parts. 57 recipes.
- **Anvils:** 11 kinds with 51 smithing and 149 construction recipes.
- **Heaters:** firebox, heating oven, electric, fluid burner, heat exchanger and
  radioisotope heater.
- **Oil and refining:** oil derrick, pumpjack, refinery (5 recipes), fraction
  tower with its separator (15), catalytic cracking tower (11), flare stack,
  boiler and electric boiler (9).
  - Machines have no fluid identifier slot. They follow the fluid pumped into
    them; the identifier item is not ported.
  - Oil deposits now generate as ore in stone and deepslate. In a test world,
    400 chunks held about 16 deposits. Before, the feature was there but placed
    no oil ore. Existing chunks do not change.
  - Oil sand generates in deserts, and oil spots now kill the plants on them.
    Dead plants drop when cut with shears (they dropped nothing in the original,
    which made their acidizer recipe useless in survival).
  - **Late oil machines:** fracking tower, vacuum refinery (2 recipes), catalytic
    reformer (8), hydrotreater (6), coker (28), liquefactor (25), solidifier (42)
    and industrial mixer (35). In a scripted run each one made its product. The
    fracking tower also pumps bedrock oil, which never runs out.
  - The mixer has no identifier slot; the player clicks or scrolls through its
    recipes instead. Its UU-matter mode is not ported.
  - The vacuum refinery needs a bismoid chip and the reformer and hydrotreater
    need a catalytic converter. Neither can be made in survival yet.
  - The three cokes exist now, with their smelting, pressing and torch recipes.
  - Machine sounds are untested, as is connecting fluid ducts to most of these machines.
- **Fluid containers:** canisters, gas tanks, cells, universal and lead fluid
  tanks and portable barrels hold any fluid they are allowed to, and machines
  fill and drain them, as they do all HBM buckets. Not ported: the explosion of
  dropped antimatter cells, the infinite barrel, and the liquid oxygen, pink and
  red barrels.
- **Chemical plant:** 4x4x3 multiblock with two input and two output tanks,
  templates, upgrades, container slots, chest input and output, and products
  pumped into neighbouring pipes and tanks. 66 recipes.
- **Centrifuge** (64 recipes) and **gas centrifuge** (11, including the ones
  that need the enriching upgrade).
- **Soldering station:** makes the circuits and machine upgrades. 27 recipes.
- **Shredder:** had 120 recipes; it now has 588. The original derives most of
  them from the ore dictionary (ore to 2 dust, ingot to dust and so on), and
  those had never been ported. Not included: heavy components and two drill
  bits, whose output in the original does not fit in an item slot.
- **Assembler:** 4x4x2 multiblock with power and item ports, templates, speed
  and power upgrades, chest input and output, and the animated model. 226
  recipes. Machine sounds have not been heard: the test machine has no audio.
- **Blast furnace** with its chimney extension (three times the speed) and 20
  alloy recipes. Fuels are a data map, `hbm:blast_furnace_fuels`.
- **Template folder**, and stamps that now decide what a press makes.
- **Recipes:** about 1,900 crafting and 151 smelting recipes were converted
  from the 1.12 code. About 1,000 recipes of all kinds were skipped, nearly all because an ingredient
  or result is not ported.
- **Ores:** uranium, thorium, rare earth, lignite, asbestos, coltan, malachite,
  five Nether ores and the End's tikite never generated. They now do, checked
  by counting blocks in new chunks. Depths are scaled to the 1.21 world height.
  Existing chunks do not change.
- **Drops:** 34 blocks dropped nothing when mined. They now drop themselves.
- 72 cast plates, shells, pipes, bolts, wires and similar parts, plus steel
  beams, scaffolds and grates.

**No stand-in recipes are left.** The ones of earlier builds (assembler recipes
for cast and welded parts, hand-crafted concrete, and so on) are gone now that
the machines they replaced are ported.

**RBMK reactor (ported and run):** the placeholder is gone. Columns are four
blocks tall and carry flux, heat, lids, control rods, steam channels, all 32
fuels with xenon and depletion, pellet recycling, the console with AZ-5, and
meltdown with corium and cooling debris. On a test server a core without
cooling heated up and melted down, and inserting the rods shut flux down.
- Not ported: automatic control rods, ReaSim channels, fluid heater,
  cooler, storage, crane, steam inlet/outlet.
- Columns, boilers, the console and uranium fuel can be built in survival.
  Control rods cannot yet.
- Simplified: debris flies as items rather than as its own entity, and leaking
  radiation hits nearby entities directly instead of contaminating chunks.
- Block ids are the legacy ones again (`rbmk_rod`, `rbmk_control`); the ids of
  earlier builds are aliased. Settings are in `hbm-rbmk-server.toml`.

**Textures:** all mod textures were restyled. The ores, plain metal blocks and
about 370 ingots, powders, nuggets, billets, plates and crystals were redrawn;
the rest keep their shapes with new shading and colour. Ores are now a mineral
layer over the real base block, so they follow resource packs.

**Bugs found by running the mod, now fixed:**
- HBM's fluid buckets were invisible in the inventory and in hand, and no
  machine or tank could empty or fill them.
- Surface oil spots were placed outside the area a chunk may change, which
  logged errors and lost blocks.
- All 94 advancements were in the 1.12 format: none was visible, and the 66
  with item criteria were granted (with XP) for picking up anything. 33 of them
  needed items that were not ported; 8 of those are still hidden.
- All 21 non-English translations were double-encoded and showed as garbage.
- Dedicated servers crashed at startup: packet classes loaded client-only code.
- Nearly all hand-migrated blocks (430) had no model, and no HBM texture
  outside `textures/block` and `textures/item` was loaded: blockstates used
  1.12 model paths and there was no block atlas definition.
- Item tags were in `tags/items` (1.21 reads `tags/item`), so every HBM item
  tag was empty, including `#hbm:press_stamps`.
- No custom sound worked: one uppercase path invalidated all of `sounds.json`.
  All 260 events are now lowercase and registered in `HbmSoundEvents`. Only
  the syringes play one so far.
- 183 blocks required a tool but no tool could harvest them. Harvest tags now
  follow the legacy harvest levels.
- Tools and swords had no attack damage or speed. Items with explicit legacy
  values use them; other melee weapons use 3 + tier bonus.
- `block_zirconium` and the six barrels had no item, which also broke their
  recipes and creative tabs. 186 other block items were in no creative tab.
- Barrels were invisible; glass, ladders and steel walls rendered opaque.
- An empty fluid barrel disconnected every player near it: its sync packet could
  not encode an empty tank.
- The barrel and battery screens never knew which block they belonged to, so
  their gauges stayed empty and the barrel's mode button did nothing. Barrels
  also looked empty after rejoining until their contents changed.
- Charge above 32,767 was cut off on its way to the screen (battery, electric
  press, electric furnace).

**Added:** 7 tools (chainsaw and the "miner" tools), 20 falling blocks, 10
bottled drinks (need a bottle opener, return cap and bottle), 2 syringes, and
facing for 11 decoration blocks.

**Known gaps:**
- Ability effects on tools and swords (vein mining, on-hit effects) are missing.
- Placeholder looks: satellites, `boxcar` and
  `boat` need their 3D models. Three turret and mob ammunition items have no
  model.
- Not registered: `chocolate_milk`, 7 special `ItemSyringe` items, 7
  long-capacity batteries, `BlockDepthOre`, pipes, doors.

Corrections to the 2026-11-03 section: the inert RTG/catalyst/FWatz/bedrock-ore
batch was 48 items, not 38; the 34-block batch was 11 `DecoBlock` and 7
`BlockDepth`, not the reverse. The `MobEffects` names it worried about are valid.

The sections below predate this update. Where they disagree, this one is right.

## Session update (2026-09-25)

This environment's network policy denies every modding maven host tested
(`maven.neoforged.net`, `maven.latvian.dev`, etc - see `curl -sS
http://127.0.0.1:43167/__agentproxy/status` for the live list of recent
denials), so **nothing in this repository has been compiled or run in this
session** - the "Build Status: SUCCESSFUL" claim below is from an earlier
session and unverified here. To unblock: broaden this environment's network
access or add those hosts to its allowlist (environment settings -> Edit ->
Network access).

**That claim turned out to be false, or at least stale.** Without a compiler,
this session fell back to manual static auditing (grepping for dangling
references, comparing every block's `newBlockEntity`/`getTicker` pair, etc)
and found the mod's main entry point (`HbmNuclearTech.java`, the `@Mod`
class NeoForge loads) referenced two classes that don't exist anywhere in
the codebase (`com.hbm.attachment.HbmAttachments`,
`com.hbm.config.RadiationConfig`) - a straightforward compile error that
would have blocked the whole mod, contradicting the "0 compilation errors"
claim in `RBMK_PORT_COMPLETE.md`. Both are fixed now (see commit
`c4d1d0c5`). The RBMK reactor - the mod's signature feature, previously
documented as fully ported - also had two separate bugs that would have
made it silently non-functional even if the build had somehow succeeded:
every RBMK block entity constructor passed `null` as its own
`BlockEntityType` (commit `6702ad2b`), and every RBMK block's `getTicker()`
compared against `null` instead of its real registered type, which means
`createTickerHelper` could never return a ticker - the reactor simulation
(`serverTick`) would never have run at all (commit `f6dafc2a`). A
project-wide scan of every `com.hbm.*` import and fully-qualified reference
against the actual file tree, plus a scan for duplicate registry names both
within and across every `Hbm*Registry`/`Hbm*Types` file, turned up nothing
else of the same severity. This doesn't prove the project compiles now -
only a real `javac`/Gradle run can - but it means the specific, identifiable
reasons it definitely wouldn't have are fixed.

**Bigger find, same audit:** 622 of the ~989 hand-migrated blockstate JSON
files under `assets/hbm/blockstates/` used `"normal"` as their sole variant
key - the pre-1.13 ("flattening") format. Since 1.13 a property-less block
state resolves to the empty-string key `""` (confirmed against this repo's
own datagen output as ground truth: generated blockstates all use `{"":
{...}}`). A blockstate with no `""` entry has no model for its only
possible state, so every one of those 622 blocks - spanning both
already-registered blocks and ones nobody's ported to Java yet - would have
rendered as the missing/checkerboard placeholder in a real client no matter
how correct the Java side was. Fixed by renaming the key in every file
whose `variants` map was exactly `{"normal": {...}}` (commit `52f90af8`).
45 more files mix `"normal"` with real property keys (`meta=N` from the old
metadata-block era, `tooled=true/false`, a legacy `"inventory"` variant) and
need individual attention rather than a mechanical rename - not yet done.
Two RBMK blocks (`rbmk_fuel_rod`, `rbmk_control_rod`) had no blockstate/model
files at all despite being registered blocks; added those too (commit
`7a270dc8`).

Work done this session (see git log on `claude/brave-carson-unvk0j`):
- Bulk-registered 290 previously-missing simple items (the `ItemBase`/
  `ItemCustomLore` legacy classes - flavor items with no unique behavior),
  bringing that specific category to 100% coverage. New `WEAPON`/`NUKE`
  dynamic creative-tab item lists added to support it.
- Converted the shredder and press machines from hardcoded Java recipe maps
  to proper data-driven `Recipe`/`RecipeSerializer`/`RecipeType`
  implementations (`hbm:shredding`, `hbm:pressing`), preserving all 132
  existing recipes as JSON under `data/hbm/recipe/`.
- Scaffolded native KubeJS support: a `compileOnly` Gradle dependency, a
  ServiceLoader-wired plugin entry point, and an optional mods.toml
  dependency. See `migration/1.21.1/KUBEJS_INTEGRATION.md` for exactly
  what's verified vs. still a documented TODO (recipe schema registration
  for the two custom recipe types above).
- A registry-level audit (comparing every `new <ItemClass>("id", ...)` in
  the legacy `ModItems.java`/`ModBlocks.java` against what's registered in
  `HbmItems`/`HbmBlocks`) found 1,093 items and 726 blocks missing at the
  start of this session. Follow-up bulk-registration passes (same treatment:
  existing block/item resources carried over, behavior tied to a not-yet-built
  system - radiation, fuel/energy mechanics - intentionally dropped and
  noted) cleared: 41 `BlockHazard` blocks, 3 `BlockRadResistant` blocks, 7
  `BlockRotatablePillar` blocks, 44 `ItemLemon` food items, and 10
  `ItemFoodBase` food items. **Current gap: 1,039 items / 675 blocks
  missing.** What's left is concentrated in systems that don't exist in the
  port yet at all: ammo/guns (136+46+32), missiles (62+26), grenades (41),
  armor sets (40), tools/weapons needing a custom `Tier` implementation
  (swords/hoes/shields), ore blocks needing loot tables *and* worldgen
  wiring, and multiblock structures (doors, centrifuge-style machines,
  pipes) - none of which are safe to bulk-register as inert placeholders the
  way the flavor/storage items and blocks above were. That's the honest
  shape of what's left; the original percentage estimates below likely
  undercount it in the opposite direction depending on which snapshot they're
  from.
- Two more passes went past pure registry backfill: the `iv_empty`/
  `iv_blood`/`iv_xp_empty`/`iv_xp` item chain was ported with its actual
  gameplay behavior intact (damage/heal/xp bank-and-withdraw, mirroring the
  existing radaway pattern), not just registered as inert. 13 more
  `ItemBattery` items were added, limited to the ones whose legacy capacity
  fits in a 32-bit int - NeoForge's `IEnergyStorage` and this port's
  `BatteryItem` are both int-backed, so the 7 that don't (up to ~9.2*10^16)
  are left for whenever an item-held long-capacity battery gets built.
- Further passes registered 136 ammo items, 33 grenades, 46 guns, 26
  standard missiles, 22 starter kits, and 8 multitool items - all as
  existing-but-inert placeholders (weapon/reload/throw behavior lives in
  systems this port doesn't have yet), plus a new `MISSILE` dynamic
  creative-tab list. `ItemMissile` proper (62 items) was deliberately
  skipped: 57 of them have no item texture because they were originally
  rendered as 3D OBJ models (473 `.obj` files are still present under
  `assets/hbm/models/`), and this port has no OBJ rendering pipeline wired
  up, so registering them now would just show the broken-texture
  placeholder.
- Added `HbmToolTiers.java` - a real `Tier` implementation for the 13
  legacy `EnumHelper.addToolMaterial(...)` definitions HBM's swords/hoes
  need - and ported all 16 `ModSword`/`ModHoe` items with working
  durability/mining speed/attack damage/enchantment value. This is the
  first tool-tier work in the port and, unlike everything else in this
  list, has no existing pattern in the codebase to mirror; the
  `SwordItem`/`HoeItem` constructor shape and `Tier` interface are from
  general API knowledge, not verified here. Opens the door to the same
  treatment for `ArmorFSB` (40 items, needs an `ArmorMaterial` per set)
  and `ItemSwordMeteorite` (14 items, needs the extra `ItemSwordAbility`
  layer) as follow-up work.
- **End-of-session tally: 1,464/2,199 items ported (~66.6%) by this
  specific legacy-class audit, 675 blocks still missing** (block work
  this session focused on fixing the 622-file blockstate bug and a handful
  of registration batches, not closing the remaining block gap). The
  remaining item gap is now concentrated in armor materials, jetpacks,
  satellites, and OBJ-rendered parts; the remaining block gap in ore
  worldgen, multiblock doors, pipes, and the old-style reactor.

> **Everything from here on is the first assessment. It is out of date and only kept
> as a list of what the original mod contains.**

## Current Status: Infrastructure Complete, Content Port ~10%

**Date**: April 12, 2026  
**Build Status**: ✅ SUCCESSFUL (as of that session - unverified since, see above)  
**Ported Content**: ~10-15% of total mod content  
**Remaining Content**: ~85-90%

---

## What IS Complete ✅

### Build & Infrastructure (100%)
- ✅ NeoGradle 7.1.21 build system
- ✅ NeoForge 1.21.1-21.1.222 target
- ✅ Java 21 toolchain
- ✅ Resource pipeline (JSON models, blockstates, recipes)
- ✅ Mod metadata (`neoforge.mods.toml`)

### Core Systems (100%)
- ✅ Registry framework (blocks, items, entities, block entities, menus)
- ✅ Network payload system
- ✅ Energy capability system (Forge Energy)
- ✅ Fluid capability system
- ✅ Entity attachment system
- ✅ Configuration system
- ✅ Tag system

### Partially Ported Content
- ✅ **100+ blocks** (out of 988 total = ~10%)
- ✅ **200+ items** (out of 2,263 total = ~9%)
- ✅ **15+ entities** (out of 167 total = ~9%)
- ✅ **20+ block entities** (out of 257 total = ~8%)
- ✅ **Basic machines**: Press, Electric Press, Shredder, Electric Furnace
- ✅ **Storage containers**: Iron/Steel/Desh Crates, Safe
- ✅ **Energy infrastructure**: Transformer Chargers, Energy Cables
- ✅ **Fluid storage**: Fluid Barrels (6 variants)
- ✅ **Armor system**: Modular armor, gas masks (partial)
- ✅ **Some consumables**: RadAway, Rad-X, pills

---

## What is NOT Ported ❌ (~85-90% of mod)

### 🔴 CRITICAL SYSTEMS (Core Gameplay)

#### 1. RBMK Reactor Multiblock System (core ported, see the session update)
**Legacy Files**: 120+ files in `tileentity/machine/rbmk/`, `blocks/machine/rbmk/`

**Missing Components**:
- **Blocks** (15+ types):
  - `RBMKBase` - Base class for all RBMK components
  - `RBMKBlank` - Blank fuel channel
  - `RBMKControl` / `RBMKControlAuto` - Control rod assemblies
  - `RBMKRod` - Fuel rod assemblies (multiple fuel types)
  - `RBMKReflector` - Neutron reflectors
  - `RBMKModerator` - Graphite moderators
  - `RBMKAbsorber` - Neutron absorbers
  - `RBMKBoiler` - Heat exchange boilers
  - `RBMKOutgasser` - Xenon outgassing system
  - `RBMKHeater` - Fuel rod heaters
  - `RBMKCooler` - Cooling systems
  - `RBMKStorage` - Control rod storage
  - `RBMKConsole` - Reactor control console
  - `RBMKInlet` / `RBMKOutlet` - Fluid input/output
  - `RBMKCraneConsole` - Fuel crane control

- **Tile Entities** (15+ types):
  - Complex neutron flux simulation
  - Heat transfer physics
  - Fuel depletion tracking
  - Xenon poisoning
  - Control rod positioning
  - Reactor stability calculations
  - Meltdown mechanics

- **Systems**:
  - Neutron flux propagation algorithm
  - Heat distribution network
  - Steam generation
  - Reactor physics simulation
  - Console UI with graphs and diagnostics
  - Fuel crane multiblock
  - Automatic control systems

**Complexity**: **EXTREME** - This is the single most complex system in the mod

**Estimated Effort**: 200-300 hours of development

---

#### 2. Other Multiblock Machines (0% ported)

**Chemical Plant**:
- Multi-block structure for chemical processing
- 20+ recipe types
- Fluid input/output
- Complex GUI with multiple tabs
- Estimated: 40-60 hours

**Blast Furnace**:
- Multi-block smelting
- Temperature mechanics
- Fuel system
- Estimated: 30-40 hours

**Centrifuge Array**:
- Isotope separation
- Multi-fluid output
- Energy intensive
- Estimated: 30-40 hours

**Heat Exchanger**:
- Thermodynamic simulation
- Fluid-to-fluid heat transfer
- Efficiency calculations
- Estimated: 20-30 hours

**Fluid Solidifier**:
- Fluid-to-block conversion
- Shape/mold system
- Cooling mechanics
- Estimated: 20-30 hours

---

#### 3. Radiation System (0% ported)

**Legacy Files**: 50+ files in `hazard/`, `potion/`, `physics/`

**Missing**:
- Radiation source tracking
- Contamination system
- Rad exposure effects
- Decontamination mechanics
- Shielding calculations
- Geiger counter functionality
- Dosimeter system
- Radiation-resistant armor
- Hot cell mechanics

**Complexity**: **HIGH**

**Estimated Effort**: 60-80 hours

---

#### 4. Power Generation (0% ported)

**Missing Systems**:
- **Steam Turbines**: Multi-block power generation
- **Generators**: Coal, gas, nuclear generators
- **Power Cables**: High-voltage power distribution (different from energy cables)
- **Transformers**: Voltage conversion
- **Power Storage**: Large-scale battery banks
- **Grid Management**: Power balancing

**Complexity**: **HIGH**

**Estimated Effort**: 80-100 hours

---

#### 5. Fluid Processing Network (0% ported)

**Missing**:
- **Pumps**: Fluid extraction from world
- **Pipe Networks**: Fluid distribution (separate from barrels)
- **Fluid Transformers**: Fluid conversion machines
- **Fluid Heaters**: Electric fluid heating
- **Fluid Mixers**: Fluid combination system
- **Fluid Tanks**: Large-scale fluid storage
- **Fluid Voids**: Fluid disposal

**Complexity**: **HIGH**

**Estimated Effort**: 60-80 hours

---

### 🟠 HIGH PRIORITY

#### 6. Weapon Systems (0% ported)

**Missiles** (50+ types):
- Nuclear warheads (various yields)
- Conventional explosives
- Chemical weapons
- Thermobaric weapons
- EMP weapons
- Antimatter weapons
- Guidance systems
- Launch infrastructure

**Guns** (20+ types):
- Pistols, rifles, SMGs
- Shotguns, sniper rifles
- Energy weapons
- Ammunition types

**Explosives**:
- TNT variants
- C4, Semtex
- Detonation cord
- Landmines
- Grenades (partially ported)

**Complexity**: **HIGH**

**Estimated Effort**: 100-150 hours

---

#### 7. World Generation (0% ported)

**Missing**:
- **Ore Generation**: All HBM ores (20+ types)
- **Depth Deposits**: Deep ore veins
- **Structures**: Bunkers, labs, facilities
- **Dimensions**: Custom dimensions (if any)
- **Biomes**: Custom biomes
- **Trees/Plants**: Custom flora

**Complexity**: **MEDIUM-HIGH**

**Estimated Effort**: 40-60 hours

---

#### 8. Remaining Blocks (~888 blocks, 0% ported)

**Categories**:
- Construction blocks (decorative, functional)
- Machine blocks (all machines listed above)
- RBMK components (15+ types)
- Fluid blocks (20+ fluids)
- Ore blocks (20+ ores + variants)
- Storage blocks (all ingot/block types)
- Hazard blocks (radiation, heat, chemical)
- Technical blocks (conduits, cables, pipes)
- Bomb/weapon blocks (missile parts, launch pads)

**Estimated Effort**: 150-200 hours

---

#### 9. Remaining Items (~2,063 items, 0% ported)

**Categories**:
- **Materials**: Ingots, plates, coils, circuits (100+ types)
- **Tools**: Wrenches, miners, scanners (30+ types)
- **Weapons**: Guns, ammo, missile parts (200+ types)
- **Armor**: Full armor sets, upgrades (100+ types)
- **Consumables**: Food, medicine, drugs (50+ types)
- **Components**: Machine parts, electronics (300+ types)
- **Fuel**: Nuclear fuel, chemical fuel (50+ types)
- **RBMK Parts**: Fuel rods, control rods, moderators (50+ types)
- **Missile Parts**: Warheads, guidance, casing (100+ types)

**Estimated Effort**: 200-300 hours

---

#### 10. Remaining Entities (~152 entities, 0% ported)

**Categories**:
- **Mobs**: Mutants, robots, animals (50+ types)
- **Projectiles**: Bullets, missiles, grenades (50+ types)
- **Vehicles**: Cars, helicopters, mechs (20+ types)
- **Effects**: Explosions, clouds, particles (30+ types)

**Estimated Effort**: 80-120 hours

---

### 🟡 MEDIUM PRIORITY

#### 11. Crafting Systems (0% ported)

**Missing**:
- Custom recipe serializers
- Machine recipe registries
- Crafting table recipes
- Smelting recipes
- Press recipes (partially done)
- Shredder recipes (partially done)
- Chemical plant recipes
- Centrifuge recipes
- RBMK fuel crafting
- Missile assembly

**Estimated Effort**: 40-60 hours

---

#### 12. GUI/Screens (10% ported)

**Ported**: 5-10 machine screens  
**Missing**: 50+ screens

**Missing**:
- RBMK console
- Chemical plant GUI
- All multiblock GUIs
- Weapon customization
- Missile programming
- Radiation monitors

**Estimated Effort**: 60-80 hours

---

#### 13. Particles & Effects (0% ported)

**Missing**:
- Radiation particles
- Explosion effects
- Steam/smoke
- Electrical arcs
- Heat shimmer
- Custom projectiles
- Mushroom clouds

**Estimated Effort**: 30-40 hours

---

### 🟢 LOW PRIORITY

#### 14. Decorative Blocks (0% ported)
- Aesthetic variants
- Lighting blocks
- Signage
- Furniture

**Estimated Effort**: 20-30 hours

---

#### 15. QoL Features (0% ported)
- JEI integration
- WAILA support
- Minimap compatibility
- Performance optimizations

**Estimated Effort**: 20-30 hours

---

## Total Estimated Effort

| Category | Hours | Priority |
|----------|-------|----------|
| RBMK Reactor | 200-300 | 🔴 CRITICAL |
| Other Multiblocks | 140-200 | 🔴 CRITICAL |
| Radiation System | 60-80 | 🔴 CRITICAL |
| Power Generation | 80-100 | 🔴 CRITICAL |
| Fluid Processing | 60-80 | 🔴 CRITICAL |
| Weapons | 100-150 | 🟠 HIGH |
| World Gen | 40-60 | 🟠 HIGH |
| Remaining Blocks | 150-200 | 🟠 HIGH |
| Remaining Items | 200-300 | 🟠 HIGH |
| Remaining Entities | 80-120 | 🟠 HIGH |
| Crafting | 40-60 | 🟡 MEDIUM |
| GUIs | 60-80 | 🟡 MEDIUM |
| Particles | 30-40 | 🟡 MEDIUM |
| Decorative | 20-30 | 🟢 LOW |
| QoL | 20-30 | 🟢 LOW |
| **TOTAL** | **1,280-1,830 hours** | |

---

## Realistic Timeline

### Single Developer (Full-Time, 40 hrs/week)
- **32-46 weeks** (8-11 months) of continuous work

### Single Developer (Part-Time, 20 hrs/week)
- **64-92 weeks** (16-23 months)

### Small Team (3 Developers, Full-Time)
- **11-15 weeks** (3-4 months)

### Small Team (3 Developers, Part-Time)
- **21-31 weeks** (5-8 months)

---

## Recommended Approach

### Phase 1: Core Systems (Months 1-2)
1. Radiation system
2. Basic power generation
3. Basic fluid processing
4. Crafting framework

### Phase 2: Machines (Months 3-4)
1. Chemical plant
2. Centrifuge
3. Blast furnace
4. Other single-block machines

### Phase 3: RBMK Reactor (Months 5-7)
1. Basic RBMK blocks
2. Tile entity framework
3. Neutron flux simulation
4. Heat transfer
5. Console UI
6. Testing & balancing

### Phase 4: Content (Months 8-10)
1. Remaining blocks
2. Remaining items
3. Remaining entities
4. World generation

### Phase 5: Weapons & Polish (Months 11-12)
1. Weapon systems
2. Missiles
3. Particles & effects
4. GUIs
5. Testing & bug fixes

---

## Conclusion

**The port INFRASTRUCTURE is 100% complete**, but the **CONTENT port is only ~10-15% done**.

This is a **MASSIVE** mod with thousands of items, hundreds of blocks, and extremely complex multiblock systems. The RBMK reactor alone is a multi-month project.

### Options:

1. **Complete Full Port** (12+ months for solo dev)
   - Port everything systematically
   - Requires massive time investment
   - Result: Full 1.21.1 HBM experience

2. **Prioritize Core Features** (3-4 months)
   - Port radiation, basic power, basic fluids
   - Port most-used machines
   - Skip weapons, decorative content
   - Result: Functional but incomplete experience

3. **Community Effort** (3-6 months with team)
   - Recruit 3-5 developers
   - Divide systems among team
   - Result: Full port in reasonable timeframe

4. **Release As-Is** (0 months)
   - Current state: 10-15% content
   - Document what's missing
   - Let community finish
   - Result: Foundation for others to build on

---

## Next Steps

If you want me to proceed with completing the port, I need to know:

1. **Scope**: Do you want EVERYTHING ported, or should I prioritize?
2. **Timeline**: What's your expected timeline?
3. **Resources**: Are there other developers who can help?
4. **Priority**: Which systems are most important to have first?

**My recommendation**: Start with Phase 1 (core systems) and evaluate progress before committing to the full port.
