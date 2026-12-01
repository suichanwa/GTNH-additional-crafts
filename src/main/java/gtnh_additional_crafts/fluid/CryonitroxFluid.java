package gtnh_additional_crafts.fluid;

public class CryonitroxFluid extends ChemicalFormulaFluid {

    private static final int CRYONITROX_COLOR = 0x86D8FF;
    public static final String CHEMICAL_FORMULA = "(N\u2082)(O\u2082)";

    public CryonitroxFluid() {
        super("cryonitrox_oxidizer", "Cryonitrox Oxidizer", CRYONITROX_COLOR, CHEMICAL_FORMULA, false);
        setDensity(900);
        setTemperature(85);
        setViscosity(650);
    }
}
