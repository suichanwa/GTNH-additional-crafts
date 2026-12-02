package gtnh_additional_crafts.patches.gregtech;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.onElementPass;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.tooltip.TooltipHelper;
import gregtech.common.tileentities.machines.multi.MTELargeCombustionEngine;
import gtnh_additional_crafts.Config;
import gtnh_additional_crafts.fluid.ModFluids;

public class PatchedMTEDieselEngine extends MTELargeCombustionEngine {

    private static final IStructureDefinition<MTELargeCombustionEngine> CUSTOM_STRUCTURE_DEFINITION = createStructureDefinition();
    private static final String NBT_KEY_OVERCLOCK_MODE = "OverclockMode";

    private BoostMode boostMode = BoostMode.NONE;
    private boolean overclockMode = false;
    private int casingAmount = 0;

    private enum BoostMode {
        NONE,
        OXYGEN,
        DINITROGEN_TETROXIDE,
        CRYONITROX
    }

    public PatchedMTEDieselEngine(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    public PatchedMTEDieselEngine(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new PatchedMTEDieselEngine(super.mName);
    }

    @Override
    public IStructureDefinition<MTELargeCombustionEngine> getStructureDefinition() {
        return CUSTOM_STRUCTURE_DEFINITION;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        int normalNominalOutput = super.getNominalOutput();
        int overclockNominalOutput = Config.lceOverclockNominalOutput;
        long dinitrogenConsumptionPerSecond = (long) Config.lceDinitrogenTetroxideConsumptionPerTick * 20L;
        long cryonitroxConsumptionPerSecond = (long) Config.lceCryonitroxConsumptionPerTick * 20L;

        long normalOutput = calculateOutput(normalNominalOutput, Config.lceDefaultMaxEfficiency);
        long oxygenBoostedOutput = calculateOutput(normalNominalOutput, Config.lceOxygenBoostedMaxEfficiency);
        long dinitrogenOutput = calculateOutput(normalNominalOutput, Config.lceDinitrogenTetroxideBoostedMaxEfficiency);
        long cryonitroxOutput = calculateOutput(normalNominalOutput, Config.lceCryonitroxBoostedMaxEfficiency);

        int ocDenom = Math.max(1, Config.lceOverclockEfficiencyDenominator);
        int ocNormalEff = Math.max(0, Config.lceDefaultMaxEfficiency * Config.lceOverclockEfficiencyNumerator / ocDenom);
        int ocOxygenEff = Math
            .max(0, Config.lceOxygenBoostedMaxEfficiency * Config.lceOverclockEfficiencyNumerator / ocDenom);
        int ocDinitrogenEff = Math
            .max(0, Config.lceDinitrogenTetroxideBoostedMaxEfficiency * Config.lceOverclockEfficiencyNumerator / ocDenom);
        int ocCryonitroxEff = Math
            .max(0, Config.lceCryonitroxBoostedMaxEfficiency * Config.lceOverclockEfficiencyNumerator / ocDenom);

        long overclockNormalOutput = calculateOutput(overclockNominalOutput, ocNormalEff);
        long overclockOxygenOutput = calculateOutput(overclockNominalOutput, ocOxygenEff);
        long overclockDinitrogenOutput = calculateOutput(overclockNominalOutput, ocDinitrogenEff);
        long overclockCryonitroxOutput = calculateOutput(overclockNominalOutput, ocCryonitroxEff);
        String overclockMultiplierText = formatMultiplier(overclockNominalOutput, normalNominalOutput);

        String lubricantAmount = TooltipHelper.fluidText(1000L);
        String oxygenRate = TooltipHelper.fluidRateText(40L);
        String dinitrogenRate = TooltipHelper.fluidRateText(dinitrogenConsumptionPerSecond);
        String cryonitroxRate = TooltipHelper.fluidRateText(cryonitroxConsumptionPerSecond);

        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal("gt.multiblock.DieselEngine.machine_type"))
            .addInfo(StatCollector.translateToLocalFormatted("gt.multiblock.DieselEngine.desc1", lubricantAmount))
            .addInfo(
                "Supply " + oxygenRate
                    + " of Oxygen, "
                    + dinitrogenRate
                    + " of Dinitrogen Tetroxide (N\u2082O\u2084), or "
                    + cryonitroxRate
                    + " of Cryonitrox Oxidizer to boost output (optional)")
            .addInfo(
                StatCollector.translateToLocalFormatted(
                    "gt.multiblock.DieselEngine.default_output",
                    TooltipHelper.euRateText(normalOutput),
                    TooltipHelper.effText(Config.lceDefaultMaxEfficiency / 10000.0f)))
            .addInfo(
                "Oxygen Boost: Produces " + TooltipHelper.euRateText(oxygenBoostedOutput)
                    + " at "
                    + TooltipHelper.effText(Config.lceOxygenBoostedMaxEfficiency / 10000.0f)
                    + " fuel efficiency")
            .addInfo(
                "N\u2082O\u2084 Boost: Produces " + TooltipHelper.euRateText(dinitrogenOutput)
                    + " at "
                    + TooltipHelper.effText(Config.lceDinitrogenTetroxideBoostedMaxEfficiency / 10000.0f)
                    + " fuel efficiency")
            .addInfo(
                "Cryonitrox Boost: Produces " + TooltipHelper.euRateText(cryonitroxOutput)
                    + " at "
                    + TooltipHelper.effText(Config.lceCryonitroxBoostedMaxEfficiency / 10000.0f)
                    + " fuel efficiency")
            .addInfo(
                "Screwdriver right-click toggles Overclock Mode (" + TooltipHelper.speedText(overclockMultiplierText)
                    + " nominal, "
                    + TooltipHelper.effText((float) Config.lceOverclockEfficiencyNumerator / ocDenom)
                    + " eff: "
                    + TooltipHelper.euRateText(overclockNormalOutput)
                    + " default, "
                    + TooltipHelper.euRateText(overclockOxygenOutput)
                    + " O\u2082, "
                    + TooltipHelper.euRateText(overclockDinitrogenOutput)
                    + " N\u2082O\u2084, "
                    + TooltipHelper.euRateText(overclockCryonitroxOutput)
                    + " Cryonitrox)")
            .addInfo(
                "Supports standard and "
                    + TooltipHelper.coloredText("16A / Exotic", EnumChatFormatting.GOLD)
                    + " Dynamo Hatches")
            .addInfo(StatCollector.translateToLocal("gt.multiblock.DieselEngine.intake_warning"))
            .addPollutionAmount(getPollutionPerSecond((ItemStack) null))
            .beginStructureBlock(8, 3, 4, false)
            .addController("Front left, 2nd layer")
            .addCasing("21", "PTFE Frame Box", false)
            .addCasing("19", "Chemically Inert Machine Casing", false)
            .addCasing("10-15", StatCollector.translateToLocal("gt.blockcasings4.2.name"), false)
            .addCasing("8", StatCollector.translateToLocal("gt.blockcasings4.13.name"), false)
            .addCasing("4", StatCollector.translateToLocal("gt.blockcasings2.4.name"), false)
            .addDynamoHatch("1", "Right center casing (standard or 16A/Exotic)", 3)
            .addMaintenanceHatch("1", "Any titanium machine casing NOT next to a gearbox", 2)
            .addMufflerHatch("1", "Any titanium machine casing NOT next to a gearbox", 2)
            .addInputHatch("1+", "Any titanium machine casing next to a gearbox", 1)
            .addAir("4x2 area in front of the engine intake casings")
            .addStructureInfo("")
            .addStructureFooter(StatCollector.translateToLocal("GT5U.MBTT.Structure.DynamoLimit"))
            .toolTipFinisher();
        return tt;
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

        boolean consumedDinitrogenTetroxide = depleteDinitrogenTetroxideForBoost();
        boostMode = consumedDinitrogenTetroxide ? BoostMode.DINITROGEN_TETROXIDE : BoostMode.NONE;
        return consumedDinitrogenTetroxide;
    }

