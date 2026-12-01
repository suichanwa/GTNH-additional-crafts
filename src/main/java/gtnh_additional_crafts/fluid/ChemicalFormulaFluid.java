package gtnh_additional_crafts.fluid;

import java.util.List;
import java.util.Locale;

import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.TextureSet;
import gregtech.api.util.GTUtility;
import gregtech.common.config.Client;
import gtPlusPlus.api.objects.minecraft.FluidGT6;
import gtPlusPlus.core.material.Material;
import gtPlusPlus.core.material.MaterialStack;
import gtPlusPlus.core.material.state.MaterialState;

/**
 * Base fluid class that integrates with GregTech's {@code ItemFluidDisplay.addTooltipForFluid}
 * and ModularUI2's {@code MCHelper.getFluidTooltip} so our fluids display their chemical formula
 * in tooltips identically to native GregTech / BartWorks / GT++ fluids.
 */
public abstract class ChemicalFormulaFluid extends FluidGT6 {

    private final int rgbColor;
    private final String chemicalFormula;
    private final Material tooltipMaterial;

    protected ChemicalFormulaFluid(String fluidName, String defaultLocalName, int rgbColor, String chemicalFormula,
        boolean gaseous) {
        super(fluidName, fluidName, toRGBA(rgbColor), defaultLocalName);
        if (GregTechAPI.sGTBlockIconload != null) {
            GregTechAPI.sGTBlockIconload.remove(this);
        }
        setUnlocalizedName(fluidName);
        this.rgbColor = rgbColor;
        this.chemicalFormula = chemicalFormula;
        this.tooltipMaterial = new FluidTooltipMaterial(
            fluidName,
            defaultLocalName,
            toRGBA(rgbColor),
            chemicalFormula,
            gaseous);
    }

    public String getChemicalFormula() {
        return chemicalFormula;
    }

    @Override
    public int getColor() {
        return rgbColor;
    }

    @Override
    public void run() {
        // Keep custom still/flow icons registered by our BlockFluidClassic subclasses.
    }

    @Override
    public String getLocalizedName() {
        String key = getUnlocalizedName();
        return StatCollector.translateToLocal(key);
    }

    @Override
    public String getLocalizedName(FluidStack stack) {
        return getLocalizedName();
    }

    @Override
    public Material getMaterial() {
        return tooltipMaterial;
    }

    private static short[] toRGBA(int rgb) {
        return new short[] { (short) ((rgb >> 16) & 0xFF), (short) ((rgb >> 8) & 0xFF), (short) (rgb & 0xFF), 255 };
    }

    /**
     * Lightweight tooltip-only {@link Material} wrapper used solely by
     * {@code ItemFluidDisplay.getMaterial(Fluid)} -> {@code addTooltips(List)}.
     * Immediately removes itself from GT++ global material registries so GT++ never
     * generates items, cells, fluids, or recipes for it.
     */
    private static final class FluidTooltipMaterial extends Material {

        private final String formula;

        FluidTooltipMaterial(String fluidName, String defaultLocalName, short[] rgba, String formula,
            boolean gaseous) {
            super(
                "gtnh_additional_crafts_" + fluidName,
                defaultLocalName,
                gaseous ? MaterialState.PURE_GAS : MaterialState.PURE_LIQUID,
                TextureSet.SET_FLUID,
                1L,
                rgba,
                0,
                100,
                0L,
                0L,
                false,
                formula,
                0,
                false,
                false,
                new MaterialStack[0]);
            this.formula = formula;

            Material.mMaterialMap.remove(this);
            String lowerLocal = defaultLocalName.toLowerCase(Locale.ROOT);
            if (Material.mMaterialCache.get(lowerLocal) == this) {
                Material.mMaterialCache.remove(lowerLocal);
            }
            String unloc = getUnlocalizedName();
            if (unloc != null && Material.mMaterialsByName.get(unloc) == this) {
                Material.mMaterialsByName.remove(unloc);
            }
            if (unloc != null) {
                Material.mComponentMap.remove(unloc);
            }
        }

        @Override
        public void addTooltips(List<String> list) {
            if (Client.tooltip.showFormula && GTUtility.isStringValid(formula)) {
                list.add(formula);
            }
        }
    }
}
