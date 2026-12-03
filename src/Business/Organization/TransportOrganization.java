package Business.Organization;

import Business.Role.CourierRole;
import Business.Role.Role;
import java.util.ArrayList;

public class TransportOrganization extends TypedOrganization {

    public TransportOrganization() {
        super(OrganizationType.TRANSPORT);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new CourierRole());
        return roles;
    }
}
