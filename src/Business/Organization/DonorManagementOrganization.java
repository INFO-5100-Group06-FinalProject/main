package Business.Organization;

import Business.Role.DonorCoordinatorRole;
import Business.Role.ProcurementSurgeonRole;
import Business.Role.Role;
import java.util.ArrayList;

public class DonorManagementOrganization extends TypedOrganization {

    public DonorManagementOrganization() {
        super(OrganizationType.DONOR_MANAGEMENT);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new DonorCoordinatorRole());
        roles.add(new ProcurementSurgeonRole());
        return roles;
    }
}
