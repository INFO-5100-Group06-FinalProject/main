/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business;

import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.EnterpriseType;
import Business.Enterprise.RecipientHospitalEnterprise;
import Business.Medical.Organ;
import Business.Medical.OrganType;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.RequestRouter;
import Business.WorkQueue.TransportRequest;
import UserInterface.Common.WorkQueueTableJPanel;

/** Phase 1 checks: routing and the shared queue table. */
public class RecipientPhase1Test {

    static int passed = 0, failed = 0;

    public static void main(String[] args) {
        EcoSystem system = ConfigureASystem.configure();
        String pw = ConfigureASystem.DEMO_PASSWORD;

        // --- routing ---
        Organization transport = RequestRouter.findOrganization(system,
                EnterpriseType.LOGISTICS, OrganizationType.TRANSPORT);
        check("router finds Logistics > Transport", transport.getName().equals("Transport"));
        check("router finds Recipient Hospital",
                RequestRouter.findEnterprise(system, EnterpriseType.RECIPIENT_HOSPITAL)
                        instanceof RecipientHospitalEnterprise);
        try {
            RequestRouter.findOrganization(system, EnterpriseType.LOGISTICS, OrganizationType.PATIENT_CARE);
            check("missing org gives a clear error", false);
        } catch (IllegalStateException e) {
            check("missing org gives a clear error", e.getMessage().contains("no Patient Care"));
        }

        // --- table over the Transplant Unit queue ---
        UserAccount dcoord = system.authenticate("dcoord", pw);
        UserAccount rcoord = system.authenticate("rcoord", pw);
        DonorHospitalEnterprise donorH = (DonorHospitalEnterprise)
                RequestRouter.findEnterprise(system, EnterpriseType.DONOR_HOSPITAL);
        Organization transplantUnit = RequestRouter.findOrganization(system,
                EnterpriseType.RECIPIENT_HOSPITAL, OrganizationType.TRANSPLANT_UNIT);

        Organ kidney = donorH.getDonors().get(0).recoverOrgan(OrganType.KIDNEY);  // 36 h
        Organ heart = donorH.getDonors().get(0).recoverOrgan(OrganType.HEART);    // 6 h
        OrganOfferRequest offer1 = new OrganOfferRequest(dcoord, kidney, "Kidney available");
        OrganOfferRequest offer2 = new OrganOfferRequest(dcoord, heart, "Heart available");
        offer1.submitTo(transplantUnit);
        offer2.submitTo(transplantUnit);
        offer2.assignTo(rcoord);

        WorkQueueTableJPanel table = new WorkQueueTableJPanel(transplantUnit.getWorkQueue(),
                OrganOfferRequest.class);
        int offersInQueue = 0;
        for (Business.WorkQueue.WorkRequest r : transplantUnit.getWorkQueue().getWorkRequests()) {
            if (r instanceof OrganOfferRequest) offersInQueue++;
        }
        check("table shows every offer in the queue", table.getTable().getRowCount() == offersInQueue);        check("nothing selected gives null", table.getSelectedRequest() == null);

        table.getTable().setRowSelectionInterval(0, 0);
        check("selection returns a request", table.getSelectedRequest() != null);

        // Sort by Hours Left (column 7) ascending: the heart must come first.
        table.getTable().getRowSorter().toggleSortOrder(7);
        table.selectRequest(offer2);
        check("sorted view maps to the right request", table.getSelectedRequest() == offer2);

        WorkQueueTableJPanel onlyTransport = new WorkQueueTableJPanel(transplantUnit.getWorkQueue(),
                TransportRequest.class);
        check("type filter hides other request types", onlyTransport.getTable().getRowCount() == 0);

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static void check(String name, boolean ok) {
        if (ok) passed++; else { failed++; System.out.println("FAIL: " + name); }
    }
}
