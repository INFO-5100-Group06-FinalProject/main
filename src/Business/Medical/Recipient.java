package Business.Medical;

/** A patient on the Recipient Hospital's waitlist. Urgency runs 1 (stable) to 5 (critical). */
public class Recipient extends Patient {

    private OrganType organNeeded;
    private int urgency;
    private boolean transplanted;

    public Recipient(String name, int age, BloodType bloodType, OrganType organNeeded, int urgency) {
        super("REC", name, age, bloodType);
        this.organNeeded = organNeeded;
        setUrgency(urgency);
    }

    /** True when this organ could go to this patient. */
    public boolean isCompatibleWith(Organ organ) {
        return !transplanted
                && organ.getType() == organNeeded
                && organ.getBloodType().canDonateTo(getBloodType());
    }

    public OrganType getOrganNeeded() { return organNeeded; }
    public void setOrganNeeded(OrganType organNeeded) { this.organNeeded = organNeeded; }
    public int getUrgency() { return urgency; }
    public void setUrgency(int urgency) {
        if (urgency < 1 || urgency > 5) throw new IllegalArgumentException("Urgency must be 1-5");
        this.urgency = urgency;
    }
    public boolean isTransplanted() { return transplanted; }
    public void setTransplanted(boolean transplanted) { this.transplanted = transplanted; }
}
