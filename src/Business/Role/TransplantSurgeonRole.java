package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.RecipientHospital.TransplantSurgeonWorkAreaJPanel;
import javax.swing.JPanel;

public class TransplantSurgeonRole extends Role {

    @Override
    public String getName() { return "Transplant Surgeon"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // TODO (Member 2): replace with this role's real work area panel.
        return new TransplantSurgeonWorkAreaJPanel(container, account, organization, enterprise, system);
    }
}
