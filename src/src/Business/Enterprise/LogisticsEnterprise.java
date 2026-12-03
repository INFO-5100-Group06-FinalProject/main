package Business.Enterprise;

import Business.Organization.Organization;
import Business.Organization.OrganizationType;
import java.util.List;

/** Enterprise 3 (Member 3): moves organs across the border. */
public class LogisticsEnterprise extends Enterprise {

    public LogisticsEnterprise(String name, String country) {
        super(name, EnterpriseType.LOGISTICS, country);
    }

    @Override
    public List<OrganizationType> getSupportedOrganizationTypes() {
        return List.of(OrganizationType.TRANSPORT, OrganizationType.CUSTOMS_CLEARANCE);
    }
}
