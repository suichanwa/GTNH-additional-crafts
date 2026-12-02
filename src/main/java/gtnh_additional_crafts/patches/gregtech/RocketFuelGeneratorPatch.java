package gtnh_additional_crafts.patches.gregtech;

import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.metatileentity.implementations.MTETieredMachineBlock;
import gtPlusPlus.xmod.gregtech.common.tileentities.generators.MTERocketFuelGenerator;
import gtnh_additional_crafts.MyMod;

public final class RocketFuelGeneratorPatch {

    private static boolean patchScheduled = false;
    private static boolean patchApplied = false;

    private RocketFuelGeneratorPatch() {}

    public static void schedule() {
        if (patchApplied) {
            return;
        }
        if (!patchScheduled) {
            patchScheduled = true;
        }

        if (GregTechAPI.sLoadFinished) {
            apply();
            return;
        }

        GregTechAPI.sAfterGTLoad.add(RocketFuelGeneratorPatch::apply);
        MyMod.logInfo("Scheduled Rocket Fuel Generator patch for GT after-load phase.");
    }

    private static void apply() {
        if (patchApplied) {
            return;
        }

        int patchedCount = 0;
        for (int i = 0; i < GregTechAPI.METATILEENTITIES.length; i++) {
            IMetaTileEntity existing = GregTechAPI.METATILEENTITIES[i];
            if (existing == null) {
                continue;
            }
            if (existing instanceof PatchedMTERocketFuelGenerator) {
                continue;
            }
            if (!(existing instanceof MTERocketFuelGenerator)) {
                continue;
            }

            String metaName = existing.getMetaName();
            String localName = existing.getLocalName();
            int tier = resolveTier(existing);
            if (tier < 0) {
                MyMod.logInfo("Skipped Rocket Fuel Generator patch at MetaTileEntity " + i + ": tier unavailable.");
                continue;
            }

            GregTechAPI.METATILEENTITIES[i] = null;
            try {
                new PatchedMTERocketFuelGenerator(i, metaName, localName, tier);
                patchedCount++;
                MyMod.logInfo("Patched Rocket Fuel Generator MetaTileEntity " + i + " with overclock toggle.");
            } catch (RuntimeException e) {
                GregTechAPI.METATILEENTITIES[i] = existing;
                throw e;
            }
        }

        if (patchedCount == 0) {
            MyMod.logInfo("Skipped Rocket Fuel Generator patch: MTERocketFuelGenerator not found.");
            return;
        }

        patchApplied = true;
        MyMod.logInfo("Applied Rocket Fuel Generator patch to " + patchedCount + " MetaTileEntity instance(s).");
    }

    public static void applyIfNeeded() {
        if (patchApplied) {
            return;
        }
        apply();
    }

    private static int resolveTier(IMetaTileEntity metaTileEntity) {
        if (metaTileEntity == null) {
            return -1;
        }
        if (metaTileEntity instanceof MTETieredMachineBlock) {
            return ((MTETieredMachineBlock) metaTileEntity).mTier;
        }
        Class<?> clazz = metaTileEntity.getClass();
        while (clazz != null) {
            try {
                java.lang.reflect.Field tierField = clazz.getDeclaredField("mTier");
                tierField.setAccessible(true);
                return ((Number) tierField.get(metaTileEntity)).intValue();
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            } catch (ReflectiveOperationException | ClassCastException e) {
                return -1;
            }
        }
        return -1;
    }
}
