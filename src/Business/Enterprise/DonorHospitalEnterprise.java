package Business.Enterprise;

import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.WorkQueue.RequestStatus;
import Business.WorkQueue.TissueTypingRequest;
import Business.WorkQueue.WorkRequest;
import java.util.ArrayList;
import java.util.List;

/** Enterprise 1 (Member 1): registers donors and recovers organs. */
public class DonorHospitalEnterprise extends Enterprise {

    private final ArrayList<Donor> donors = new ArrayList<>();

    public DonorHospitalEnterprise(String name, String country) {
        super(name, EnterpriseType.DONOR_HOSPITAL, country);
    }

    @Override
    public List<OrganizationType> getSupportedOrganizationTypes() {
        return List.of(OrganizationType.DONOR_MANAGEMENT, OrganizationType.DONOR_LAB);
    }

    public Donor registerDonor(String name, int age, BloodType bloodType) {
        Donor d = new Donor(name, age, bloodType);
        donors.add(d);
        return d;
    }

    public ArrayList<Donor> getDonors() { return donors; }

    /** Finds this donor's newest tissue typing request in the Donor Lab's queue, or null if none. */
    public TissueTypingRequest findTypingRequest(Donor donor) {
        Organization lab = findOrganization(OrganizationType.DONOR_LAB);
        if (lab == null) return null;
        TissueTypingRequest latest = null;
        for (WorkRequest request : lab.getWorkQueue().getWorkRequests()) {
            // only typing requests for this exact donor, keep going so we end up with the newest
            if (request instanceof TissueTypingRequest
                    && ((TissueTypingRequest) request).getDonor() == donor) {
                latest = (TissueTypingRequest) request;
            }
        }
        return latest;
    }

    /** True once the lab has finished typing this donor. */
    public boolean hasCompletedTyping(Donor donor) {
        TissueTypingRequest request = findTypingRequest(donor);
        return request != null && request.getStatus() == RequestStatus.COMPLETED;
    }
}
