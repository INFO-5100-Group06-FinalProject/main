package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import UserInterface.DonorHospital.ProcurementSurgeonWorkAreaJPanel;
import Business.Enterprise.DonorHospitalEnterprise;
import javax.swing.JPanel;

public class ProcurementSurgeonRole extends Role {

    @Override
    public String getName() { return "Procurement Surgeon"; }

    @Override
    public JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system) {
        return new ProcurementSurgeonWorkAreaJPanel(container, account,
                (DonorHospitalEnterprise) enterprise);
    }
}
