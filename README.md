# GTNH Additional Crafts

An addon mod for **GregTech: New Horizons (GTNH 2.9+ / Minecraft 1.7.10)** that expands progression and gameplay variety with new steam-age liquid boilers, an IV-tier sodium battery, custom fluids, enhanced multiblock/generator mechanics, quality-of-life Thaumcraft integrations, and alternative chemistry, nuclear, and PCB processing lines.

---

## Table of Contents

- [New Machines](#new-machines)
- [New Items & Fluids](#new-items--fluids)
- [Machine & Generator Patches](#machine--generator-patches)
- [Quality-of-Life Integrations](#quality-of-life-integrations)
- [Additional Recipes](#additional-recipes)
- [Configuration](#configuration)
- [Installation & Building](#installation--building)
- [License](#license)

---

## New Machines

### Liquid Boilers (Bronze & Steel)

Two single-block liquid-fueled steam boilers with custom ModularUI2 GUIs (water/fuel container slots, fluid/steam/heat gauges, muffler button), WAILA fuel readouts, pipe automation, and full **NEI integration** (`Liquid Boiler Fuels` tab).

| Machine | Tier | Default MTE ID | Steam Output | Max Temp | Water / Fuel Tanks | Pollution |
| --- | --- | --- | --- | --- | --- | --- |
| **Small Liquid Boiler** | Bronze | `31810` | `160 L/s` | `500 °C` | `16,000 L` / `16,000 L` | `20 /s` |
| **High Pressure Liquid Boiler** | Steel | `31811` | `320 L/s` | `1,000 °C` | `32,000 L` / `32,000 L` | `30 /s` |

- **Crafting**: Upgraded in a crafting table from the Small Coal Boiler (Bronze) and from either the Small Liquid Boiler or High Pressure Coal Boiler (Steel).
- **Supported Liquid Fuels** *(consumed in 100 L increments)*:
  - **Creosote** (highest energy density)
  - **Biomass**
  - **Oil / Crude Oil / Light Oil**
  - **Fish Oil**
  - **Seed Oil / Hemp Oil / Linseed Oil**

---

## New Items & Fluids

### Items

- **16x Quad Cell Sodium Battery** (`gtnh_additional_crafts:sodium_battery_x16_iv`)
  - **Tier**: IV (`8,192 EU/t` transfer limit)
  - **Capacity**: `12,800,000 EU` (reusable)
  - **Recipe**: `4x Quad Cell Sodium Battery (EV)` + `2x 4x Aluminium Cable` + `2x Data Circuit` + `1x EV→HV Transformer`

### Fluids

| Fluid | ID | State | Primary Use |
| --- | --- | --- | --- |
| **Crude Bio-tar** | `bio_tar` | Liquid | Produced from Biomass + Nitrogen in the Industrial Coke Oven; distilled into 3 fraction cuts in a Distillation Tower. |
| **Cryonitrox Oxidizer** | `cryonitrox_oxidizer` | Liquid (`85 K`) | Mixed from Liquid Oxygen + Liquid Nitrogen; top-tier `600%` oxidizer for patched LCE & ECE. |
| **Carbonyl Sulfide** | `carbonyl_sulfide` | Gas | Intermediate for alternative Carbon Disulfide (`CS2`) synthesis. |
| **Calcium Cyanamide** | `calcium_cyanamide` | Liquid | Frank-Caro EBF intermediate hydrolyzed into Ammonia + Calcite. |
| **Calcium Hypochlorite** | `calcium_hypochlorite` | Liquid | Bleaching powder product from Hydrated Lime + Chlorine; breaks down in LCR into Chlorine, Oxygen/Water, and Quicklime. |

---

## Machine & Generator Patches

### Large Combustion Engine (LCE)
- **Additional Oxidizers** *(priority: Cryonitrox → Oxygen → Dinitrogen Tetroxide)*:
  - **Cryonitrox Oxidizer**: `40 L/s` (`2 mB/t`) → up to **`600%`** max efficiency.
  - **Dinitrogen Tetroxide (`N2O4`)**: `20 L/s` (`1 mB/t`) → up to **`400%`** max efficiency.
  - **Oxygen**: `40 L/s` → up to **`300%`** max efficiency.
- **Screwdriver Overclock Mode**: Right-click controller with a screwdriver to toggle overclock mode (default `5,120 EU/t` nominal output with a `4/5` = `80%` efficiency penalty, all configurable).
- **Multi-Amp Dynamo & Expanded Structure**: Supports standard and exotic/multi-amp dynamos (e.g., `16A`), using an expanded `8×3×4` multiblock structure with Titanium Gearboxes, Engine Intakes, Chemically Inert Casings, and PTFE Frames.

### Extreme Combustion Engine (ECE)
- Supports **Cryonitrox Oxidizer** (`40 L/s`) for up to **`600%`** max efficiency alongside standard Liquid Oxygen (`300%`).

### Large Semifluid Burner (LSB)
- **Titanium Gearbox Upgrade**: Replace the 2 Steel Gearboxes with 2 Titanium Gearboxes (no mixing) for a **`1.5x`** nominal output multiplier (`3/2`, configurable).
- **Screwdriver Performance Mode**: Right-click with a screwdriver to toggle Performance Mode (`2x` nominal output, `4/5` = `80%` efficiency, `2x` Lubricant & Oxygen usage).
- **Multi-Amp Dynamo Support**: Back center hatch accepts standard, TecTech multi-amp (`16A`), and GT++ TT dynamos.

| Configuration (Default Config) | Nominal EU/t | Max Efficiency | Peak Output |
| --- | --- | --- | --- |
| Steel Gearboxes (Base) | `2,048` | `100%` | `2,048 EU/t` |
| Steel + Oxygen (`80 L/s`) | `4,096` | `150%` | `6,144 EU/t` |
| Steel + Performance + Oxygen (`160 L/s`) | `8,192` | `120%` | `9,830 EU/t` |
| Titanium Gearboxes (Base) | `3,072` | `100%` | `3,072 EU/t` |
| Titanium + Oxygen (`80 L/s`) | `6,144` | `150%` | `9,216 EU/t` |
| Titanium + Performance + Oxygen (`160 L/s`) | `12,288` | `120%` | `14,745 EU/t` |

### GT++ Rocket Fuel Generators
- **Screwdriver Overclock Mode**: Right-click any single-block GT++ Rocket Fuel Generator with a screwdriver to toggle **`2A` output at tier voltage** (e.g., `2A EV`, `2A IV`, `2A LuV`) at **`80%` fuel efficiency**.
- **Jet Fuel A Support**: Registers `Jet Fuel A` as a valid rocket generator fuel (`512` fuel value).

### Vacuum Freezer
- **Optional Nitrogen Speed Boost**: If Nitrogen (gas or liquid) is supplied in an input hatch, the Vacuum Freezer consumes **`250 L/s`** to run **`8%` faster** (without interfering with non-nitrogen recipes; automatically reverts remaining time if Nitrogen runs out mid-recipe).

### KekzTech SOFC MK1
- **Optional Helium Boost**: Supplying **`20 L/s` Helium** alongside Oxygen reduces Oxygen consumption by **`30%`** (`100 L/s → 70 L/s`) and Gas Turbine fuel consumption by **`5%`**.

### Industrial Molecular Transformer
- GTNH 2.9+ natively supports multiple energy hatches on the Industrial Molecular Transformer; the legacy config flag is retained for compatibility.

---

## Quality-of-Life Integrations

### Thaumic Boots & Voidwalker Sash Controls
Integrates with the GTNH **Thaumic Boots** fork and **Tainted Magic** to provide a live, server-synchronized in-game movement control panel.

- **Open Controls**: Press **`B`** (rebindable under *Controls → GTNH Additional Crafts*) or run `/tbui` (aliases: `/tbconfig`, `/bootsconfig`, `/thaumicbootsconfig`).
- **Live Controls**:
  - **Speed Boost** (`0–100%`) & **Jump Boost** (`0–100%`)
  - **Forward Axis** & **Strafe Axis** velocity multipliers (`0–100%`)
  - **Omni Move**, **Step Assist**, and **Inertia Cancel** toggles
  - **Voidwalker Sash Speed Boost** toggle (updates equipped Baubles sash live)
  - **EMT Traveler Movement** toggle (for *Quantum Boots of the Voidwalker* — applies water/sneak dampening and removes vertical omni impulse)
  - **Defaults** reset button

### Thaumic Tinkerer Bottomless Pouch Hotkey
- Press **`P`** (rebindable under *Controls → GTNH Additional Crafts*) to open a **Bottomless Pouch** directly from your **inventory or Baubles slot** without moving it to your hotbar.

---

## Additional Recipes

<details>
<summary><strong>Bio-tar, Biomass &amp; Algae Processing</strong></summary>

- **Industrial Coke Oven**:
  - `IC-4` + `1000L Biomass` + `250L Nitrogen` → `500L Crude Bio-tar` + `2x Carbon Dust` (`120 EU/t`, `12.5s`)
  - `16x Log` + `1000L Nitrogen` → `20x Charcoal` + `3000L Wood Vinegar` (`120 EU/t`, `12s`)
- **Distillation Tower (Crude Bio-tar Cuts, `120 EU/t`)**:
  - `IC-1` + `1000L Crude Bio-tar` → `400L Biogas` + `100L Water` + `200L Wood Vinegar` + `130L Light Fuel` + `70L Acetone` + `50L Acetic Acid` (`4.1s`)
  - `IC-2` + `1000L Crude Bio-tar` → `320L Kerosene` + `220L Naphthenic Acid` + `160L Phenol` + `110L Toluene` + `90L Benzene` (`13s`)
  - `IC-3` + `1000L Crude Bio-tar` → `300L Anthracene` + `150L Naphthalene` + `400L Heavy Fuel` (`20s`)
- **Mixer**: `2x Quicklime Dust` + `3000L Wood Vinegar` → `1000L Calcium Acetate Solution` (`16 EU/t`, `4s`)
- **Algae & Cellulose Chain**:
  - **Compressor**: `8x Algae Biomass` → `1x GT++ Compost` (`2 EU/t`, `5s`)
  - **Fermenter**: `1x Green Algae Biomass` → `1x Crushed Algae` (`8 EU/t`, `5s`)
  - **Brewery**: `1x Crushed Algae` + `IC-6` + `140L Water` → `140L Biomass` (`24 EU/t`, `10s`)
  - **Brewery**: `2x GT++ Cellulose Fiber` + `1000L Water` → `500L Biomass` (`4 EU/t`, `8.5s`)
  - **Chemical Reactor**: `IC-7` + `1000L Biomass` → `1x Compost` + `1000L Water` + `1000L CO2` (`30 EU/t`, `8s`)
  - **Electrolyzer**: `1x Compost` + `IC-8` + `2x Empty Cell` + `1000L Water` + `1000L CO2` → `1x Hydrogen Cell` + `1x Oxygen Cell` (`60 EU/t`, `10s`)

</details>

<details>
<summary><strong>Petrochemicals, Fuels &amp; Oxidizers</strong></summary>

- **Rocket Fuels & Oxidizers**:
  - **Mixer**: `IC-21` + `500L Liquid Oxygen` + `500L Liquid Nitrogen` → `1000L Cryonitrox Oxidizer` (`120 EU/t`, `8s`)
  - **LCR**: `IC-22` + `1000L RP-1` + `1000L Nitrogen` + `500L Oxygen` → `750L CN3H7O3 Rocket Fuel` (`480 EU/t`, `12s`)
  - **LCR**: `IC-9` + `1000L Oxygen` + `1000L Nitrogen` → `1000L Nitric Oxide` (`2048 EU/t`, `6s`; removes the single-block Chemical Reactor equivalent)
- **Ethanol & Acetylene**:
  - **Chemical Reactor**: `IC-2` + `Nickel Dust (cat.)` + `1000L Acetaldehyde` + `1000L Hydrogen` → `1000L Ethanol` (`120 EU/t`, `6s`)
  - **Chemical Reactor**: `IC-3` + `Phosphoric Acid Cell (cat.)` + `1000L Ethylene` + `1000L Steam` → `1000L Ethanol` (`120 EU/t`, `8s`)
  - **LCR**: `IC-1` + `Cobalt Dust (cat.)` + `1000L Methanol` + `1000L CO` + `1000L H2` → `1000L Ethanol` (`480 EU/t`, `10s`) — also `IC-24` `9x` batch (`90s`)
  - **LCR**: `IC-5` + `Iron Dust (cat.)` + `2000L CO` + `4000L H2` → `1000L Ethanol` + `1000L Water` (`480 EU/t`, `14s`)
  - **Chemical Dehydrator**: `IC-4` + `2000L Methane` → `1000L Acetylene` + `3000L Hydrogen` (`120 EU/t`, `12s`)
- **Glycerol**:
  - **CR / LCR**: `IC-1` + `500L Glycerol` + `500L Nitrogen Dioxide` → `750L Glyceryl Trinitrate` (`120 EU/t`, `12s`)
  - **LCR**: `IC-2` + `1000L Glycerol` + `500L Hydrogen` → `600L Methane` + `400L Water` (`480 EU/t`, `16s`)
  - **Fermenter**: `IC-1` + `1000L Glycerol` → `700L Vinegar` (`30 EU/t`, `30s`)
- **Phenol & Kerosene**:
  - **CR**: `IC-1` + `500L Phenol` + `500L Formaldehyde` → `750L Liquid Resin` (`120 EU/t`, `10s`)
  - **CR**: `IC-2` + `1000L Phenol` + `500L Hydrogen` → `850L Cyclohexane` (`480 EU/t`, `15s`)
  - **LCR**: `IC-2` + `Palladium Dust (cat.)` + `1000L Phenol` + `500L Hydrogen` → `800L Benzene` + `200L Water` (`480 EU/t`, `15s`)
  - **LCR**: `IC-1` + `500L Phenol` + `500L Nitration Mixture` → `750L Nitrobenzene` (`480 EU/t`, `20s`)
  - **LCR**: `IC-2` + `1000L Kerosene` + `300L Hydrogen` → `700L Light Fuel` + `400L Methane` (`480 EU/t`, `20s`)
  - **CR**: `IC-3` + `1000L Kerosene` + `100L Sulfuric Acid` → `900L Sulfuric Light Fuel` (`120 EU/t`, `12s`)
- **Naphtha, Xylene HDA, Coal Gas & Propane**:
  - **LCR**: `Platinum Dust (cat.)` + `1000L Naphtha` → `400L Naphthalene` + `300L Hydrogen` + `200L Methane` (`2048 EU/t`, `12s`)
  - **LCR**: `IC-11`/`IC-13` + `Chrome Dust (cat.)` + `1000L o-/m-Xylene` + `4000L Hydrogen` → `1000L Benzene` + `2000L Methane` (`480 EU/t`, `12s`)
  - **LCR (Water-Gas Shift)**: `IC-9` + `Hematite Dust (cat.)` + `1000L Coal Gas` + `1000L Steam` → `2000L Hydrogen` + `1000L CO2` (`120 EU/t`, `12s`)
  - **LCR (Boudouard)**: `Iron Dust (cat.)` + `2000L Coal Gas` → `1x Coal` + `1000L CO2` (`60 EU/t`, `16s`)
  - **CR**: `IC-3` + `Nickel Dust (cat.)` + `1000L Propene` + `1000L H2` → `1000L Propane` (`30 EU/t`, `10s`); `IC-4` + `Platinum Dust (cat.)` + `1000L Propane` → `1000L Propene` + `1000L H2` (`120 EU/t`, `12s`)

</details>

<details>
<summary><strong>Sulfur &amp; Inorganic Chemistry</strong></summary>

- **Carbon Disulfide (`CS2`) Alternatives**:
  - **LCR**: `IC-4` + `4x Sulfur Dust` + `Silicon Dioxide (cat.)` + `1000L Methane` → `1000L CS2` + `2000L H2S` (`480 EU/t`, `15s`)
  - **LCR**: `IC-5` + `1x Carbon Dust` + `2000L H2S` → `1000L CS2` + `2000L H2` (`480 EU/t`, `20s`)
  - **CR / LCR**: `IC-6` + `1x Sulfur Dust` + `1000L CO` → `1000L Carbonyl Sulfide` (`120 EU/t`, `10s`)
  - **LCR**: `IC-7` + `Aluminium Oxide (cat.)` + `2000L Carbonyl Sulfide` → `1000L CS2` + `1000L CO2` (`240 EU/t`, `16s`)
  - **EBF (`1500 K`)**: `IC-11` + `8x Charcoal` + `16x Sulfur Dust` → `3000L CS2` + `2x Dark Ash` (`120 EU/t`, `10 min`)
- **Frank-Caro Ammonia Chain**:
  - **EBF (`1200 K`)**: `3x Calcium Carbide Dust` + `1000L Nitrogen` → `1000L Calcium Cyanamide` + `1x Carbon Dust` (`120 EU/t`, `15s`)
  - **LCR**: `1000L Calcium Cyanamide` + `1500L Water` → `2000L Ammonia` + `5x Calcite Dust` (`30 EU/t`, `10s`)
- **Other Inorganic**:
  - **LCR**: `2x Hydrated Lime Dust` + `2000L Chlorine` → `1000L Calcium Hypochlorite` + `1000L Water` + `3x Calcium Chloride Dust` (`30 EU/t`, `12s`)
  - **LCR (Acid Breakdown)**: `IC-1` + `1000L Calcium Hypochlorite` + `2000L Hydrochloric Acid` → `2000L Chlorine` + `1000L Water` + `1x Quicklime Dust` (`30 EU/t`, `8s`)
  - **LCR (Thermal Breakdown)**: `IC-2` + `1000L Calcium Hypochlorite` → `1000L Chlorine` + `1000L Oxygen` + `1x Quicklime Dust` (`60 EU/t`, `10s`)
  - **CR**: `2x Potassium Dust` + `1000L Oxygen` → `1x Potash Dust` (`30 EU/t`, `5s`)

</details>

<details>
<summary><strong>Circuit Boards &amp; PCB Factory Lines</strong></summary>

- **Fiberglass Circuit Board**:
  - Alternate foil recipes in **CR / LCR** using Reinforced Epoxy Plate + Copper (`20x`), Silver (`16x`), or Gold (`8x` → `2x` boards) Foil + Sulfuric Acid.
  - **PCB Factory (Tier 1)** budget line scaling across plastic tiers (`tier >= 3`) using Copper + Annealed Copper Foil + `H2SO4` + `FeCl3`.
- **Advanced Fiberglass Circuit Board** — **PCB Factory (Tier 1)** lines (`tier >= 3`):
  - Aluminium + **Vibrant Alloy** Foil (`H2SO4` + `FeCl3`)
  - Aluminium + **Energetic Silver** Foil (`H2SO4` + `FeCl3` or `Sodium Persulfate`)
- **Elite Multifiberglass Circuit Board** — **PCB Factory (Tier 1)** lines (`tier >= 4`):
  - Palladium + **Platinum & Iridium** Foil (`H2SO4` + `FeCl3` or `Sodium Persulfate`)
  - Palladium + **Melodic Alloy** Foil (`H2SO4` + `FeCl3` or `Sodium Persulfate`)
- **Advanced Epoxy Circuit Board** — **PCB Factory (Tier 1)** line (`tier >= 2`):
  - **Electrum** Foil + `H2SO4` + `FeCl3`

</details>

<details>
<summary><strong>Nuclear Fuels &amp; Depleted Rod Recycling</strong></summary>

- **Reactor Fuel Processing Plant**:
  - `IC-31` + `800L LiFBeF2UF4` + `120L ThF4` + `80L UF4` → `1000L LiFBeF2ThF4UF4` (`2048 EU/t`, `16 min`)
  - `IC-32` + `780L LiFBeF2UF4` + `120L ZrF4` + `40L ThF4` + `60L Molten Plutonium` → `1000L LiFBeF2ZrF4UF4` (`4096 EU/t`, `20 min`)
- **LFTR**:
  - `100L LiFBeF2ThF4UF4` + `200L Li2BeF4` → `120L LiFBeF2UF4FP` + `160L LiFBeF2ThF4` + `24L UF6` (`40,960` output power, `1m40s`)
  - `100L LiFBeF2ZrF4UF4` + `200L Li2BeF4` + `10L Molten Plutonium` → `80L LiFBeF2UF4FP` + `120L LiFBeF2ThF4` + `12L UF6` (`24,576` output power, `1m40s`)
- **Naquadah Fuel Rods (Assembler, `1920 EU/t`)**: Direct crafting of Single (`4x Naquadah Dust`), Dual, and Quad Naquadah Fuel Rods using Large Tungstensteel Fluid Cells.
- **Depleted Naquadah Rod Recycling (Thermal Centrifuge, `120 EU/t`)**: Replaces default recipes for 1x/2x/4x depleted rods with Iron Dust (`100%`) + Tiny Naquadah Dust (`5%` / `9%` / `16%`).
- **Mk1 Fusion Reactor Power-Gen Plasmas**:
  - `125L Oxygen + 125L Tritium` → `96L Fluorine Plasma` (`16 ticks`, `14,336 EU/t`, `140M EU` startup)
  - `125L Chlorine + 125L Deuterium` → `80L Argon Plasma` (`16 ticks`, `16,384 EU/t`, `150M EU` startup)
- **Mk1+–Mk3 Fusion Reactor Bottleneck Alternatives** *(slower / higher EU/t tradeoff to bypass Beryllium+Deuterium, Tritium, He-3, Arsenic, or Iridium)*:
  - `16L Molten Boron + 250L Helium` → `125L Nitrogen Plasma` (`24 ticks`, `24,576 EU/t`, `200M EU` startup, Mk1+)
  - `72L Molten Nickel + 250L Helium` → `72L Zinc Plasma` (`24 ticks`, `57,344 EU/t`, `220M EU` startup, Mk2)
  - `144L Molten Niobium + 500L Fluorine` → `288L Tin Plasma` (`28 ticks`, `61,440 EU/t`, `300M EU` startup, Mk2)
  - `144L Molten Molybdenum + 144L Molten Boron` → `144L Silver Plasma` (`24 ticks`, `61,440 EU/t`, `380M EU` startup, Mk2+)
  - `144L Molten Gold + 500L Nitrogen` → `144L Radon Plasma` (`48 ticks`, `122,880 EU/t`, `520M EU` startup, Mk3)

</details>

<details>
<summary><strong>Soldering, Super Fuel Binders, Crimson Cult &amp; Misc</strong></summary>

- **Soldering Alloy (Alloy Smelter)**: `7x Iron Ingot` + `3x Antimony Ingot` → `9x Soldering Alloy Ingot` (`120 EU/t`, `16s`)
- **Super Fuel Binders (Mixer)**:
  - Beeswax + Sulfur + Wood Dust + Advanced Glue + Sodium/Lithium/Caesium Dust → `4x` / `8x` / `12x` Super Fuel Binder
  - `16x Beeswax` + Sulfur + Wood Dust + `2000L Creosote` → `6x` Super Fuel Binder
  - `24x Super Fuel Binder` + Infused Dust (any of 6 aspects) + `36L Molten Void Metal` → `24x` Magic Super Fuel Binder
- **Furnace Fuel**: Forestry/oredict `itemBeeswax` burns for `500 ticks` (`25s`).
- **Crimson Cult Armor Recycling (Macerator, `24 EU/t`, `12s`)**: Macerates all 7 Crimson Cult robe/plate armor pieces into guaranteed Shadow Metal Nuggets plus chance outputs of Thaumium Ingots, Void Metal Nuggets, and Enchanted Fabric.
- **Radioactive Waste (GoodGenerator)**:
  - **Assembler**: `1x Radioactive Waste` + `2x Gunpowder` → Neon-green Firework Star
  - **Mixer**: `1x Radioactive Waste` + `1x Bone Meal` → `2x Lime Dye`

</details>

---

## Configuration

Settings can be edited either in-game via **Mods → `gtnh_additional_crafts` → Config** (which provides typed controls for both **GTNH Additional Crafts** and **Thaumic Boots**) or directly in `config/gtnh_additional_crafts.cfg`:

| Category | Key | Default | Description |
| --- | --- | --- | --- |
| `boilers` | `smallLiquidBoilerId` | `31810` | MetaTileEntity ID for Small Liquid Boiler (Bronze). |
| `boilers` | `largeLiquidBoilerId` | `31811` | MetaTileEntity ID for High Pressure Liquid Boiler (Steel). |
| `large_combustion_engine` | `defaultMaxEfficiency` | `10000` | Unboosted LCE max efficiency (`10000 = 100%`). |
| `large_combustion_engine` | `oxygenBoostedMaxEfficiency` | `30000` | Oxygen-boosted LCE max efficiency (`300%`). |
| `large_combustion_engine` | `dinitrogenTetroxideBoostedMaxEfficiency` | `40000` | `N2O4`-boosted LCE max efficiency (`400%`). |
| `large_combustion_engine` | `cryonitroxBoostedMaxEfficiency` | `60000` | Cryonitrox-boosted LCE/ECE max efficiency (`600%`). |
| `large_combustion_engine` | `overclockNominalOutput` | `5120` | LCE nominal EU/t in overclock mode. |
| `large_combustion_engine` | `overclockEfficiencyNumerator` / `Denominator` | `4` / `5` | LCE overclock fuel-efficiency multiplier (`80%`). |
| `large_combustion_engine` | `dinitrogenTetroxideConsumptionPerTick` | `1` | `N2O4` usage in `mB/t` (`20 L/s`). |
| `large_combustion_engine` | `cryonitroxConsumptionPerTick` | `2` | Cryonitrox usage in `mB/t` (`40 L/s`). |
| `large_semifluid_burner` | `defaultMaxEfficiency` / `oxygenBoostedMaxEfficiency` | `10000` / `15000` | Unboosted (`100%`) and Oxygen-boosted (`150%`) LSB max efficiency. |
| `large_semifluid_burner` | `baseNominalOutput` / `boostedNominalOutput` | `2048` / `4096` | Base and Oxygen-boosted LSB nominal EU/t. |
| `large_semifluid_burner` | `titaniumOutputNumerator` / `Denominator` | `3` / `2` | Titanium gearbox nominal output multiplier (`1.5x`). |
| `large_semifluid_burner` | `performanceOutputNumerator` / `Denominator` | `2` / `1` | Performance mode nominal output multiplier (`2x`). |
| `large_semifluid_burner` | `performanceEfficiencyNumerator` / `Denominator` | `4` / `5` | Performance mode efficiency multiplier (`80%`). |
| `large_semifluid_burner` | `baseLubricantPerCycle` / `boostedLubricantPerCycle` | `1` / `2` | Lubricant consumed every `72 ticks`. |
| `large_semifluid_burner` | `baseOxygenConsumptionPerTick` | `4` | Oxygen boost consumption (`80 L/s`). |
| `large_semifluid_burner` | `performanceLubricantNumerator` / `Denominator` | `2` / `1` | Performance mode lubricant multiplier (`2x`). |
| `large_semifluid_burner` | `performanceOxygenNumerator` / `Denominator` | `2` / `1` | Performance mode oxygen multiplier (`2x`). |
| `molecular_transformer` | `allowMultipleEnergyHatches` | `true` | Legacy flag (native in GTNH 2.9+). |

---

## Installation & Building

### Installing in GTNH (Prism Launcher)
1. Download the latest release JAR from [Releases](https://github.com/suichanwa/GTNH-additional-crafts/releases) (or build from source below).
2. Drop the JAR into your GTNH 2.9+ instance's `.minecraft/mods/` directory.
3. **Required mod**: `gregtech` (GT5-Unofficial). **Optional integrations**: `bartworks`, `miscutils` (GT++), `kekztech`, `Thaumcraft`, `ThaumicTinkerer`, `thaumicboots`, `NotEnoughItems`.

### Building from Source
Requires **Java 25** (matching `gradle/gradle-daemon-jvm.properties`):

```bash
./gradlew build
```

Built JARs are output to `build/libs/` (dev builds automatically increment `dev-version.txt`).

---

## License

MIT — see [LICENSE](LICENSE).
