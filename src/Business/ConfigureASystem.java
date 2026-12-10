package Business;

import Business.Employee.Employee;
import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseType;
import Business.Enterprise.LogisticsEnterprise;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Medical.Recipient;
import Business.Medical.OrganType;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.Role.*;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.TransportRequest;
import com.github.javafaker.Faker;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Builds the ecosystem with 1 network, 3 enterprises, 6 organizations,
 * fixed demo accounts (password: "Organ#2026"), Faker-generated staff,
 * and pre-populated logistics/customs/delivery requests.
 */
public class ConfigureASystem {

    public static final String DEMO_PASSWORD = "Organ#2026";
    private static final long FAKER_SEED = 5100L;

    public static EcoSystem configure() {
        EcoSystem system = EcoSystem.getInstance();
        Faker faker = new Faker(new Random(FAKER_SEED));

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
        UserAccount dcoordAcct = addUser(donorMgmt, "dcoord", "Dina Coordinator", "dcoord@donorhospital.ca", new DonorCoordinatorRole());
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
        UserAccount rcoordAcct = addUser(transplant, "rcoord", "Rosa Coordinator", "rcoord@transplanthospital.org", new RecipientCoordinatorRole());
        addUser(patientCare, "tnurse", "Nina Nurse", "tnurse@transplanthospital.org", new TransplantNurseRole());
        recipient.addToWaitlist("Jordan Lee", 52, BloodType.A_POS, OrganType.KIDNEY, 4);
        recipient.addToWaitlist("Sam Patel", 41, BloodType.B_NEG, OrganType.KIDNEY, 2);
        recipient.addToWaitlist("Chris Wong", 60, BloodType.AB_POS, OrganType.LIVER, 5);

        // Enterprise 3: Logistics Carrier (cross-border)
        LogisticsEnterprise logistics = (LogisticsEnterprise) network.getEnterpriseDirectory()
                .createAndAddEnterprise("BorderLink Medical Courier", EnterpriseType.LOGISTICS, "Canada / United States");
        addAdmin(logistics, "logadmin", "Leo Admin", "logadmin@borderlink.com");
        Organization transportOrg = logistics.getOrganizationDirectory().createOrganization(OrganizationType.TRANSPORT);
        Organization customsOrg = logistics.getOrganizationDirectory().createOrganization(OrganizationType.CUSTOMS_CLEARANCE);
        UserAccount courierAcct = addUser(transportOrg, "courier", "Cody Courier", "courier@borderlink.com", new CourierRole());
        UserAccount customsAcct = addUser(customsOrg, "customs", "Cara Customs", "customs@borderlink.com", new CustomsOfficerRole());

        // Seed additional Faker employees/accounts & donors/waitlist entries
        seedFakerData(system, faker, donor, recipient, transportOrg, customsOrg,
                dcoordAcct, rcoordAcct, courierAcct, customsAcct);

        return system;
    }

