package Business.Organization;

import Business.Role.LabTechnicianRole;
import Business.Role.Role;
import java.util.ArrayList;

public class DonorLabOrganization extends TypedOrganization {

    public DonorLabOrganization() {
        super(OrganizationType.DONOR_LAB);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new LabTechnicianRole());
        return roles;
    }
}
