package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.PlaceholderWorkAreaJPanel;
import javax.swing.JPanel;
import UserInterface.RecipientHospital.TransplantNurseWorkAreaJPanel;
public class TransplantNurseRole extends Role {

    @Override
    public String getName() { return "Transplant Nurse"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // TODO (Member 2): replace with this role's real work area panel.
        return new TransplantNurseWorkAreaJPanel(container, account, organization, enterprise, system);    }
}
