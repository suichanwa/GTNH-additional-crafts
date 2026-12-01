package gtnh_additional_crafts.client.nei;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import codechicken.nei.SearchField;
import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.api.ItemFilter;
import codechicken.nei.event.NEIRegisterHandlerInfosEvent;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.HandlerInfo;
import codechicken.nei.recipe.StackInfo;
import codechicken.nei.search.ModNameFilter;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gtnh_additional_crafts.MyMod;
import gtnh_additional_crafts.Tags;
import gtnh_additional_crafts.fluid.ModFluids;
import gtnh_additional_crafts.item.ModItems;
import gtnh_additional_crafts.machine.ModMachines;

@SideOnly(Side.CLIENT)
public class NEIModConfig implements IConfigureNEI {

    private static final String MOD_DISPLAY_NAME = "GTNH Additional Crafts";
    private static final Set<String> MOD_FLUID_NAMES = new HashSet<String>(
        Arrays.asList(
            "bio_tar",
            "cryonitrox_oxidizer",
            "carbonyl_sulfide",
            "calcium_cyanamide",
            "calcium_hypochlorite"));

    private static boolean isInitialized = false;
    private static boolean isModItemsRegistered = false;

    public static synchronized void init() {
        if (isInitialized) {
            return;
        }
        isInitialized = true;
        try {
            new NEILiquidBoilerHandler().register();
            registerHandlerInfoDirect();
            MinecraftForge.EVENT_BUS.register(new NEIModConfig());
            MyMod.logInfo("Registered NEI Liquid Boiler handler successfully.");
        } catch (Throwable t) {
            MyMod.logInfo("Failed to register NEI Liquid Boiler handler: " + t.getMessage());
        }
    }

    private static synchronized void registerModItemsAndSearch() {
        if (isModItemsRegistered) {
            return;
        }
        isModItemsRegistered = true;

        try {
            hideFluidBlock(ModFluids.bioTarBlock);
            hideFluidBlock(ModFluids.cryonitroxOxidizerBlock);
            hideFluidBlock(ModFluids.carbonylSulfideBlock);
            hideFluidBlock(ModFluids.calciumCyanamideBlock);
            hideFluidBlock(ModFluids.calciumHypochloriteBlock);

            ItemFilter modFilter = NEIModConfig::isModItemStack;
            API.addSubset("Mod." + MOD_DISPLAY_NAME, modFilter);
            API.addSubset("Mod." + MyMod.MODID, modFilter);

            API.addSearchProvider(
                new SearchField.SearchParserProvider(
                    '@',
                    "modName",
                    EnumChatFormatting.LIGHT_PURPLE,
                    NEIModConfig::createModNameFilter));

            API.addSearchProvider(new FluidFormulaSearchProvider());

            MyMod.logInfo(
                "Registered NEI mod subset, @mod search, and fluid chemical formula search integration for "
                    + MOD_DISPLAY_NAME
                    + ".");
        } catch (Throwable t) {
            MyMod.logInfo("Failed to register NEI mod items/search integration: " + t.getMessage());
        }
    }

    private static void hideFluidBlock(Block block) {
        if (block != null) {
            API.hideItem(new ItemStack(block));
        }
    }

    private static ItemFilter createModNameFilter(Pattern pattern) {
        ItemFilter baseFilter = new ModNameFilter(pattern);
        if (pattern == null) {
            return baseFilter;
        }
        boolean matchesThisMod = pattern.matcher(MyMod.MODID)
            .find()
            || pattern.matcher(MOD_DISPLAY_NAME)
                .find();
        if (!matchesThisMod) {
            return baseFilter;
        }
        return stack -> baseFilter.matches(stack) || isModItemStack(stack);
    }

