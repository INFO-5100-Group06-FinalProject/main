package Business;

import Business.Employee.Employee;
import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseType;
import Business.Enterprise.LogisticsEnterprise;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.BloodType;
import Business.Medical.OrganType;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.Role.*;

/**
 * Builds the skeleton ecosystem: 1 network, 3 enterprises, 6 organizations
 * and one login per role. Member 3 extends this with Faker data later.
 *
 * Every demo password is "Organ#2026" (meets the strong-password rule).
 */
public class ConfigureASystem {

    public static final String DEMO_PASSWORD = "Organ#2026";

    public static EcoSystem configure() {
        EcoSystem system = EcoSystem.getInstance();

        // System admin lives at the top level
        Employee sysEmp = system.getEmployeeDirectory().createEmployee("System Admin", "sysadmin@organnet.org");
        system.getUserAccountDirectory().createUserAccount("sysadmin", DEMO_PASSWORD, sysEmp, new SystemAdminRole());

        Network network = system.createAndAddNetwork("North American Organ Exchange");

        // Enterprise 1: Donor Hospital (Canada)
        DonorHospitalEnterprise donor = (DonorHospitalEnterprise) network.getEnterpriseDirectory()
                .createAndAddEnterprise("Toronto Donor Hospital", EnterpriseType.DONOR_HOSPITAL, "Canada");
        addAdmin(donor, "donoradmin", "Dana Admin", "donoradmin@donorhospital.ca");
        Organization donorMgmt = donor.getOrganizationDirectory().createOrganization(OrganizationType.DONOR_MANAGEMENT);
        Organization donorLab = donor.getOrganizationDirectory().createOrganization(OrganizationType.DONOR_LAB);
        addUser(donorMgmt, "dcoord", "Dina Coordinator", "dcoord@donorhospital.ca", new DonorCoordinatorRole());
        addUser(donorMgmt, "psurgeon", "Paul Surgeon", "psurgeon@donorhospital.ca", new ProcurementSurgeonRole());
        addUser(donorLab, "labtech", "Lena Tech", "labtech@donorhospital.ca", new LabTechnicianRole());
        donor.registerDonor("Alex Martin", 34, BloodType.O_NEG);

        // Enterprise 2: Recipient Hospital (United States)
        RecipientHospitalEnterprise recipient = (RecipientHospitalEnterprise) network.getEnterpriseDirectory()
                .createAndAddEnterprise("Boston Transplant Hospital", EnterpriseType.RECIPIENT_HOSPITAL, "United States");
        addAdmin(recipient, "recipadmin", "Rita Admin", "recipadmin@transplanthospital.org");
        Organization transplant = recipient.getOrganizationDirectory().createOrganization(OrganizationType.TRANSPLANT_UNIT);
        Organization patientCare = recipient.getOrganizationDirectory().createOrganization(OrganizationType.PATIENT_CARE);
        addUser(transplant, "tsurgeon", "Tom Surgeon", "tsurgeon@transplanthospital.org", new TransplantSurgeonRole());
        addUser(transplant, "rcoord", "Rosa Coordinator", "rcoord@transplanthospital.org", new RecipientCoordinatorRole());
        addUser(patientCare, "tnurse", "Nina Nurse", "tnurse@transplanthospital.org", new TransplantNurseRole());
        recipient.addToWaitlist("Jordan Lee", 52, BloodType.A_POS, OrganType.KIDNEY, 4);
        recipient.addToWaitlist("Sam Patel", 41, BloodType.B_NEG, OrganType.KIDNEY, 2);
        recipient.addToWaitlist("Chris Wong", 60, BloodType.AB_POS, OrganType.LIVER, 5);

        // Enterprise 3: Logistics Carrier (cross-border)
        LogisticsEnterprise logistics = (LogisticsEnterprise) network.getEnterpriseDirectory()
                .createAndAddEnterprise("BorderLink Medical Courier", EnterpriseType.LOGISTICS, "Canada / United States");
        addAdmin(logistics, "logadmin", "Leo Admin", "logadmin@borderlink.com");
        Organization transport = logistics.getOrganizationDirectory().createOrganization(OrganizationType.TRANSPORT);
        Organization customs = logistics.getOrganizationDirectory().createOrganization(OrganizationType.CUSTOMS_CLEARANCE);
        addUser(transport, "courier", "Cody Courier", "courier@borderlink.com", new CourierRole());
        addUser(customs, "customs", "Cara Customs", "customs@borderlink.com", new CustomsOfficerRole());

        return system;
    }

    private static void addAdmin(Enterprise e, String username, String name, String email) {
        addUser(e, username, name, email, new EnterpriseAdminRole());
    }

    private static void addUser(Organization org, String username, String name, String email, Role role) {
        if (!org.getSupportedRoles().contains(role)) {
            throw new IllegalArgumentException(role + " is not allowed in " + org);
        }
        Employee emp = org.getEmployeeDirectory().createEmployee(name, email);
        org.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, emp, role);
    }
}
