package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.PlaceholderWorkAreaJPanel;
import javax.swing.JPanel;

public class DonorCoordinatorRole extends Role {

    @Override
    public String getName() { return "Donor Coordinator"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // TODO (Member 1): replace with this role's real work area panel.
        return new PlaceholderWorkAreaJPanel(container, account);
    }
}
