package Business.WorkQueue;

import Business.Medical.Organ;
import Business.Medical.Recipient;
import Business.UserAccount.UserAccount;

/** Donor Hospital -> Recipient Hospital (cross-enterprise). The match request. Owner: Member 1. */
public class OrganOfferRequest extends WorkRequest {

    private final Organ organ;
    private Recipient matchedRecipient;

    public OrganOfferRequest(UserAccount sender, Organ organ, String message) {
        super(sender, message);
        if (organ == null) throw new IllegalArgumentException("An offer needs an organ.");
        this.organ = organ;
    }

    @Override public String getRequestType() { return "Organ Offer"; }

    /** The recipient hospital accepts the organ for a compatible patient. */
    public void acceptFor(Recipient recipient) {
        if (recipient == null || !recipient.isCompatibleWith(organ)) {
            throw new IllegalArgumentException("Recipient is not compatible with " + organ + ".");
        }
        if (!organ.isViable()) throw new IllegalStateException(organ + " is no longer viable.");
        this.matchedRecipient = recipient;
        complete("Accepted for " + recipient);
    }

    public Organ getOrgan() { return organ; }
    public Recipient getMatchedRecipient() { return matchedRecipient; }
}
