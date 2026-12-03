package Business.Organization;

import Business.Enterprise.Enterprise;
import java.util.ArrayList;

/** The departments inside one enterprise. Only types that enterprise supports can be created. */
public class OrganizationDirectory {

    private final ArrayList<Organization> organizations = new ArrayList<>();
    private final Enterprise owner;

    public OrganizationDirectory(Enterprise owner) {
        this.owner = owner;
    }

    public Organization createOrganization(OrganizationType type) {
        if (!owner.getSupportedOrganizationTypes().contains(type)) {
            throw new IllegalArgumentException(owner.getName() + " cannot have a " + type + " organization.");
        }
        if (findByType(type) != null) {
            throw new IllegalArgumentException(owner.getName() + " already has a " + type + " organization.");
        }
        Organization org;
        switch (type) {
            case DONOR_MANAGEMENT:  org = new DonorManagementOrganization(); break;
            case DONOR_LAB:         org = new DonorLabOrganization(); break;
            case TRANSPLANT_UNIT:   org = new TransplantUnitOrganization(); break;
            case PATIENT_CARE:      org = new PatientCareOrganization(); break;
            case TRANSPORT:         org = new TransportOrganization(); break;
            case CUSTOMS_CLEARANCE: org = new CustomsClearanceOrganization(); break;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
        org.setEnterprise(owner);
        organizations.add(org);
        return org;
    }

    public boolean removeOrganization(Organization org) { return organizations.remove(org); }

    public Organization findByType(OrganizationType type) {
        for (Organization o : organizations) {
            if (o instanceof TypedOrganization && ((TypedOrganization) o).getType() == type) return o;
        }
        return null;
    }

    public ArrayList<Organization> getOrganizations() { return organizations; }
}
