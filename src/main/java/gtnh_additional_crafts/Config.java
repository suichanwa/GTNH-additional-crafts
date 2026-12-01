package gtnh_additional_crafts;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    public static final String CATEGORY_BOILERS = "boilers";
    public static final String CATEGORY_LCE = "large_combustion_engine";
    public static final String CATEGORY_LSB = "large_semifluid_burner";
    public static final String CATEGORY_MT = "molecular_transformer";

    // --- Liquid Boilers ---
    public static int smallLiquidBoilerId = 31810;
    public static int largeLiquidBoilerId = 31811;

    // --- Large & Extreme Combustion Engine ---
    public static int lceDefaultMaxEfficiency = 10000;
    public static int lceOxygenBoostedMaxEfficiency = 30000;
    public static int lceDinitrogenTetroxideBoostedMaxEfficiency = 40000;
    public static int lceCryonitroxBoostedMaxEfficiency = 60000;
    public static int lceOverclockNominalOutput = 5120;
    public static int lceOverclockEfficiencyNumerator = 4;
    public static int lceOverclockEfficiencyDenominator = 5;
    public static int lceDinitrogenTetroxideConsumptionPerTick = 1;
    public static int lceCryonitroxConsumptionPerTick = 2;

    // --- Large Semifluid Burner ---
    public static int lsbDefaultMaxEfficiency = 10000;
    public static int lsbOxygenBoostedMaxEfficiency = 15000;
    public static int lsbBaseNominalOutput = 2048;
    public static int lsbBoostedNominalOutput = 4096;
    public static int lsbTitaniumOutputNumerator = 3;
    public static int lsbTitaniumOutputDenominator = 2;
    public static int lsbPerformanceOutputNumerator = 2;
    public static int lsbPerformanceOutputDenominator = 1;
    public static int lsbPerformanceEfficiencyNumerator = 4;
    public static int lsbPerformanceEfficiencyDenominator = 5;
    public static int lsbBaseLubricantPerCycle = 1;
    public static int lsbBoostedLubricantPerCycle = 2;
    public static int lsbBaseOxygenConsumptionPerTick = 4;
    public static int lsbPerformanceLubricantNumerator = 2;
    public static int lsbPerformanceLubricantDenominator = 1;
    public static int lsbPerformanceOxygenNumerator = 2;
    public static int lsbPerformanceOxygenDenominator = 1;

    // --- Industrial Molecular Transformer ---
    public static boolean mtAllowMultipleEnergyHatches = true;

    private static Configuration configuration;
    private static File configurationFile;

    public static synchronized void synchronizeConfiguration(File configFile) {
        File previousFile = configurationFile;
        configurationFile = configFile;
        if (configuration == null || previousFile == null || !previousFile.equals(configFile)) {
            configuration = new Configuration(configFile);
        }
        configuration.load();
        loadValues();
        saveIfChanged();
    }

    public static synchronized Configuration getConfiguration() {
        return configuration;
    }

    public static synchronized void onConfigGuiChanged() {
        if (configuration == null) {
            return;
        }
        loadValues();
        saveIfChanged();
    }

    private static void loadValues() {
        loadBoilerConfig();
        loadLargeCombustionEngineConfig();
        loadLargeSemifluidBurnerConfig();
        loadMolecularTransformerConfig();
    }

    private static void loadBoilerConfig() {
        configuration.setCategoryComment(
            CATEGORY_BOILERS,
            "MetaTileEntity IDs for the custom Bronze and Steel Liquid Boilers.");

        smallLiquidBoilerId = getPositiveInt(
            CATEGORY_BOILERS,
            "smallLiquidBoilerId",
            smallLiquidBoilerId,
            32767,
            "MetaTileEntity ID for Small Liquid Boiler (Bronze).");
        largeLiquidBoilerId = getPositiveInt(
            CATEGORY_BOILERS,
            "largeLiquidBoilerId",
            largeLiquidBoilerId,
            32767,
            "MetaTileEntity ID for High Pressure Liquid Boiler (Steel).");
    }

    private static void loadLargeCombustionEngineConfig() {
        configuration.setCategoryComment(
            CATEGORY_LCE,
            "Oxidizer boost efficiencies, consumption rates, and overclock scaling for patched LCE (and ECE Cryonitrox boost).");

        lceDefaultMaxEfficiency = getPositiveInt(
            CATEGORY_LCE,
            "defaultMaxEfficiency",
            lceDefaultMaxEfficiency,
            "LCE max efficiency without boost. 10000 = 100%.");
        lceOxygenBoostedMaxEfficiency = getPositiveInt(
            CATEGORY_LCE,
            "oxygenBoostedMaxEfficiency",
            lceOxygenBoostedMaxEfficiency,
            "LCE max efficiency with Oxygen boost. 30000 = 300%.");
        lceDinitrogenTetroxideBoostedMaxEfficiency = getPositiveInt(
            CATEGORY_LCE,
            "dinitrogenTetroxideBoostedMaxEfficiency",
            lceDinitrogenTetroxideBoostedMaxEfficiency,
            "LCE max efficiency with Dinitrogen Tetroxide boost. 40000 = 400%.");
        lceCryonitroxBoostedMaxEfficiency = getPositiveInt(
            CATEGORY_LCE,
            "cryonitroxBoostedMaxEfficiency",
            lceCryonitroxBoostedMaxEfficiency,
            "LCE/ECE max efficiency with Cryonitrox boost. 60000 = 600%.");
        lceOverclockNominalOutput = getPositiveInt(
            CATEGORY_LCE,
            "overclockNominalOutput",
            lceOverclockNominalOutput,
            "LCE nominal EU/t in overclock mode.");
        lceOverclockEfficiencyNumerator = configuration.getInt(
            "overclockEfficiencyNumerator",
            CATEGORY_LCE,
            lceOverclockEfficiencyNumerator,
            0,
            Integer.MAX_VALUE,
            "Overclock fuel-efficiency penalty numerator.");
        lceOverclockEfficiencyDenominator = getPositiveInt(
            CATEGORY_LCE,
            "overclockEfficiencyDenominator",
            lceOverclockEfficiencyDenominator,
            "Overclock fuel-efficiency penalty denominator.");
        lceDinitrogenTetroxideConsumptionPerTick = getPositiveInt(
            CATEGORY_LCE,
            "dinitrogenTetroxideConsumptionPerTick",
            lceDinitrogenTetroxideConsumptionPerTick,
            "Dinitrogen Tetroxide consumption in mB/t. 1 mB/t = 20 L/s.");
        lceCryonitroxConsumptionPerTick = getPositiveInt(
            CATEGORY_LCE,
            "cryonitroxConsumptionPerTick",
            lceCryonitroxConsumptionPerTick,
            "Cryonitrox consumption in mB/t. 2 mB/t = 40 L/s.");
    }

    private static void loadLargeSemifluidBurnerConfig() {
        configuration.setCategoryComment(
            CATEGORY_LSB,
            "Output, efficiency, gearbox tier, performance mode, and consumable settings for the patched Large Semifluid Burner.");

        lsbDefaultMaxEfficiency = getPositiveInt(
            CATEGORY_LSB,
            "defaultMaxEfficiency",
            lsbDefaultMaxEfficiency,
            "LSB max efficiency without oxygen boost. 10000 = 100%.");
        lsbOxygenBoostedMaxEfficiency = getPositiveInt(
            CATEGORY_LSB,
            "oxygenBoostedMaxEfficiency",
            lsbOxygenBoostedMaxEfficiency,
            "LSB max efficiency with oxygen boost. 15000 = 150%.");
        lsbBaseNominalOutput = getPositiveInt(
            CATEGORY_LSB,
            "baseNominalOutput",
            lsbBaseNominalOutput,
            "LSB nominal EU/t before efficiency without oxygen boost.");
        lsbBoostedNominalOutput = getPositiveInt(
            CATEGORY_LSB,
            "boostedNominalOutput",
            lsbBoostedNominalOutput,
            "LSB nominal EU/t before efficiency with oxygen boost.");
        lsbTitaniumOutputNumerator = getPositiveInt(
            CATEGORY_LSB,
            "titaniumOutputNumerator",
            lsbTitaniumOutputNumerator,
            "Titanium gearbox nominal-output multiplier numerator.");
        lsbTitaniumOutputDenominator = getPositiveInt(
            CATEGORY_LSB,
            "titaniumOutputDenominator",
            lsbTitaniumOutputDenominator,
            "Titanium gearbox nominal-output multiplier denominator.");
        lsbPerformanceOutputNumerator = getPositiveInt(
            CATEGORY_LSB,
            "performanceOutputNumerator",
            lsbPerformanceOutputNumerator,
            "Performance mode nominal-output multiplier numerator.");
        lsbPerformanceOutputDenominator = getPositiveInt(
            CATEGORY_LSB,
            "performanceOutputDenominator",
            lsbPerformanceOutputDenominator,
            "Performance mode nominal-output multiplier denominator.");
        lsbPerformanceEfficiencyNumerator = configuration.getInt(
            "performanceEfficiencyNumerator",
            CATEGORY_LSB,
            lsbPerformanceEfficiencyNumerator,
            0,
            Integer.MAX_VALUE,
            "Performance mode efficiency multiplier numerator.");
        lsbPerformanceEfficiencyDenominator = getPositiveInt(
            CATEGORY_LSB,
            "performanceEfficiencyDenominator",
            lsbPerformanceEfficiencyDenominator,
            "Performance mode efficiency multiplier denominator.");
        lsbBaseLubricantPerCycle = getPositiveInt(
            CATEGORY_LSB,
            "baseLubricantPerCycle",
            lsbBaseLubricantPerCycle,
            "LSB lubricant use every 72 ticks without oxygen boost.");
        lsbBoostedLubricantPerCycle = getPositiveInt(
            CATEGORY_LSB,
            "boostedLubricantPerCycle",
            lsbBoostedLubricantPerCycle,
            "LSB lubricant use every 72 ticks with oxygen boost.");
        lsbBaseOxygenConsumptionPerTick = getPositiveInt(
            CATEGORY_LSB,
            "baseOxygenConsumptionPerTick",
            lsbBaseOxygenConsumptionPerTick,
            "LSB oxygen boost consumption in mB/t.");
        lsbPerformanceLubricantNumerator = getPositiveInt(
            CATEGORY_LSB,
            "performanceLubricantNumerator",
            lsbPerformanceLubricantNumerator,
            "Performance mode lubricant multiplier numerator.");
        lsbPerformanceLubricantDenominator = getPositiveInt(
            CATEGORY_LSB,
            "performanceLubricantDenominator",
            lsbPerformanceLubricantDenominator,
            "Performance mode lubricant multiplier denominator.");
        lsbPerformanceOxygenNumerator = getPositiveInt(
            CATEGORY_LSB,
            "performanceOxygenNumerator",
            lsbPerformanceOxygenNumerator,
            "Performance mode oxygen multiplier numerator.");
        lsbPerformanceOxygenDenominator = getPositiveInt(
            CATEGORY_LSB,
            "performanceOxygenDenominator",
            lsbPerformanceOxygenDenominator,
            "Performance mode oxygen multiplier denominator.");
    }

    private static void loadMolecularTransformerConfig() {
        configuration.setCategoryComment(
            CATEGORY_MT,
            "Legacy compatibility option for the Industrial Molecular Transformer (native in GTNH 2.9+).");

        mtAllowMultipleEnergyHatches = configuration.getBoolean(
            "allowMultipleEnergyHatches",
            CATEGORY_MT,
            mtAllowMultipleEnergyHatches,
            "Allows the Industrial Molecular Transformer to accept/work with multiple energy hatches. "
                + "Set to false to keep vanilla single-energy-hatch behavior. Requires game restart.");
    }

    private static int getPositiveInt(String category, String name, int defaultValue, String comment) {
        return getPositiveInt(category, name, defaultValue, Integer.MAX_VALUE, comment);
    }

    private static int getPositiveInt(String category, String name, int defaultValue, int maxValue, String comment) {
        return configuration.getInt(name, category, defaultValue, 1, maxValue, comment);
    }

    private static void saveIfChanged() {
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
