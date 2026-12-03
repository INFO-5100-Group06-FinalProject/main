package Business.WorkQueue;

import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.UserAccount.UserAccount;

/** Donor Management -> Donor Lab (cross-organization). Owner: Member 1. */
public class TissueTypingRequest extends WorkRequest {

    private final Donor donor;
    private BloodType confirmedBloodType;
    private String hlaResult;

    public TissueTypingRequest(UserAccount sender, Donor donor, String message) {
        super(sender, message);
        if (donor == null) throw new IllegalArgumentException("Tissue typing needs a donor.");
        this.donor = donor;
    }

    @Override public String getRequestType() { return "Tissue Typing"; }

    public Donor getDonor() { return donor; }
    public BloodType getConfirmedBloodType() { return confirmedBloodType; }
    public void setConfirmedBloodType(BloodType t) { this.confirmedBloodType = t; }
    public String getHlaResult() { return hlaResult; }
    public void setHlaResult(String hlaResult) { this.hlaResult = hlaResult; }
}
