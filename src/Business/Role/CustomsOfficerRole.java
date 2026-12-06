package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.PlaceholderWorkAreaJPanel;
import javax.swing.JPanel;

public class CustomsOfficerRole extends Role {

    @Override
    public String getName() { return "Customs Officer"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // TODO (Member 3): replace with this role's real work area panel.
       return new UserInterface.Logistics.CustomsOfficerWorkAreaJPanel(container, account, organization, enterprise, system);
    }
}
