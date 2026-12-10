package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.DonorHospital.LabTechnicianWorkAreaJPanel;
import javax.swing.JPanel;

public class LabTechnicianRole extends Role {

    @Override
    public String getName() { return "Lab Technician"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        // the lab tech only needs their own department (the Donor Lab)
        return new LabTechnicianWorkAreaJPanel(container, account, organization);
    }
}
