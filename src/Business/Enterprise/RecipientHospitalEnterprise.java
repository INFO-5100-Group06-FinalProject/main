package Business.Enterprise;

import Business.Medical.BloodType;
import Business.Medical.Organ;
import Business.Medical.OrganType;
import Business.Medical.Recipient;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import Business.WorkQueue.OrganOfferRequest;
import Business.WorkQueue.PatientPrepRequest;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.WorkRequest;

/** Enterprise 2 (Member 2): keeps the waitlist and decides on organ offers. */
public class RecipientHospitalEnterprise extends Enterprise {

    private final ArrayList<Recipient> waitlist = new ArrayList<>();

    public RecipientHospitalEnterprise(String name, String country) {
        super(name, EnterpriseType.RECIPIENT_HOSPITAL, country);
    }

    @Override
    public List<OrganizationType> getSupportedOrganizationTypes() {
        return List.of(OrganizationType.TRANSPLANT_UNIT, OrganizationType.PATIENT_CARE);
    }

    public Recipient addToWaitlist(String name, int age, BloodType bloodType, OrganType needed, int urgency) {
        Recipient r = new Recipient(name, age, bloodType, needed, urgency);
        waitlist.add(r);
        return r;
    }
    /** Removes a patient from the waitlist. Returns false if they were not on it. */
    public boolean removeFromWaitlist(Recipient r) {
        return waitlist.remove(r);
    }
    /** Compatible patients for an offered organ, most urgent first. */
    public ArrayList<Recipient> findCompatibleRecipients(Organ organ) {
        ArrayList<Recipient> matches = new ArrayList<>();
        for (Recipient r : waitlist) {
            if (r.isCompatibleWith(organ) && !isAwaitingTransplant(r)) matches.add(r);
        }
        matches.sort(Comparator.comparingInt(Recipient::getUrgency).reversed());
        return matches;
    }

    /** True when this patient already has an accepted organ on its way. */
    public boolean isAwaitingTransplant(Recipient patient) {
        for (OrganOfferRequest offer : getAcceptedOffers()) {
            if (offer.getMatchedRecipient() == patient && !patient.isTransplanted()) return true;
        }
        return false;
    }

    public ArrayList<Recipient> getWaitlist() { return waitlist; }
        /** Offers this hospital accepted: the organ is matched to a patient and on its way. */
    public ArrayList<OrganOfferRequest> getAcceptedOffers() {
        ArrayList<OrganOfferRequest> accepted = new ArrayList<>();
        Organization unit = findOrganization(OrganizationType.TRANSPLANT_UNIT);
        if (unit == null) return accepted;
        for (WorkRequest r : unit.getWorkQueue().getWorkRequests()) {
            if (r instanceof OrganOfferRequest offer
                    && offer.getStatus() == RequestStatus.COMPLETED
                    && offer.getMatchedRecipient() != null) {
                accepted.add(offer);
            }
        }
        return accepted;
    }

    /** The latest Patient Prep request for this patient that was not rejected or cancelled, or null. */
    public PatientPrepRequest findPrepFor(Recipient patient) {
        Organization care = findOrganization(OrganizationType.PATIENT_CARE);
        if (care == null) return null;
        PatientPrepRequest latest = null;
        for (WorkRequest r : care.getWorkQueue().getWorkRequests()) {
            if (r instanceof PatientPrepRequest prep
                    && prep.getRecipient() == patient
                    && prep.getStatus() != RequestStatus.REJECTED
                    && prep.getStatus() != RequestStatus.CANCELLED) {
                latest = prep;
            }
        }
        return latest;
    }
        /** The accepted offer for this organ (which tells us the patient), or null. */
    public OrganOfferRequest findAcceptedOfferFor(Organ organ) {
        for (OrganOfferRequest offer : getAcceptedOffers()) {
            if (offer.getOrgan() == organ) return offer;
        }
        return null;
    }
}
