package gtnh_additional_crafts;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gtnh_additional_crafts.client.FluidTooltipHandler;
import gtnh_additional_crafts.client.config.ConfigGuiEventHandler;
import gtnh_additional_crafts.client.config.ConfigHotkeyHandler;
import gtnh_additional_crafts.client.config.OpenConfigClientCommand;
import gtnh_additional_crafts.client.keybind.BottomlessPouchHotkeyHandler;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    private ConfigHotkeyHandler configHotkeyHandler;
    private BottomlessPouchHotkeyHandler bottomlessPouchHotkeyHandler;

    // Override CommonProxy methods here, if you want a different behaviour on the client (e.g. registering renders).
    // Don't forget to call the super methods as well.
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ConfigHotkeyHandler.registerKeyBinding();
        BottomlessPouchHotkeyHandler.registerKeyBinding();
        configHotkeyHandler = new ConfigHotkeyHandler();
        bottomlessPouchHotkeyHandler = new BottomlessPouchHotkeyHandler();
        FMLCommonHandler.instance()
            .bus()
            .register(new ConfigGuiEventHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(configHotkeyHandler);
        FMLCommonHandler.instance()
            .bus()
            .register(bottomlessPouchHotkeyHandler);
        MinecraftForge.EVENT_BUS.register(new FluidTooltipHandler());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientCommandHandler.instance.registerCommand(new OpenConfigClientCommand());
    }

    @Override
    public void postInit(cpw.mods.fml.common.event.FMLPostInitializationEvent event) {
        super.postInit(event);
        if (cpw.mods.fml.common.Loader.isModLoaded("NotEnoughItems")) {
            gtnh_additional_crafts.client.nei.NEIModConfig.init();
        }
    }

}
