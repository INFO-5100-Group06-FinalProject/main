/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business;

import Business.UserAccount.UserAccount;
import java.awt.CardLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.EnterpriseType;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Medical.OrganType;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.RequestRouter;
import java.time.LocalDateTime;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.Recipient;
import Business.WorkQueue.TransportRequest;
import Business.WorkQueue.PatientPrepRequest;
import Business.WorkQueue.PatientPrepRequest;

/** Developer shortcut: open any demo user's work area without the login screen. */
public class DevLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DevLauncher::start);
    }

    private static void start() {
        EcoSystem system = ConfigureASystem.configure();
                seedDemoOffers(system);
                        seedDemoTransport(system);
                                seedDemoPrep(system);

        List<String> users = List.of(
                "rcoord", "tsurgeon", "tnurse",      // Recipient Hospital (Member 2)
                "dcoord", "psurgeon", "labtech",    // Donor Hospital (Member 1)
                "courier", "customs",               // Logistics (Member 3)
                "sysadmin", "donoradmin", "recipadmin", "logadmin");
        JComboBox<String> picker = new JComboBox<>(users.toArray(new String[0]));
        int choice = JOptionPane.showConfirmDialog(null, picker, "Open work area as...",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        UserAccount account = system.authenticate((String) picker.getSelectedItem(),
                ConfigureASystem.DEMO_PASSWORD);
        if (account == null) {
            JOptionPane.showMessageDialog(null, "Demo login failed. Check ConfigureASystem.");
            return;
        }

        JPanel container = new JPanel(new CardLayout());
        JPanel workArea = account.getRole().createWorkArea(container, account,
                account.getOrganization(), account.getEnterprise(), system);
        container.add(workArea, "workArea");

        JFrame frame = new JFrame("DEV - " + account.getRole() + " (" + account.getUsername() + ")");
        frame.add(container);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private static void seedDemoOffers(EcoSystem system) {
    /** Three offers from the Donor Hospital so the Recipient screens have something to show. */
        UserAccount dcoord = system.authenticate("dcoord", ConfigureASystem.DEMO_PASSWORD);
        DonorHospitalEnterprise donorHospital = (DonorHospitalEnterprise)
                RequestRouter.findEnterprise(system, EnterpriseType.DONOR_HOSPITAL);
        Organization transplantUnit = RequestRouter.findOrganization(system,
                EnterpriseType.RECIPIENT_HOSPITAL, OrganizationType.TRANSPLANT_UNIT);

        Donor donor = donorHospital.getDonors().get(0);
        LocalDateTime now = LocalDateTime.now();
        Organ kidney = new Organ(OrganType.KIDNEY, donor, now.minusHours(3));    // ~33 h left
        Organ liver  = new Organ(OrganType.LIVER,  donor, now.minusHours(9));    // ~3 h left (amber)
        Organ heart  = new Organ(OrganType.HEART,  donor, now.minusMinutes(320)); // ~40 min left (red)

        new OrganOfferRequest(dcoord, kidney, "Kidney available").submitTo(transplantUnit);
        new OrganOfferRequest(dcoord, liver,  "Liver available").submitTo(transplantUnit);
        new OrganOfferRequest(dcoord, heart,  "Heart, urgent").submitTo(transplantUnit);
    }    

    private static void seedDemoTransport(EcoSystem system) {
       /** A liver already accepted and picked up by the courier, so the Transports page has a live one. */
        String pw = ConfigureASystem.DEMO_PASSWORD;
        UserAccount dcoord = system.authenticate("dcoord", pw);
        UserAccount rcoord = system.authenticate("rcoord", pw);
        UserAccount courier = system.authenticate("courier", pw);

        DonorHospitalEnterprise donorHospital = (DonorHospitalEnterprise)
                RequestRouter.findEnterprise(system, EnterpriseType.DONOR_HOSPITAL);
        RecipientHospitalEnterprise recipientHospital = (RecipientHospitalEnterprise)
                RequestRouter.findEnterprise(system, EnterpriseType.RECIPIENT_HOSPITAL);
        Organization transplantUnit = recipientHospital.findOrganization(OrganizationType.TRANSPLANT_UNIT);
        Organization transportDesk = RequestRouter.findOrganization(system,
                EnterpriseType.LOGISTICS, OrganizationType.TRANSPORT);

        // Offer -> accepted for the matching liver patient (Chris Wong)
        Organ liver = new Organ(OrganType.LIVER, donorHospital.getDonors().get(0),
                LocalDateTime.now().minusHours(5));                       // ~7 h left
        OrganOfferRequest offer = new OrganOfferRequest(dcoord, liver, "Liver available");
        offer.submitTo(transplantUnit);
        offer.assignTo(rcoord);
        offer.startProcessing();
        Recipient patient = recipientHospital.findCompatibleRecipients(liver).get(0);
        offer.acceptFor(patient);

        // Transport -> courier has picked it up
        TransportRequest transport = new TransportRequest(rcoord, liver,
                donorHospital.getName(), recipientHospital.getName(),
                "Liver for " + patient.getName());
        transport.submitTo(transportDesk);
        transport.assignTo(courier);
        transport.startProcessing();
        transport.markPickedUp();
    }

    private static void seedDemoPrep(EcoSystem system) {
    /** A prep request from the surgeon for Jordan Lee, surgery tomorrow, waiting in Patient Care. */
        UserAccount surgeon = system.authenticate("tsurgeon", ConfigureASystem.DEMO_PASSWORD);
        RecipientHospitalEnterprise hospital = (RecipientHospitalEnterprise) surgeon.getEnterprise();

        Recipient jordan = null;
        for (Recipient r : hospital.getWaitlist()) {
            if (r.getName().equals("Jordan Lee")) jordan = r;
        }
        if (jordan == null) return;

        PatientPrepRequest prep = new PatientPrepRequest(surgeon, jordan,
                LocalDateTime.now().plusHours(26), "Prepare Jordan Lee for Kidney transplant");
        prep.submitTo(hospital.findOrganization(OrganizationType.PATIENT_CARE));
     }
    
    
}
