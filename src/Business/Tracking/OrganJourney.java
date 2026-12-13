/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.Tracking;

import Business.EcoSystem;
import Business.Enterprise.DonorHospitalEnterprise;
import Business.Enterprise.Enterprise;
import Business.Medical.Donor;
import Business.Medical.Organ;
import Business.Medical.Recipient;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.DeliveryConfirmationRequest;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.PatientPrepRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TissueTypingRequest;
import Business.WorkQueue.TransportRequest;
import Business.WorkQueue.WorkRequest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Follows one organ across every enterprise in the network.
 *
 * Every request that involves an organ holds a reference to the same Organ
 * object, so finding its journey is one sweep over every work queue,
 * keeping the requests that point at this organ.
 */
public class OrganJourney {

    /** The milestones drawn on the timeline, in order. */
    public enum Stage {
        RECOVERED("Recovered"), TYPED("Tissue Typed"), OFFERED("Offered"), ACCEPTED("Accepted"),
        IN_TRANSIT("In Transit"), CLEARED("Customs Cleared"), DELIVERED("Delivered"),
        TRANSPLANTED("Transplanted");

        private final String label;
        Stage(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    private final Organ organ;
    private final List<WorkRequest> requests = new ArrayList<>();

    public OrganJourney(EcoSystem system, Organ organ) {
        if (organ == null) throw new IllegalArgumentException("Pick an organ to trace.");
        this.organ = organ;
        for (WorkRequest r : allRequests(system)) {
            if (involvesOrgan(r)) requests.add(r);
        }
        // Patient Prep points at a patient, not an organ: include the prep for whoever got this organ
        Recipient patient = getPatient();
        if (patient != null) {
            for (WorkRequest r : allRequests(system)) {
                if (r instanceof PatientPrepRequest prep && prep.getRecipient() == patient
                        && !prep.getRequestDate().isBefore(organ.getRecoveredAt())) {
                    requests.add(prep);
                }
            }
        }
        requests.sort(Comparator.comparing(WorkRequest::getRequestDate));
    }

    // ------------------------------------------------------------------ finding things

    /** Every request in every queue of every organization, each listed once. */
    private static Set<WorkRequest> allRequests(EcoSystem system) {
        Set<WorkRequest> all = new LinkedHashSet<>();   // a Set drops duplicates: the same request sits in several queues
        all.addAll(system.getWorkQueue().getWorkRequests());
        for (Network n : system.getNetworks()) {
            for (Enterprise e : n.getEnterpriseDirectory().getEnterprises()) {
                all.addAll(e.getWorkQueue().getWorkRequests());
                for (Organization o : e.getOrganizationDirectory().getOrganizations()) {
                    all.addAll(o.getWorkQueue().getWorkRequests());
                }
            }
        }
        return all;
    }

    /** True when this request is about our organ. */
    private boolean involvesOrgan(WorkRequest r) {
        if (r instanceof OrganOfferRequest offer) return offer.getOrgan() == organ;
        if (r instanceof TransportRequest t) return t.getOrgan() == organ;
        if (r instanceof CustomsClearanceRequest c) return c.getTransport().getOrgan() == organ;
        if (r instanceof DeliveryConfirmationRequest d) return d.getTransport().getOrgan() == organ;
        if (r instanceof TissueTypingRequest typing) return typing.getDonor() == organ.getDonor();
        return false;
    }

    /** Every organ the network knows about: recovered at a donor hospital or carried by a request. */
    public static List<Organ> allOrgans(EcoSystem system) {
        Set<Organ> organs = new LinkedHashSet<>();
        for (Network n : system.getNetworks()) {
            for (Enterprise e : n.getEnterpriseDirectory().getEnterprises()) {
                if (e instanceof DonorHospitalEnterprise donorHospital) {
                    for (Donor d : donorHospital.getDonors()) organs.addAll(d.getOrgans());
                }
            }
        }
        for (WorkRequest r : allRequests(system)) {
            if (r instanceof OrganOfferRequest offer) organs.add(offer.getOrgan());
            if (r instanceof TransportRequest t) organs.add(t.getOrgan());
        }
        return new ArrayList<>(organs);
    }

    /** The newest request of one type in this journey, or null. */
    private <T extends WorkRequest> T latest(Class<T> type) {
        T found = null;
        for (WorkRequest r : requests) {
            if (type.isInstance(r)) found = type.cast(r);
        }
        return found;
    }

    private static boolean done(WorkRequest r) {
        return r != null && r.getStatus() == RequestStatus.COMPLETED;
    }

    // ------------------------------------------------------------------ answers for the screen

    public Organ getOrgan() { return organ; }

    /** The patient this organ was accepted for, or null if not accepted (yet). */
    public Recipient getPatient() {
        for (WorkRequest r : requests) {
            if (r instanceof OrganOfferRequest offer && offer.getMatchedRecipient() != null) {
                return offer.getMatchedRecipient();
            }
        }
        return null;
    }

    /** Which milestones this organ has reached. */
    public boolean reached(Stage stage) {
        switch (stage) {
            case RECOVERED:    return true;
            case TYPED:        return done(latest(TissueTypingRequest.class));
            case OFFERED:      return latest(OrganOfferRequest.class) != null;
            case ACCEPTED:     return getPatient() != null;
            case IN_TRANSIT: {
                TransportRequest t = latest(TransportRequest.class);
                return t != null && t.getPickedUpAt() != null;
            }
            case CLEARED:      return done(latest(CustomsClearanceRequest.class));
            case DELIVERED:    return latest(DeliveryConfirmationRequest.class) != null;
            case TRANSPLANTED: return done(latest(DeliveryConfirmationRequest.class))
                                      && getPatient() != null && getPatient().isTransplanted();
            default:           return false;
        }
    }

    /** The furthest milestone reached. */
    public Stage currentStage() {
        Stage furthest = Stage.RECOVERED;
        for (Stage s : Stage.values()) {
            if (reached(s)) furthest = s;
        }
        return furthest;
    }

    /** True when the organ ran out of time before it was transplanted. */
    public boolean isExpired() {
        return !reached(Stage.TRANSPLANTED) && !organ.isViable();
    }

    /** One sentence for the top of the screen. */
    public String summary() {
        Recipient p = getPatient();
        String who = (p == null) ? "not matched yet" : "for " + p.getName();
        if (reached(Stage.TRANSPLANTED)) return organ.getType() + " transplanted " + who + ".";
        if (isExpired()) return organ.getType() + " expired before transplant (" + who + ").";
        return String.format("%s %s - now: %s, %.1f h left.", organ.getType(), who,
                currentStage(), organ.hoursRemaining());
    }

    /** Every event in time order: the recovery, then each request (and its outcome). */
    public List<JourneyStep> steps() {
        List<JourneyStep> steps = new ArrayList<>();
        Donor donor = organ.getDonor();
        steps.add(new JourneyStep(organ.getRecoveredAt(), "Organ recovered",
                donorHospitalName(), donor.getName() + " (donor)", "Done",
                organ.getType() + ", must be transplanted within "
                        + organ.getType().getMaxHoursOutsideBody() + " h"));

        for (WorkRequest r : requests) {
            String where = r.getDestination() == null ? ""
                    : r.getDestination().getEnterprise().getName() + " > " + r.getDestination().getName();
            String by = r.getSender().getEmployee().getName();
            steps.add(new JourneyStep(r.getRequestDate(), r.getRequestType() + " sent", where, by,
                    r.getStatus().toString(), r.getMessage()));
            if (r.getResolveDate() != null) {
                String worker = r.getReceiver() == null ? "" : r.getReceiver().getEmployee().getName();
                steps.add(new JourneyStep(r.getResolveDate(),
                        r.getRequestType() + " " + r.getStatus().toString().toLowerCase(),
                        where, worker, r.getStatus().toString(),
                        r.getResolutionNote() == null ? "" : r.getResolutionNote()));
            }
        }
        steps.sort(Comparator.comparing(JourneyStep::time));
        return steps;
    }

    /** The donor hospital's name, taken from whoever sent the typing or the offer. */
    private String donorHospitalName() {
        for (WorkRequest r : requests) {
            if ((r instanceof TissueTypingRequest || r instanceof OrganOfferRequest)
                    && r.getSender().getEnterprise() != null) {
                return r.getSender().getEnterprise().getName();
            }
        }
        return "Donor Hospital";
    }

    /** How many different enterprises took part: the "whole is greater than the parts" number. */
    public int enterprisesInvolved() {
        Set<Enterprise> involved = new LinkedHashSet<>();
        for (WorkRequest r : requests) {
            if (r.getSender().getEnterprise() != null) involved.add(r.getSender().getEnterprise());
            if (r.getDestination() != null) involved.add(r.getDestination().getEnterprise());
        }
        return involved.size();
    }
}
