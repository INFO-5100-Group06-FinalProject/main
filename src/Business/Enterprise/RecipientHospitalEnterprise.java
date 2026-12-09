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
            if (r.isCompatibleWith(organ)) matches.add(r);
        }
        matches.sort(Comparator.comparingInt(Recipient::getUrgency).reversed());
        return matches;
    }

    public ArrayList<Recipient> getWaitlist() { return waitlist; }
}
