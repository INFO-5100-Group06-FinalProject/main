package Business.Organization;

import Business.Role.CustomsOfficerRole;
import Business.Role.Role;
import java.util.ArrayList;

public class CustomsClearanceOrganization extends TypedOrganization {

    public CustomsClearanceOrganization() {
        super(OrganizationType.CUSTOMS_CLEARANCE);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new CustomsOfficerRole());
        return roles;
    }
}
