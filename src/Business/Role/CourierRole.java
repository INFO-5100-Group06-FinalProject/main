package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.Logistics.CourierWorkAreaFormJPanel;
import javax.swing.JPanel;

public class CourierRole extends Role {

    @Override
    public String getName() { return "Courier"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        return new CourierWorkAreaFormJPanel(container, account, organization, enterprise, system);
    }
}