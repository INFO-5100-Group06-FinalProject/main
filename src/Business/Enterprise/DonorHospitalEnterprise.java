package Business.Enterprise;

import Business.Medical.BloodType;
import Business.Medical.Donor;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;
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
}
