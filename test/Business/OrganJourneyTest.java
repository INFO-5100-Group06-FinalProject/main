/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business;

import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.EnterpriseType;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Medical.OrganType;
import Business.Medical.Recipient;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.Tracking.JourneyStep;
import Business.Tracking.OrganJourney;
import Business.Tracking.OrganJourney.Stage;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.*;
import java.time.LocalDateTime;

/** Runs one kidney through all three enterprises and checks the journey sees every step. */
public class OrganJourneyTest {

    static int passed = 0, failed = 0;

    public static void main(String[] args) {
        EcoSystem system = ConfigureASystem.configure();
        String pw = ConfigureASystem.DEMO_PASSWORD;
        UserAccount dcoord = system.authenticate("dcoord", pw), labtech = system.authenticate("labtech", pw),
                rcoord = system.authenticate("rcoord", pw), tsurgeon = system.authenticate("tsurgeon", pw),
                tnurse = system.authenticate("tnurse", pw), courier = system.authenticate("courier", pw),
                customs = system.authenticate("customs", pw);
        DonorHospitalEnterprise donorH = (DonorHospitalEnterprise) RequestRouter.findEnterprise(system, EnterpriseType.DONOR_HOSPITAL);
        RecipientHospitalEnterprise recipH = (RecipientHospitalEnterprise) RequestRouter.findEnterprise(system, EnterpriseType.RECIPIENT_HOSPITAL);
        Organization transplantUnit = recipH.findOrganization(OrganizationType.TRANSPLANT_UNIT);

        // 1. New donor, tissue typing (Donor Mgmt -> Lab)
        Donor donor = donorH.registerDonor("Riley Quinn", 41, BloodType.O_NEG);
        TissueTypingRequest typing = new TissueTypingRequest(dcoord, donor, "Type Riley");
        typing.submitTo(donorH.findOrganization(OrganizationType.DONOR_LAB));
        Organ kidney = donor.recoverOrgan(OrganType.KIDNEY);

        OrganJourney early = new OrganJourney(system, kidney);
        check("starts at Recovered", early.currentStage() == Stage.RECOVERED);
        check("not typed yet", !early.reached(Stage.TYPED));

        typing.assignTo(labtech); typing.startProcessing(); typing.complete("O-");

        // 2. Offer -> accepted
        OrganOfferRequest offer = new OrganOfferRequest(dcoord, kidney, "Kidney");
        offer.submitTo(transplantUnit); offer.assignTo(rcoord); offer.startProcessing();
        Recipient patient = recipH.findCompatibleRecipients(kidney).get(0);
        offer.acceptFor(patient);

        // 3. Transport + customs
        TransportRequest transport = new TransportRequest(rcoord, kidney, donorH.getName(), recipH.getName(), "Kidney");
        transport.submitTo(RequestRouter.findOrganization(system, EnterpriseType.LOGISTICS, OrganizationType.TRANSPORT));
        transport.assignTo(courier); transport.startProcessing(); transport.markPickedUp();
        OrganJourney moving = new OrganJourney(system, kidney);
        check("in transit after pickup", moving.currentStage() == Stage.IN_TRANSIT);

        CustomsClearanceRequest clear = new CustomsClearanceRequest(courier, transport, "Clear");
        clear.submitTo(RequestRouter.findOrganization(system, EnterpriseType.LOGISTICS, OrganizationType.CUSTOMS_CLEARANCE));
        clear.assignTo(customs); clear.startProcessing(); clear.complete("Cleared");

        // 4. Prep, delivery, transplant
        PatientPrepRequest prep = new PatientPrepRequest(tsurgeon, patient, LocalDateTime.now().plusHours(2), "Prep");
        prep.submitTo(recipH.findOrganization(OrganizationType.PATIENT_CARE));
        prep.assignTo(tnurse); prep.startProcessing(); prep.setPatientReady(true); prep.complete("Ready");
        transport.complete("Delivered");
        DeliveryConfirmationRequest delivery = new DeliveryConfirmationRequest(courier, transport, "Good");
        delivery.submitTo(transplantUnit);
        delivery.assignTo(tsurgeon); delivery.startProcessing(); delivery.complete("Transplant performed");
        patient.setTransplanted(true);

        OrganJourney journey = new OrganJourney(system, kidney);
        check("every stage reached", journey.currentStage() == Stage.TRANSPLANTED);
        check("patient found", journey.getPatient() == patient);
        check("all 3 enterprises involved", journey.enterprisesInvolved() == 3);
        int sent = 0;
        for (JourneyStep s : journey.steps()) if (s.event().endsWith(" sent")) sent++;
        check("6 requests on the trail", sent == 6);
        check("steps in time order", isSorted(journey));
        check("organ appears in the picker list", OrganJourney.allOrgans(system).contains(kidney));
        check("summary says transplanted", journey.summary().contains("transplanted"));

        for (JourneyStep s : journey.steps()) {
            System.out.printf("  %-34s %-12s %s%n", s.event(), s.status(), s.where());
        }
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static boolean isSorted(OrganJourney j) {
        LocalDateTime prev = null;
        for (JourneyStep s : j.steps()) {
            if (prev != null && s.time().isBefore(prev)) return false;
            prev = s.time();
        }
        return true;
    }

    static void check(String name, boolean ok) {
        if (ok) passed++; else { failed++; System.out.println("FAIL: " + name); }
    }
}