    public static boolean isModItemStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }

        Item item = stack.getItem();

        if (item == ModItems.SODIUM_BATTERY_X16_IV) {
            return true;
        }

        if (matchesMachineStack(stack, ModMachines.getSmallLiquidBoiler(1L))
            || matchesMachineStack(stack, ModMachines.getLargeLiquidBoiler(1L))) {
            return true;
        }

        if (StackInfo.isFluidDisplayItem(stack)) {
            FluidStack fluidStack = StackInfo.getFluid(stack);
            if (fluidStack != null && isModFluid(fluidStack.getFluid())) {
                return true;
            }
        }

        return false;
    }

    private static boolean matchesMachineStack(ItemStack candidate, ItemStack target) {
        return target != null && candidate.getItem() == target.getItem()
            && candidate.getItemDamage() == target.getItemDamage();
    }

    private static boolean isModFluid(Fluid fluid) {
        if (fluid == null) {
            return false;
        }
        if (fluid == ModFluids.bioTar || fluid == ModFluids.cryonitroxOxidizer
            || fluid == ModFluids.carbonylSulfide
            || fluid == ModFluids.calciumCyanamide
            || fluid == ModFluids.calciumHypochlorite) {
            return true;
        }
        String name = fluid.getName();
        return name != null && MOD_FLUID_NAMES.contains(name);
    }

    private static void registerHandlerInfoDirect() {
        try {
            HandlerInfo infoOverlay = new HandlerInfo.Builder("liquid_boiler_fuels", MOD_DISPLAY_NAME, MyMod.MODID)
                .setDisplayStack(ModMachines.getSmallLiquidBoiler(1L))
                .setWidth(166)
                .setHeight(130)
                .setMaxRecipesPerPage(1)
                .setShowOverlayButton(false)
                .setShowFavoritesButton(true)
                .build();

            HandlerInfo infoClass = new HandlerInfo.Builder(
                NEILiquidBoilerHandler.class,
                MOD_DISPLAY_NAME,
                MyMod.MODID).setDisplayStack(ModMachines.getSmallLiquidBoiler(1L))
                    .setWidth(166)
                    .setHeight(130)
                    .setMaxRecipesPerPage(1)
                    .setShowOverlayButton(false)
                    .setShowFavoritesButton(true)
                    .build();

            GuiRecipeTab.handlerMap.put("liquid_boiler_fuels", infoOverlay);
            GuiRecipeTab.handlerMap.put("Liquid Boiler Fuels", infoOverlay);
            GuiRecipeTab.handlerMap.put(NEILiquidBoilerHandler.class.getName(), infoClass);
        } catch (Throwable t) {
            MyMod.logInfo("Failed to directly register HandlerInfo: " + t.getMessage());
        }
    }

    @SubscribeEvent
    public void onRegisterHandlerInfos(NEIRegisterHandlerInfosEvent event) {
        try {
            HandlerInfo infoOverlay = new HandlerInfo.Builder("liquid_boiler_fuels", MOD_DISPLAY_NAME, MyMod.MODID)
                .setDisplayStack(ModMachines.getSmallLiquidBoiler(1L))
                .setWidth(166)
                .setHeight(130)
                .setMaxRecipesPerPage(1)
                .setShowOverlayButton(false)
                .setShowFavoritesButton(true)
                .build();

            HandlerInfo infoClass = new HandlerInfo.Builder(
                NEILiquidBoilerHandler.class,
                MOD_DISPLAY_NAME,
                MyMod.MODID).setDisplayStack(ModMachines.getSmallLiquidBoiler(1L))
                    .setWidth(166)
                    .setHeight(130)
                    .setMaxRecipesPerPage(1)
                    .setShowOverlayButton(false)
                    .setShowFavoritesButton(true)
                    .build();

            event.registerHandlerInfo(infoOverlay);
            event.registerHandlerInfo(infoClass);
            GuiRecipeTab.handlerMap.put("Liquid Boiler Fuels", infoOverlay);
        } catch (Throwable t) {
            MyMod.logInfo("Failed to register NEIRegisterHandlerInfosEvent: " + t.getMessage());
        }
    }

    @Override
    public void loadConfig() {
        init();
        registerModItemsAndSearch();
    }

    @Override
    public String getName() {
        return "GTNH Additional Crafts NEI";
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