    @Override
    protected int getNominalOutput() {
        if (overclockMode) {
            return Config.lceOverclockNominalOutput;
        }
        return super.getNominalOutput();
    }

    @Override
    public int getMaxEfficiency(ItemStack itemStack) {
        int maxEfficiency;
        if (!super.boostEu) {
            maxEfficiency = Config.lceDefaultMaxEfficiency;
        } else if (boostMode == BoostMode.CRYONITROX) {
            maxEfficiency = Config.lceCryonitroxBoostedMaxEfficiency;
        } else if (boostMode == BoostMode.DINITROGEN_TETROXIDE) {
            maxEfficiency = Config.lceDinitrogenTetroxideBoostedMaxEfficiency;
        } else {
            maxEfficiency = Config.lceOxygenBoostedMaxEfficiency;
        }
        return applyOverclockEfficiencyPenalty(maxEfficiency);
    }

    @Override
    public CheckRecipeResult checkProcessing() {
        boostMode = BoostMode.NONE;
        return super.checkProcessing();
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack,
        List<StructureError> aErrorList) {
        casingAmount = 0;
        if (!checkPiece("main", 1, 1, 1, aErrorList)) {
            return;
        }
        checkCasingMin(aErrorList, casingAmount, 10);
        checkHasMaintenanceHatch(aErrorList);
        checkHasMufflerHatch(aErrorList);
        checkHasInputHatch(aErrorList);
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        IGregTechTileEntity baseMetaTileEntity = getBaseMetaTileEntity();
        if (baseMetaTileEntity != null && baseMetaTileEntity.isClientSide()) {
            return;
        }

        overclockMode = !overclockMode;
        if (baseMetaTileEntity != null) {
            baseMetaTileEntity.issueTextureUpdate();
        }

        if (player != null) {
            String mult = formatMultiplier(Config.lceOverclockNominalOutput, super.getNominalOutput());
            GTUtility.sendChatToPlayer(
                player,
                overclockMode ? "Overclock mode enabled: " + mult + " nominal output, lower fuel efficiency."
                    : "Overclock mode disabled: normal output and efficiency.");
        }
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setBoolean(NBT_KEY_OVERCLOCK_MODE, overclockMode);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        overclockMode = nbt.getBoolean(NBT_KEY_OVERCLOCK_MODE);
    }

