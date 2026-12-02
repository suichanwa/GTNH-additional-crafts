package gtnh_additional_crafts.recipe.loaders;

import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipeConstants;
import gtnh_additional_crafts.MyMod;
import gtnh_additional_crafts.recipe.util.FluidLookup;

public final class FusionPlasmaRecipes {

    private FusionPlasmaRecipes() {}

    public static void register() {
        registerMk1FluorinePlasmaRecipe();
        registerMk1ArgonPlasmaRecipe();
        registerAltNitrogenPlasmaRecipe();
        registerAltZincPlasmaRecipe();
        registerAltTinPlasmaRecipe();
        registerAltSilverPlasmaRecipe();
        registerAltRadonPlasmaRecipe();
    }

    // 16O + 3H -> 19F: true-Mk1 power-gen alternative skipping Deuterium (140M startup)
    public static void registerMk1FluorinePlasmaRecipe() {
        FluidStack oxygen = FluidLookup.getFluidOrGas(Materials.Oxygen, 125L);
        FluidStack tritium = FluidLookup.getFluidOrGas(Materials.Tritium, 125L);
        FluidStack fluorinePlasma = Materials.Fluorine.getPlasma(96L);

        registerFusionPlasma(
            oxygen,
            tritium,
            fluorinePlasma,
            16,
            14336L,
            140_000_000L,
            "125L Oxygen + 125L Tritium -> 96L Fluorine Plasma (Mk1, 140M startup)");
    }

    // 35Cl + 2H -> 36Ar + n: capstone true-Mk1 Chlorine sink & highest Mk1 plasma density (150M startup)
    public static void registerMk1ArgonPlasmaRecipe() {
        FluidStack chlorine = FluidLookup.getFluidOrGas(Materials.Chlorine, 125L);
        FluidStack deuterium = FluidLookup.getFluidOrGas(Materials.Deuterium, 125L);
        FluidStack argonPlasma = Materials.Argon.getPlasma(80L);

        registerFusionPlasma(
            chlorine,
            deuterium,
            argonPlasma,
            16,
            16384L,
            150_000_000L,
            "125L Chlorine + 125L Deuterium -> 80L Argon Plasma (Mk1, 150M startup)");
    }

    // 11B + 4He -> 14N + n: Mk1+ Nitrogen Plasma alternative avoiding Beryllium + Deuterium (200M startup)
    public static void registerAltNitrogenPlasmaRecipe() {
        FluidStack boron = Materials.Boron.getMolten(16L);
        FluidStack helium = FluidLookup.getFluidOrGas(Materials.Helium, 250L);
        FluidStack nitrogenPlasma = Materials.Nitrogen.getPlasma(125L);

        registerFusionPlasma(
            boron,
            helium,
            nitrogenPlasma,
            24,
            24576L,
            200_000_000L,
            "16L Molten Boron + 250L Helium -> 125L Nitrogen Plasma (Mk1+, 200M startup)");
    }

    // 60Ni + 4He -> 64Zn: Mk2 Zinc Plasma alternative avoiding Tritium (220M startup)
    public static void registerAltZincPlasmaRecipe() {
        FluidStack nickel = Materials.Nickel.getMolten(72L);
        FluidStack helium = FluidLookup.getFluidOrGas(Materials.Helium, 250L);
        FluidStack zincPlasma = Materials.Zinc.getPlasma(72L);

        registerFusionPlasma(
            nickel,
            helium,
            zincPlasma,
            24,
            57344L,
            220_000_000L,
            "72L Molten Nickel + 250L Helium -> 72L Zinc Plasma (Mk2, 220M startup)");
    }

    // 93Nb + 19F -> 112Sn: Mk2 Tin Plasma alternative avoiding Silver + Helium-3 (300M startup)
    public static void registerAltTinPlasmaRecipe() {
        FluidStack niobium = Materials.Niobium.getMolten(144L);
        FluidStack fluorine = FluidLookup.getFluidOrGas(Materials.Fluorine, 500L);
        FluidStack tinPlasma = Materials.Tin.getPlasma(288L);

        registerFusionPlasma(
            niobium,
            fluorine,
            tinPlasma,
            28,
            61440L,
            300_000_000L,
            "144L Molten Niobium + 500L Fluorine -> 288L Tin Plasma (Mk2, 300M startup)");
    }

    // 96Mo + 11B -> 107Ag: Mk2+ Silver Plasma alternative avoiding Gold + Arsenic (380M startup)
    public static void registerAltSilverPlasmaRecipe() {
        FluidStack molybdenum = Materials.Molybdenum.getMolten(144L);
        FluidStack boron = Materials.Boron.getMolten(144L);
        FluidStack silverPlasma = Materials.Silver.getPlasma(144L);

        registerFusionPlasma(
            molybdenum,
            boron,
            silverPlasma,
            24,
            61440L,
            380_000_000L,
            "144L Molten Molybdenum + 144L Molten Boron -> 144L Silver Plasma (Mk2+, 380M startup)");
    }

    // 197Au + 14N -> 211Rn: Mk3 Radon Plasma alternative avoiding Iridium + Fluorine (520M startup)
    public static void registerAltRadonPlasmaRecipe() {
        FluidStack gold = Materials.Gold.getMolten(144L);
        FluidStack nitrogen = FluidLookup.getFluidOrGas(Materials.Nitrogen, 500L);
        FluidStack radonPlasma = Materials.Radon.getPlasma(144L);

        registerFusionPlasma(
            gold,
            nitrogen,
            radonPlasma,
            48,
            122880L,
            520_000_000L,
            "144L Molten Gold + 500L Nitrogen -> 144L Radon Plasma (Mk3, 520M startup)");
    }

    private static void registerFusionPlasma(FluidStack inputA, FluidStack inputB, FluidStack outputPlasma,
        int durationTicks, long eut, long startupEu, String description) {
        if (inputA == null || inputB == null || outputPlasma == null) {
            MyMod.logInfo("Skipped Fusion Reactor recipe (" + description + "): required fluid/plasma unavailable.");
            return;
        }

        GTValues.RA.stdBuilder()
            .fluidInputs(inputA, inputB)
            .fluidOutputs(outputPlasma)
            .duration(durationTicks)
            .eut(eut)
            .metadata(GTRecipeConstants.FUSION_THRESHOLD, startupEu)
            .addTo(RecipeMaps.fusionRecipes);

        MyMod.logInfo("Registered Fusion Reactor recipe: " + description + ".");
    }
}