    private static void seedFakerData(
            EcoSystem system,
            Faker faker,
            DonorHospitalEnterprise donorEnt,
            RecipientHospitalEnterprise recipientEnt,
            Organization transportOrg,
            Organization customsOrg,
            UserAccount fallbackSender,
            UserAccount recipientSender,
            UserAccount courierAcct,
            UserAccount customsAcct) {

        BloodType[] bloodTypes = BloodType.values();
        OrganType[] organTypes = OrganType.values();

        // Add 2 extra couriers and 2 extra customs officers using Faker
        for (int i = 0; i < 2; i++) {
            String cName = faker.name().fullName();
            String cUser = uniqueUsername(system, "courier" + (i + 2));
            addUser(transportOrg, cUser, cName, faker.internet().emailAddress(), new CourierRole());

            String oName = faker.name().fullName();
            String oUser = uniqueUsername(system, "customs" + (i + 2));
            addUser(customsOrg, oUser, oName, faker.internet().emailAddress(), new CustomsOfficerRole());
        }

        // Add Faker donors and waitlist patients
        for (int i = 0; i < 3; i++) {
            BloodType bt = bloodTypes[i % bloodTypes.length];
            OrganType ot = organTypes[i % organTypes.length];
            donorEnt.registerDonor(faker.name().fullName(), faker.number().numberBetween(22, 62), bt);
            recipientEnt.addToWaitlist(
                    faker.name().fullName(),
                    faker.number().numberBetween(25, 65),
                    bt,
                    ot,
                    faker.number().numberBetween(1, 6)
            );
        }

        List<Donor> donors = donorEnt.getDonors();
        Donor sampleDonor = (donors != null && !donors.isEmpty())
                ? donors.get(0)
                : new Donor(faker.name().fullName(), 38, BloodType.O_NEG);

        // 1. SENT TransportRequest (ready for courier assignment)
        Organ organ1 = acceptedOrgan(OrganType.KIDNEY, sampleDonor, 1, recipientEnt, fallbackSender, recipientSender);
        TransportRequest trSent = new TransportRequest(
                recipientSender, organ1,
                "Toronto General Hospital, ON",
                "Boston Transplant Hospital, MA",
                "Priority cold-chain transfer via Peace Bridge"
        );
        trSent.submitTo(transportOrg);

        // 2. ASSIGNED + Picked Up TransportRequest with a SENT CustomsClearanceRequest
                Organ organ2 = acceptedOrgan(OrganType.LIVER, sampleDonor, 2, recipientEnt, fallbackSender, recipientSender);
        TransportRequest trCustomsPending = new TransportRequest(
                recipientSender, organ2,
                "Sunnybrook Health Sciences, ON",
                "Boston Transplant Hospital, MA",
                "Awaiting customs clearance at border"
        );
        trCustomsPending.submitTo(transportOrg);
        trCustomsPending.assignTo(courierAcct);
        trCustomsPending.startProcessing();
        trCustomsPending.markPickedUp();

        CustomsClearanceRequest ccrSent = new CustomsClearanceRequest(
                courierAcct, trCustomsPending, "Human organ shipment manifest #BL-" + faker.number().digits(5)
        );
        ccrSent.submitTo(customsOrg);

        // 3. COMPLETED end-to-end shipment (Customs Cleared + Delivery Confirmed)
        Organ organ3 = acceptedOrgan(OrganType.HEART, sampleDonor, 1, recipientEnt, fallbackSender, recipientSender);
                TransportRequest trDone = new TransportRequest(
                recipientSender, organ3,
                "Toronto Donor Hub, ON",
                "Boston Transplant Hospital, MA",
                "Expedited cross-border air/ground courier"
        );
        trDone.submitTo(transportOrg);
        trDone.assignTo(courierAcct);
        trDone.startProcessing();
        trDone.markPickedUp();

        CustomsClearanceRequest ccrDone = new CustomsClearanceRequest(
                courierAcct, trDone, "Cleared medical transport"
        );
        ccrDone.submitTo(customsOrg);
        ccrDone.assignTo(customsAcct);
        ccrDone.startProcessing();
        ccrDone.setPermitNumber("CBSA-US-2026-" + faker.number().digits(4));
        ccrDone.complete("Permit verified at border checkpoint");

        DeliveryConfirmationRequest dcrDone = new DeliveryConfirmationRequest(
                courierAcct, trDone, "Optimal - Cold Chain Intact"
        );
        dcrDone.submitTo(recipientSender.getOrganization());
        trDone.complete("Delivered to Boston Transplant Hospital");

        // 4. REJECTED CustomsClearanceRequest example
                Organ organ4 = acceptedOrgan(OrganType.LUNG, sampleDonor, 2, recipientEnt, fallbackSender, recipientSender);
        TransportRequest trRejected = new TransportRequest(
                recipientSender, organ4,
                "Hamilton Medical Center, ON",
                "Boston Transplant Hospital, MA",
                "Test shipment for missing documentation check"
        );
        trRejected.submitTo(transportOrg);
        trRejected.assignTo(courierAcct);
        trRejected.startProcessing();
        trRejected.markPickedUp();

        CustomsClearanceRequest ccrRejected = new CustomsClearanceRequest(
                courierAcct, trRejected, "Missing phytosanitary/medical transit declaration"
        );
        ccrRejected.submitTo(customsOrg);
        ccrRejected.assignTo(customsAcct);
        ccrRejected.startProcessing();
        ccrRejected.reject("Incomplete cross-border medical manifest");
    }

        /**
     * Records an organ as recovered hoursAgo and runs it through the real offer
     * workflow: the donor coordinator offers it, the recipient coordinator accepts
     * it for the most urgent compatible patient (or rejects it if there is none).
     */
    private static Organ acceptedOrgan(OrganType type, Donor donor, int hoursAgo,
            RecipientHospitalEnterprise recipientEnt, UserAccount donorCoord, UserAccount recipientCoord) {
        Organ organ = new Organ(type, donor, LocalDateTime.now().minusHours(hoursAgo));
        OrganOfferRequest offer = new OrganOfferRequest(donorCoord, organ, type + " available");
        offer.submitTo(recipientEnt.findOrganization(OrganizationType.TRANSPLANT_UNIT));
        offer.assignTo(recipientCoord);
        offer.startProcessing();
        List<Recipient> matches = recipientEnt.findCompatibleRecipients(organ);
        if (matches.isEmpty()) {
            offer.reject("No compatible patient on the waitlist");
        } else {
            offer.acceptFor(matches.get(0));
        }
        return organ;
    }

    /** First + last name only: fullName() can add "Mr." or "Jr.", which the name validator rejects. */
    private static String fakeName(Faker faker) {
        return faker.name().firstName() + " " + faker.name().lastName();
    }
    private static String uniqueUsername(EcoSystem system, String base) {
        String candidate = base.toLowerCase(Locale.ROOT);
        int suffix = 1;
        while (!system.isUsernameAvailable(candidate)) {
            candidate = base.toLowerCase(Locale.ROOT) + "_" + suffix++;
        }
        return candidate;
    }

    private static void addAdmin(Enterprise e, String username, String name, String email) {
        addUser(e, username, name, email, new EnterpriseAdminRole());
    }

    private static UserAccount addUser(Organization org, String username, String name, String email, Role role) {
        if (!org.getSupportedRoles().contains(role)) {
            throw new IllegalArgumentException(role + " is not allowed in " + org);
        }
        Employee emp = org.getEmployeeDirectory().createEmployee(name, email);
        return org.getUserAccountDirectory().createUserAccount(username, DEMO_PASSWORD, emp, role);
    }
}