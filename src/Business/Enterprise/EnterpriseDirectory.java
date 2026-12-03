package Business.Enterprise;

import java.util.ArrayList;

public class EnterpriseDirectory {

    private final ArrayList<Enterprise> enterprises = new ArrayList<>();

    public Enterprise createAndAddEnterprise(String name, EnterpriseType type, String country) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Enterprise name is required.");
        Enterprise e;
        switch (type) {
            case DONOR_HOSPITAL:     e = new DonorHospitalEnterprise(name, country); break;
            case RECIPIENT_HOSPITAL: e = new RecipientHospitalEnterprise(name, country); break;
            case LOGISTICS:          e = new LogisticsEnterprise(name, country); break;
            default: throw new IllegalArgumentException("Unknown enterprise type " + type);
        }
        enterprises.add(e);
        return e;
    }

    public boolean removeEnterprise(Enterprise e) { return enterprises.remove(e); }

    public Enterprise findByType(EnterpriseType type) {
        for (Enterprise e : enterprises) if (e.getEnterpriseType() == type) return e;
        return null;
    }

    public Enterprise findById(String id) {
        for (Enterprise e : enterprises) if (e.getId().equals(id)) return e;
        return null;
    }

    public ArrayList<Enterprise> getEnterprises() { return enterprises; }
}
