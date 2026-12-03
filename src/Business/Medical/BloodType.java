package Business.Medical;

/**
 * ABO + Rh blood types, with the donation rule built in.
 * O- can give to anyone; AB+ can receive from anyone.
 */
public enum BloodType {
    O_NEG("O", false), O_POS("O", true),
    A_NEG("A", false), A_POS("A", true),
    B_NEG("B", false), B_POS("B", true),
    AB_NEG("AB", false), AB_POS("AB", true);

    private final String abo;
    private final boolean rhPositive;

    BloodType(String abo, boolean rhPositive) {
        this.abo = abo;
        this.rhPositive = rhPositive;
    }

    public boolean canDonateTo(BloodType recipient) {
        // Rh: a positive donor cannot give to a negative recipient.
        if (this.rhPositive && !recipient.rhPositive) return false;
        // ABO: O gives to all, AB receives from all, otherwise letters must match.
        if (abo.equals("O")) return true;
        if (recipient.abo.equals("AB")) return true;
        return abo.equals(recipient.abo);
    }

    @Override
    public String toString() {
        return abo + (rhPositive ? "+" : "-");
    }
}
