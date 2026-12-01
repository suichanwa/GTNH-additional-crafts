package gtnh_additional_crafts.client.nei;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidContainerItem;

import bartworks.system.material.Werkstoff;
import codechicken.nei.SearchField;
import codechicken.nei.SearchTokenParser;
import codechicken.nei.api.ItemFilter;
import codechicken.nei.recipe.StackInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.IOreMaterial;
import gregtech.common.items.ItemFluidDisplay;
import gregtech.nei.searchprovider.ChemicalFormulaFilter;
import gtPlusPlus.core.material.Material;
import gtnh_additional_crafts.fluid.ChemicalFormulaFluid;

/**
 * NEI search provider (ALWAYS mode) that matches fluid displays and filled fluid containers
 * by their normalized chemical formula — so typing e.g. {@code N2O4}, {@code CaCN2}, {@code COS},
 * {@code Ca(ClO)2}, or {@code H2SO4} directly in NEI shows the exact corresponding fluid(s).
 */
@SideOnly(Side.CLIENT)
public class FluidFormulaSearchProvider implements SearchTokenParser.ISearchParserProvider {

    private static final Map<Fluid, String> NORMALIZED_FORMULA_CACHE = new ConcurrentHashMap<Fluid, String>();

    @Override
    public ItemFilter getFilter(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            return stack -> false;
        }
        final Pattern pattern = SearchField.getPattern(searchText);
        if (pattern == null) {
            return stack -> false;
        }
        return stack -> {
            String formula = getNormalizedFormulaForStack(stack);
            return !formula.isEmpty() && pattern.matcher(formula)
                .find();
        };
    }

    @Override
    public char getPrefix() {
        return '\0';
    }

    @Override
    public EnumChatFormatting getHighlightedColor() {
        return EnumChatFormatting.GREEN;
    }

    @Override
    public SearchTokenParser.SearchMode getSearchMode() {
        return SearchTokenParser.SearchMode.ALWAYS;
    }

    @Override
    public String getName() {
        return "fluidFormula";
    }

    private static String getNormalizedFormulaForStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return "";
        }
        Fluid fluid = extractFluid(stack);
        if (fluid == null) {
            return "";
        }
        return getNormalizedFormulaForFluid(fluid);
    }

    private static Fluid extractFluid(ItemStack stack) {
        Item item = stack.getItem();

        if (item instanceof ItemFluidDisplay) {
            return FluidRegistry.getFluid(stack.getItemDamage());
        }

        if (StackInfo.isFluidDisplayItem(stack)) {
            FluidStack fs = StackInfo.getFluid(stack);
            if (fs != null && fs.getFluid() != null) {
                return fs.getFluid();
            }
        }

        if (item instanceof IFluidContainerItem) {
            FluidStack fs = ((IFluidContainerItem) item).getFluid(stack);
            if (fs != null && fs.getFluid() != null) {
                return fs.getFluid();
            }
        }

        FluidStack registered = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (registered != null && registered.getFluid() != null) {
            return registered.getFluid();
        }

        return null;
    }

    private static String getNormalizedFormulaForFluid(Fluid fluid) {
        String cached = NORMALIZED_FORMULA_CACHE.get(fluid);
        if (cached != null) {
            return cached;
        }

        String raw = extractRawFormula(fluid);
        String normalized = normalizeFormula(raw);
        NORMALIZED_FORMULA_CACHE.put(fluid, normalized);
        return normalized;
    }

    private static String extractRawFormula(Fluid fluid) {
        if (fluid instanceof ChemicalFormulaFluid) {
            return ((ChemicalFormulaFluid) fluid).getChemicalFormula();
        }

        IOreMaterial mat = ItemFluidDisplay.getMaterial(fluid);
        if (mat instanceof Materials) {
            return ((Materials) mat).getChemicalFormula();
        }
        if (mat instanceof Werkstoff) {
            return ((Werkstoff) mat).getLocalizedFormulaTooltip();
        }
        if (mat instanceof Material) {
            return ((Material) mat).chemicalFormula;
        }
        return "";
    }

    private static String normalizeFormula(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String stripped = EnumChatFormatting.getTextWithoutFormattingCodes(raw);
        if (stripped == null || stripped.isEmpty()) {
            return "";
        }
        String trimmed = stripped.trim();
        if ("?".equals(trimmed) || "??".equals(trimmed)) {
            return "";
        }
        try {
            trimmed = ChemicalFormulaFilter.normalizeCustomGlyphs(trimmed);
        } catch (Throwable ignored) {
            // Fall through to script digit normalization
        }
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            sb.append(normalizeScriptChar(trimmed.charAt(i)));
        }
        return sb.toString();
    }

    private static char normalizeScriptChar(char c) {
        if (c >= '\u2080' && c <= '\u2089') {
            return (char) ('0' + (c - '\u2080'));
        }
        switch (c) {
            case '\u2070':
                return '0';
            case '\u00B9':
                return '1';
            case '\u00B2':
                return '2';
            case '\u00B3':
                return '3';
            case '\u2074':
                return '4';
            case '\u2075':
                return '5';
            case '\u2076':
                return '6';
            case '\u2077':
                return '7';
            case '\u2078':
                return '8';
            case '\u2079':
                return '9';
            default:
                return c;
        }
    }
}
