package Business.Organization;

import Business.Role.TransplantNurseRole;
import Business.Role.Role;
import java.util.ArrayList;

public class PatientCareOrganization extends TypedOrganization {

    public PatientCareOrganization() {
        super(OrganizationType.PATIENT_CARE);
    }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new TransplantNurseRole());
        return roles;
    }
}
