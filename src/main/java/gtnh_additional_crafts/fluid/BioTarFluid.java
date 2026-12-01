package gtnh_additional_crafts.fluid;

public class BioTarFluid extends ChemicalFormulaFluid {

    private static final int BIO_TAR_COLOR = 0x4A2E1A;
    public static final String CHEMICAL_FORMULA = "C?H?O?";

    public BioTarFluid() {
        super("bio_tar", "Crude Bio-tar", BIO_TAR_COLOR, CHEMICAL_FORMULA, false);
        setDensity(1250);
        setTemperature(330);
        setViscosity(2400);
    }
}
