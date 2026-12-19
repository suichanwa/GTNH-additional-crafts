package gtnh_additional_crafts.patches.kekztech;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gtnh_additional_crafts.MyMod;

import java.lang.reflect.InvocationTargetException;

public final class SOFCHeliumPatch {

    private static final int SOFC_MK1_META_TILE_ID = 13107;

    private static boolean patchScheduled = false;
    private static boolean patchApplied = false;

    private SOFCHeliumPatch() {}

    public static void schedule() {
        if (patchScheduled || patchApplied) {
            return;
        }
        patchScheduled = true;

        if (GregTechAPI.sLoadFinished) {
            apply();
            return;
        }

        GregTechAPI.sAfterGTLoad.add(SOFCHeliumPatch::apply);
        MyMod.logInfo("Scheduled SOFC MK1 helium patch for GT after-load phase.");
    }

    private static void apply() {
        if (patchApplied) {
            return;
        }

        Class<?> mk1Class;
        try {
            mk1Class = Class.forName("gregtech.common.tileentities.machines.multi.MTESOFuelCellMK1");
        } catch (Throwable e) {
            MyMod.logInfo("Skipped SOFC MK1 helium patch: MTESOFuelCellMK1 class not found.");
            return;
        }

        IMetaTileEntity existing = GregTechAPI.METATILEENTITIES[SOFC_MK1_META_TILE_ID];
        if (!mk1Class.isInstance(existing)) {
            MyMod.logInfo(
                "Skipped SOFC MK1 helium patch: MetaTileEntity " + SOFC_MK1_META_TILE_ID + " is not MTESOFuelCellMK1.");
            return;
        }

        String metaName = existing.getMetaName();
        String localName = existing.getLocalName();

        GregTechAPI.METATILEENTITIES[SOFC_MK1_META_TILE_ID] = null;
        try {
            Class<?> patchClass = Class
                .forName("gtnh_additional_crafts.patches.kekztech.PatchedMTESOFuelCellMK1");
            patchClass
                .getConstructor(int.class, String.class, String.class)
                .newInstance(SOFC_MK1_META_TILE_ID, metaName, localName);
            patchApplied = true;
            MyMod.logInfo("Applied SOFC MK1 helium patch to MetaTileEntity " + SOFC_MK1_META_TILE_ID + ".");
        } catch (RuntimeException
                 | InstantiationException
                 | IllegalAccessException
                 | InvocationTargetException
                 | NoSuchMethodException
                 | ClassNotFoundException
                 | NoClassDefFoundError e) {
            GregTechAPI.METATILEENTITIES[SOFC_MK1_META_TILE_ID] = existing;
            MyMod.logInfo(
                "Skipped SOFC MK1 helium patch: patch class could not be loaded (incompatible gregtech version).");
        }
    }
}
