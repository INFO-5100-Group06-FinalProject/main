package Business.Organization;

/** The six departments in our design, two per enterprise. */
public enum OrganizationType {
    DONOR_MANAGEMENT("Donor Management"),
    DONOR_LAB("Donor Lab"),
    TRANSPLANT_UNIT("Transplant Unit"),
    PATIENT_CARE("Patient Care"),
    TRANSPORT("Transport"),
    CUSTOMS_CLEARANCE("Customs Clearance");

    private final String label;

    OrganizationType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
