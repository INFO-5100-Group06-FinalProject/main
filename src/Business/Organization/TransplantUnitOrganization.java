package Business.Organization;

import Business.Role.TransplantSurgeonRole;
import Business.Role.RecipientCoordinatorRole;
import Business.Role.Role;
import java.util.ArrayList;

public class TransplantUnitOrganization extends TypedOrganization {

    public TransplantUnitOrganization() {
        super(OrganizationType.TRANSPLANT_UNIT);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new TransplantSurgeonRole());
        roles.add(new RecipientCoordinatorRole());
        return roles;
    }
}
