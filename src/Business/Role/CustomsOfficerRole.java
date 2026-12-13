package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.Logistics.CustomsOfficerWorkAreaFormJPanel;
import javax.swing.JPanel;

public class CustomsOfficerRole extends Role {

    @Override
    public String getName() { return "Customs Officer"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        return new CustomsOfficerWorkAreaFormJPanel(container, account, organization, enterprise, system);
    }
}