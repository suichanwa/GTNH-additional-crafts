package gtnh_additional_crafts.fluid;

public class CarbonylSulfideFluid extends ChemicalFormulaFluid {

    private static final int CARBONYL_SULFIDE_COLOR = 0xE6D87A;
    public static final String CHEMICAL_FORMULA = "COS";

    public CarbonylSulfideFluid() {
        super("carbonyl_sulfide", "Carbonyl Sulfide", CARBONYL_SULFIDE_COLOR, CHEMICAL_FORMULA, true);
        setDensity(-1);
        setTemperature(300);
        setViscosity(200);
        setGaseous(true);
    }
}