    private boolean isBoosterRequest(FluidStack fluidStack) {
        if (fluidStack == null) {
            return false;
        }
        Materials booster = getBooster();
        if (booster == null) {
            return false;
        }
        FluidStack boosterGas = booster.getGas(Math.max(1, fluidStack.amount));
        return boosterGas != null && fluidStack.isFluidEqual(boosterGas);
    }

    private boolean depleteCryonitroxForBoost(int boosterRequestedPerTick) {
        int consumption = Math.max(boosterRequestedPerTick, Math.max(1, Config.lceCryonitroxConsumptionPerTick));
        FluidStack cryonitrox = ModFluids.getCryonitroxOxidizer(consumption);
        return cryonitrox != null && super.depleteInput(cryonitrox);
    }

    private boolean depleteDinitrogenTetroxideForBoost() {
        FluidStack dinitrogenTetroxide = Materials.DinitrogenTetroxide
            .getGas(Math.max(1, Config.lceDinitrogenTetroxideConsumptionPerTick));
        return dinitrogenTetroxide != null && super.depleteInput(dinitrogenTetroxide);
    }

    private int applyOverclockEfficiencyPenalty(int efficiency) {
        if (!overclockMode) {
            return efficiency;
        }
        int denominator = Math.max(1, Config.lceOverclockEfficiencyDenominator);
        return Math.max(0, efficiency * Config.lceOverclockEfficiencyNumerator / denominator);
    }

    private static IStructureDefinition<MTELargeCombustionEngine> createStructureDefinition() {
        return StructureDefinition.<MTELargeCombustionEngine>builder()
            .addShape(
                "main",
                new String[][] {
                    { "    ----", "    ----", "        " },
                    { "EBECCCCE", "E~ECCCCE", "EDEDDDDE" },
                    { "EBEFFFFE", "DBBAAAAG", "DDDDDDDD" },
                    { "EBEBBBBE", "EBEFFFFE", "EDEDDDDE" }
                })
            .addElement('A', Casings.TitaniumGearBoxCasing.asElement())
            .addElement(
                'B',
                buildHatchAdder(MTELargeCombustionEngine.class)
                    .atLeast(HatchElement.Maintenance, HatchElement.Muffler)
                    .casingIndex(Casings.StableTitaniumMachineCasing.textureId)
                    .hint(2)
                    .buildAndChain(
                        onElementPass(
                            x -> ((PatchedMTEDieselEngine) x).casingAmount++,
                            Casings.StableTitaniumMachineCasing.asElement())))
            .addElement('C', Casings.EngineIntakeCasing.asElement())
            .addElement('D', Casings.ChemicallyInertMachineCasing.asElement())
            .addElement('E', GTStructureUtility.ofFrame(Materials.Polytetrafluoroethylene))
            .addElement(
                'F',
                buildHatchAdder(MTELargeCombustionEngine.class)
                    .atLeast(HatchElement.InputHatch)
                    .casingIndex(Casings.StableTitaniumMachineCasing.textureId)
                    .hint(1)
                    .buildAndChain(
                        onElementPass(
                            x -> ((PatchedMTEDieselEngine) x).casingAmount++,
                            Casings.StableTitaniumMachineCasing.asElement())))
            .addElement(
                'G',
                HatchElement.Dynamo.or(HatchElement.ExoticDynamo)
                    .newAny(Casings.ChemicallyInertMachineCasing.textureId, 3))
            .build();
    }

    private static long calculateOutput(int nominalOutput, int maxEfficiency) {
        return (long) nominalOutput * maxEfficiency / 10000L;
    }

    private static String formatMultiplier(int numerator, int denominator) {
        if (denominator <= 0) {
            return "1x";
        }
        double ratio = (double) numerator / (double) denominator;
        if (Math.abs(ratio - Math.rint(ratio)) < 0.005) {
            return String.format("%dx", Math.round(ratio));
        }
        return String.format("%.2fx", ratio)
            .replaceAll("0+x$", "x");
    }
}
