package Business.WorkQueue;

import Business.Medical.Recipient;
import Business.UserAccount.UserAccount;
import java.time.LocalDateTime;

/** Transplant Unit -> Patient Care (cross-organization). Owner: Member 2. */
public class PatientPrepRequest extends WorkRequest {

    private final Recipient recipient;
    private LocalDateTime scheduledSurgery;
    private boolean patientReady;

    public PatientPrepRequest(UserAccount sender, Recipient recipient, LocalDateTime scheduledSurgery, String message) {
        super(sender, message);
        if (recipient == null) throw new IllegalArgumentException("Prep needs a recipient.");
        this.recipient = recipient;
        this.scheduledSurgery = scheduledSurgery;
    }

    @Override public String getRequestType() { return "Patient Prep"; }

    public Recipient getRecipient() { return recipient; }
    public LocalDateTime getScheduledSurgery() { return scheduledSurgery; }
    public void setScheduledSurgery(LocalDateTime t) { this.scheduledSurgery = t; }
    public boolean isPatientReady() { return patientReady; }
    public void setPatientReady(boolean ready) { this.patientReady = ready; }
}
