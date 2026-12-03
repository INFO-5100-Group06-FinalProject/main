package Business.Enterprise;

import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import Business.Organization.OrganizationDirectory;
import Business.Role.EnterpriseAdminRole;
import Business.Role.Role;
import java.util.ArrayList;
import java.util.List;

/**
 * A partner company. It is an Organization itself (its admin's account lives
 * here) and it also contains its own departments.
 */
public abstract class Enterprise extends Organization {

    private final EnterpriseType enterpriseType;
    private String country;
    private final OrganizationDirectory organizationDirectory;

    protected Enterprise(String name, EnterpriseType enterpriseType, String country) {
        super("ENT", name);
        this.enterpriseType = enterpriseType;
        this.country = country;
        this.organizationDirectory = new OrganizationDirectory(this);
        setEnterprise(this); // an enterprise's own accounts belong to itself
    }

    /** Which of the six department types this enterprise may contain. */
    public abstract List<OrganizationType> getSupportedOrganizationTypes();

    /** Accounts created directly on the enterprise are its admins. */
    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new EnterpriseAdminRole());
        return roles;
    }

    public Organization findOrganization(OrganizationType type) {
        return organizationDirectory.findByType(type);
    }

    public EnterpriseType getEnterpriseType() { return enterpriseType; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public OrganizationDirectory getOrganizationDirectory() { return organizationDirectory; }
}
