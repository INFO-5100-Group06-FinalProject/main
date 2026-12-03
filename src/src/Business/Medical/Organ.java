package Business.Medical;

import Business.Util.IdGenerator;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * One recovered organ. Its expiry is fixed the moment it is recovered,
 * which is what gives the whole network its hard time limit.
 */
public class Organ {

    private final String id;
    private final OrganType type;
    private final Donor donor;
    private final LocalDateTime recoveredAt;
    private final LocalDateTime expiresAt;

    public Organ(OrganType type, Donor donor, LocalDateTime recoveredAt) {
        this.id = IdGenerator.next("ORG");
        this.type = type;
        this.donor = donor;
        this.recoveredAt = recoveredAt;
        this.expiresAt = recoveredAt.plusHours(type.getMaxHoursOutsideBody());
    }

    public boolean isViable() {
        return LocalDateTime.now().isBefore(expiresAt);
    }

    /** Hours left before expiry; negative once it has expired. */
    public double hoursRemaining() {
        return Duration.between(LocalDateTime.now(), expiresAt).toMinutes() / 60.0;
    }

    public String getId() { return id; }
    public OrganType getType() { return type; }
    public Donor getDonor() { return donor; }
    public BloodType getBloodType() { return donor.getBloodType(); }
    public LocalDateTime getRecoveredAt() { return recoveredAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }

    @Override
    public String toString() { return type + " " + id + " (" + getBloodType() + ")"; }
}
