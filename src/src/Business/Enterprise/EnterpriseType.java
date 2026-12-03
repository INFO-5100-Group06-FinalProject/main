package Business.Enterprise;

/** The three partner enterprises in the network. */
public enum EnterpriseType {
    DONOR_HOSPITAL("Donor Hospital"),
    RECIPIENT_HOSPITAL("Recipient Hospital"),
    LOGISTICS("Logistics Carrier");

    private final String label;

    EnterpriseType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
