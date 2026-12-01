package gtnh_additional_crafts.fluid;

public class CalciumCyanamideFluid extends ChemicalFormulaFluid {

    private static final int CALCIUM_CYANAMIDE_COLOR = 0x4A4A42;
    public static final String CHEMICAL_FORMULA = "CaCN\u2082";

    public CalciumCyanamideFluid() {
        super("calcium_cyanamide", "Calcium Cyanamide", CALCIUM_CYANAMIDE_COLOR, CHEMICAL_FORMULA, false);
        setDensity(1900);
        setTemperature(320);
        setViscosity(2000);
    }
}
