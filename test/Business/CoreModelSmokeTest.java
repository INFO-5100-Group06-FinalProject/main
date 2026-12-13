package Business;

import Business.Enterprise.*;
import Business.Medical.*;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.*;
import java.util.ArrayList;

/** Runs one organ through all six requests and checks the rules. Not part of the app. */
public class CoreModelSmokeTest {

    static int passed = 0, failed = 0;

    public static void main(String[] args) {
        EcoSystem system = ConfigureASystem.configure();
        String pw = ConfigureASystem.DEMO_PASSWORD;
        Network net = system.getNetworks().get(0);
        DonorHospitalEnterprise donorH = (DonorHospitalEnterprise) net.getEnterpriseDirectory().findByType(EnterpriseType.DONOR_HOSPITAL);
        RecipientHospitalEnterprise recipH = (RecipientHospitalEnterprise) net.getEnterpriseDirectory().findByType(EnterpriseType.RECIPIENT_HOSPITAL);
        LogisticsEnterprise logi = (LogisticsEnterprise) net.getEnterpriseDirectory().findByType(EnterpriseType.LOGISTICS);

        // --- structure ---
        check("1 network", system.getNetworks().size() == 1);
        check("3 enterprises", net.getEnterpriseDirectory().getEnterprises().size() == 3);
        int orgs = 0; for (Enterprise e : net.getEnterpriseDirectory().getEnterprises()) orgs += e.getOrganizationDirectory().getOrganizations().size();
        check("6 organizations", orgs == 6);
        check("at least 12 accounts", system.getAccountCount() >= 12);
        
        // --- authentication ---
        UserAccount dcoord = system.authenticate("dcoord", pw);
        check("login works", dcoord != null);
        check("wrong password refused", system.authenticate("dcoord", "wrong") == null);
        check("unknown user refused", system.authenticate("nobody", pw) == null);
        check("login knows the enterprise", dcoord.getEnterprise() == donorH);
        expectError("duplicate username refused", () ->
                logi.findOrganization(OrganizationType.TRANSPORT).getUserAccountDirectory()
                        .createUserAccount("DCOORD", pw, dcoord.getEmployee(), new Business.Role.CourierRole()));
        expectError("weak password refused", () ->
                logi.findOrganization(OrganizationType.TRANSPORT).getUserAccountDirectory()
                        .createUserAccount("newcourier", "password", dcoord.getEmployee(), new Business.Role.CourierRole()));
        expectError("wrong org type refused", () ->
                donorH.getOrganizationDirectory().createOrganization(OrganizationType.TRANSPORT));
        check("blood rule O- -> A+", BloodType.O_NEG.canDonateTo(BloodType.A_POS));
        check("blood rule A+ -/-> O-", !BloodType.A_POS.canDonateTo(BloodType.O_NEG));
        check("blood rule B- -> AB+", BloodType.B_NEG.canDonateTo(BloodType.AB_POS));

        UserAccount labtech = system.authenticate("labtech", pw);
        UserAccount rcoord = system.authenticate("rcoord", pw);
        UserAccount tsurgeon = system.authenticate("tsurgeon", pw);
        UserAccount tnurse = system.authenticate("tnurse", pw);
        UserAccount courier = system.authenticate("courier", pw);
        UserAccount customs = system.authenticate("customs", pw);

        // 1. Tissue typing (cross-org, Donor Mgmt -> Donor Lab)
        Donor donor = donorH.getDonors().get(0);
        TissueTypingRequest typing = new TissueTypingRequest(dcoord, donor, "Type donor before offer");
        typing.submitTo(donorH.findOrganization(OrganizationType.DONOR_LAB));
        typing.assignTo(labtech); typing.startProcessing();
        typing.setConfirmedBloodType(BloodType.O_NEG); typing.complete("O- confirmed");
        check("tissue typing is cross-org, not cross-enterprise", !typing.isCrossEnterprise());
        check("sender sees Completed in own queue", dcoord.getWorkQueue().getWorkRequests().contains(typing)
                && typing.getStatus() == RequestStatus.COMPLETED);
        expectError("completed request cannot be reassigned", () -> typing.assignTo(labtech));

        // 2. Organ offer (cross-enterprise, the match)
        Organ kidney = donor.recoverOrgan(OrganType.KIDNEY);
        OrganOfferRequest offer = new OrganOfferRequest(dcoord, kidney, "Kidney available");
        offer.submitTo(recipH.findOrganization(OrganizationType.TRANSPLANT_UNIT));
        offer.assignTo(rcoord); offer.startProcessing();
        ArrayList<Recipient> matches = recipH.findCompatibleRecipients(kidney);
                check("at least 1 compatible kidney patient", !matches.isEmpty());
        check("most urgent first", matches.size() < 2
                || matches.get(0).getUrgency() >= matches.get(1).getUrgency());
        boolean anyAlreadyMatched = false;
        for (Recipient r : matches) if (recipH.isAwaitingTransplant(r)) anyAlreadyMatched = true;
        check("no patient offered a second organ", !anyAlreadyMatched);
        offer.acceptFor(matches.get(0));
        check("offer is cross-enterprise", offer.isCrossEnterprise());

        // 3. Transport (cross-enterprise)
        TransportRequest move = new TransportRequest(rcoord, kidney, "Toronto", "Boston", "Urgent kidney");
        move.submitTo(logi.findOrganization(OrganizationType.TRANSPORT));
        move.assignTo(courier); move.startProcessing(); move.markPickedUp();
        check("deadline is 36h after recovery", move.getDeadline().equals(kidney.getRecoveredAt().plusHours(36)));

        // 4. Patient prep (cross-org within recipient)
        PatientPrepRequest prep = new PatientPrepRequest(tsurgeon, matches.get(0), move.getDeadline().minusHours(4), "Prep for kidney");
        prep.submitTo(recipH.findOrganization(OrganizationType.PATIENT_CARE));
        prep.assignTo(tnurse); prep.startProcessing(); prep.setPatientReady(true); prep.complete("Ready");

        // 5. Customs (cross-org within logistics)
        CustomsClearanceRequest clear = new CustomsClearanceRequest(courier, move, "Clear at border");
        clear.submitTo(logi.findOrganization(OrganizationType.CUSTOMS_CLEARANCE));
        clear.assignTo(customs); clear.startProcessing(); clear.setPermitNumber("CBP-4471"); clear.complete("Cleared");
        move.complete("Delivered");

        // 6. Delivery confirmation (cross-enterprise)
        DeliveryConfirmationRequest done = new DeliveryConfirmationRequest(courier, move, "Good");
        done.submitTo(recipH.findOrganization(OrganizationType.TRANSPLANT_UNIT));
        check("delivered within time limit", done.deliveredWithinTimeLimit());
        check("delivery is cross-enterprise", done.isCrossEnterprise());

        int cross = 0, crossOrg = 0;
        for (WorkRequest r : new WorkRequest[]{typing, offer, move, prep, clear, done}) {
            if (r.isCrossEnterprise()) cross++; else crossOrg++;
            System.out.printf("  %-8s %-22s %-11s %s%n", r.getId(), r.getRequestType(), r.getStatus(),
                    r.isCrossEnterprise() ? "cross-enterprise" : "cross-organization");
        }
        check("3 cross-enterprise + 3 cross-org", cross == 3 && crossOrg == 3);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static void check(String name, boolean ok) {
        if (ok) passed++; else { failed++; System.out.println("FAIL: " + name); }
    }

    static void expectError(String name, Runnable r) {
        try { r.run(); check(name, false); } catch (RuntimeException e) { check(name, true); }
    }
}
