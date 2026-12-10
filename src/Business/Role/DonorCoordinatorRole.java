package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.DonorHospital.DonorCoordinatorWorkAreaJPanel;
import Business.Enterprise.DonorHospitalEnterprise;
import javax.swing.JPanel;

public class DonorCoordinatorRole extends Role {

    @Override
    public String getName() { return "Donor Coordinator"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // dcoord only exists in a donor hospital so its safe to cast and get the donor list
        return new DonorCoordinatorWorkAreaJPanel(container, account,
                (DonorHospitalEnterprise) enterprise, system);
    }
}
