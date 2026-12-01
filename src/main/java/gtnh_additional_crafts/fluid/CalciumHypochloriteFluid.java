package gtnh_additional_crafts.fluid;

public class CalciumHypochloriteFluid extends ChemicalFormulaFluid {

    private static final int CALCIUM_HYPOCHLORITE_COLOR = 0xE8F0DC;
    public static final String CHEMICAL_FORMULA = "Ca(ClO)\u2082";

    public CalciumHypochloriteFluid() {
        super("calcium_hypochlorite", "Calcium Hypochlorite", CALCIUM_HYPOCHLORITE_COLOR, CHEMICAL_FORMULA, false);
        setDensity(1350);
        setTemperature(300);
        setViscosity(1100);
    }
}
