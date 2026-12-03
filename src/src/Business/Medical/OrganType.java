package Business.Medical;

/**
 * Each organ type knows how long it stays viable outside the body.
 * Hours are approximate upper limits used for the demo, not clinical guidance.
 */
public enum OrganType {
    HEART(6), LUNG(6), LIVER(12), PANCREAS(18), KIDNEY(36);

    private final int maxHoursOutsideBody;

    OrganType(int maxHoursOutsideBody) {
        this.maxHoursOutsideBody = maxHoursOutsideBody;
    }

    public int getMaxHoursOutsideBody() {
        return maxHoursOutsideBody;
    }

    @Override
    public String toString() {
        String n = name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }
}
