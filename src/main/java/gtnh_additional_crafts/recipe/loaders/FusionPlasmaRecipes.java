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
