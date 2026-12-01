package gtnh_additional_crafts.client;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.util.GTUtility;
import gregtech.common.config.Client;
import gregtech.common.items.ItemFluidDisplay;
import gtnh_additional_crafts.fluid.ChemicalFormulaFluid;

/**
 * Adds chemical formula tooltips to fluid containers (Universal Fluid Cells, buckets,
 * tanks, fluid blocks) holding one of our fluids. {@link ItemFluidDisplay} and ModularUI2
 * fluid slots already receive the formula directly via {@link ChemicalFormulaFluid#getMaterial()}.
 */
@SideOnly(Side.CLIENT)
public class FluidTooltipHandler {

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!Client.tooltip.showFormula || event == null || event.itemStack == null || event.toolTip == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        Item item = stack.getItem();
        if (item == null || item instanceof ItemFluidDisplay) {
            return;
        }

        Fluid fluid = resolveContainedFluid(stack, item);
        if (!(fluid instanceof ChemicalFormulaFluid)) {
            return;
        }

        String formula = ((ChemicalFormulaFluid) fluid).getChemicalFormula();
        if (!GTUtility.isStringValid(formula)) {
            return;
        }

        List<String> tooltip = event.toolTip;
        if (tooltip.contains(formula)) {
            return;
        }

        int insertIndex = Math.min(1, tooltip.size());
        tooltip.add(insertIndex, formula);
    }

    private static Fluid resolveContainedFluid(ItemStack stack, Item item) {
        if (item instanceof IFluidContainerItem) {
            FluidStack contained = ((IFluidContainerItem) item).getFluid(stack);
            if (contained != null && contained.getFluid() != null) {
                return contained.getFluid();
            }
        }

        FluidStack registered = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (registered != null && registered.getFluid() != null) {
            return registered.getFluid();
        }

        if (item instanceof ItemBlock) {
            Block block = ((ItemBlock) item).field_150939_a;
            if (block != null) {
                return FluidRegistry.lookupFluidForBlock(block);
            }
        }

        return null;
    }
}
