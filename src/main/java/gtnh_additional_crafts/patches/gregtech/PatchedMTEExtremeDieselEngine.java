package gtnh_additional_crafts.patches.gregtech;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.Materials;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.tooltip.TooltipHelper;
import gregtech.common.tileentities.machines.multi.MTEExtremeCombustionEngine;
import gtnh_additional_crafts.Config;
import gtnh_additional_crafts.fluid.ModFluids;

public class PatchedMTEExtremeDieselEngine extends MTEExtremeCombustionEngine {

    private BoostMode boostMode = BoostMode.NONE;

    private enum BoostMode {
        NONE,
        OXYGEN,
        CRYONITROX
    }

    public PatchedMTEExtremeDieselEngine(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    public PatchedMTEExtremeDieselEngine(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new PatchedMTEExtremeDieselEngine(super.mName);
    }

    @Override
    public boolean depleteInput(FluidStack fluidStack) {
        if (!isBoosterRequest(fluidStack)) {
            return super.depleteInput(fluidStack);
        }

        if (depleteCryonitroxForBoost(fluidStack.amount)) {
            boostMode = BoostMode.CRYONITROX;
            return true;
        }

        if (super.depleteInput(fluidStack)) {
            boostMode = BoostMode.OXYGEN;
            return true;
        }

        boostMode = BoostMode.NONE;
        return false;
    }

    @Override
    public int getMaxEfficiency(ItemStack itemStack) {
        if (!super.boostEu) {
            return Config.lceDefaultMaxEfficiency;
        }
        if (boostMode == BoostMode.CRYONITROX) {
            return Config.lceCryonitroxBoostedMaxEfficiency;
        }
        return Config.lceOxygenBoostedMaxEfficiency;
    }

    @Override
    public CheckRecipeResult checkProcessing() {
        boostMode = BoostMode.NONE;
        return super.checkProcessing();
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        long defaultOutput = calculateOutput(getNominalOutput(), Config.lceDefaultMaxEfficiency);
        long oxygenOutput = calculateOutput(getNominalOutput(), Config.lceOxygenBoostedMaxEfficiency);
        long cryonitroxOutput = calculateOutput(getNominalOutput(), Config.lceCryonitroxBoostedMaxEfficiency);
        long cryonitroxConsumptionPerSecond = (long) Config.lceCryonitroxConsumptionPerTick * 20L;

        String lubricantAmount = TooltipHelper.fluidText(8000L);
        String oxygenRate = TooltipHelper.fluidRateText(40L);
        String cryonitroxRate = TooltipHelper.fluidRateText(cryonitroxConsumptionPerSecond);

        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType("Combustion Generator, ECE")
            .addInfo(
                "Supply High Octane Gasoline and " + lubricantAmount
                    + " of Lubricant per hour to run; ramps up to "
                    + TooltipHelper.effText(Config.lceOxygenBoostedMaxEfficiency / 10000.0f)
                    + " (Liquid O\u2082) or "
                    + TooltipHelper.effText(Config.lceCryonitroxBoostedMaxEfficiency / 10000.0f)
                    + " (Cryonitrox) efficiency")
            .addInfo(
                "Supply " + oxygenRate
                    + " of Liquid Oxygen or "
                    + cryonitroxRate
                    + " of Cryonitrox Oxidizer to boost output (optional)")
            .addInfo(
                StatCollector.translateToLocalFormatted(
                    "gt.multiblock.DieselEngine.default_output",
                    TooltipHelper.euRateText(defaultOutput),
                    TooltipHelper.effText(Config.lceDefaultMaxEfficiency / 10000.0f)))
            .addInfo(
                "Liquid Oxygen Boost: Produces " + TooltipHelper.euRateText(oxygenOutput)
                    + " at "
                    + TooltipHelper.effText(Config.lceOxygenBoostedMaxEfficiency / 10000.0f)
                    + " fuel efficiency")
            .addInfo(
                "Cryonitrox Boost: Produces " + TooltipHelper.euRateText(cryonitroxOutput)
                    + " at "
                    + TooltipHelper.effText(Config.lceCryonitroxBoostedMaxEfficiency / 10000.0f)
                    + " fuel efficiency")
            .addInfo(StatCollector.translateToLocal("gt.multiblock.DieselEngine.intake_warning2"))
            .addPollutionAmount(getPollutionPerSecond((ItemStack) null))
            .beginStructureBlock(10, 5, 5, false)
            .addController("Front left, 2nd layer")
            .addCasing("30-33", "Robust Tungstensteel Machine Casing", false)
            .addCasing("32", "PTFE Frame Box", false)
            .addCasing("30", "Chemically Inert Machine Casing", false)
            .addCasing("20", "PTFE Pipe Casing", false)
            .addCasing("12", "Tungstensteel Firebox Casing", false)
            .addCasing("12", "Extreme Engine Intake Casing", false)
            .addCasing("4-7", "Tungstensteel Turbine Casing", false)
            .addCasing("6", "Steel Gear Box Casing", false)
            .addDynamoHatch("1", "Right center casing", 3)
            .addMaintenanceHatch("1", "Any tungstensteel machine casing NOT next to a gearbox", 2)
            .addMufflerHatch("1", "Any tungstensteel machine casing NOT next to a gearbox", 2)
            .addInputHatch("1+", "Any tungstensteel machine casing next to a gearbox", 1)
            .addAir("3x4 area above the extreme engine intake casings")
            .addStructureInfo("")
            .addStructureFooter(StatCollector.translateToLocal("GT5U.MBTT.Structure.DynamoLimit"))
            .toolTipFinisher();
        return tt;
    }

    private boolean isBoosterRequest(FluidStack fluidStack) {
        if (fluidStack == null) {
            return false;
        }
        Materials booster = getBooster();
        if (booster != null) {
            FluidStack boosterGas = booster.getGas(Math.max(1, fluidStack.amount));
            if (boosterGas != null && fluidStack.isFluidEqual(boosterGas)) {
                return true;
            }
            FluidStack boosterFluid = booster.getFluid(Math.max(1, fluidStack.amount));
            if (boosterFluid != null && fluidStack.isFluidEqual(boosterFluid)) {
                return true;
            }
        }
        return false;
    }

    private boolean depleteCryonitroxForBoost(int boosterRequestedPerTick) {
        int consumption = Math.max(boosterRequestedPerTick, Math.max(1, Config.lceCryonitroxConsumptionPerTick));
        FluidStack cryonitrox = ModFluids.getCryonitroxOxidizer(consumption);
        return cryonitrox != null && super.depleteInput(cryonitrox);
    }

    private static long calculateOutput(int nominalOutput, int maxEfficiency) {
        return (long) nominalOutput * maxEfficiency / 10000L;
    }
}
