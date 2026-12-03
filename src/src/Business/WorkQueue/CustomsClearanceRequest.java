package Business.WorkQueue;

import Business.UserAccount.UserAccount;

/** Transport -> Customs Clearance (cross-organization). Owner: Member 3. */
public class CustomsClearanceRequest extends WorkRequest {

    private final TransportRequest transport;
    private String permitNumber;

    public CustomsClearanceRequest(UserAccount sender, TransportRequest transport, String message) {
        super(sender, message);
        if (transport == null) throw new IllegalArgumentException("Customs needs a transport request.");
        this.transport = transport;
    }

    @Override public String getRequestType() { return "Customs Clearance"; }

    public TransportRequest getTransport() { return transport; }
    public String getPermitNumber() { return permitNumber; }
    public void setPermitNumber(String permitNumber) { this.permitNumber = permitNumber; }
}
