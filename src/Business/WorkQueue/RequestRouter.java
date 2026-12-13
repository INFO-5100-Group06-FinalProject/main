/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.WorkQueue;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Enterprise.EnterpriseType;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.Organization.OrganizationType;

/**
 * Finds where a request should go, by enterprise and organization type.
 * Throws a clear error when the destination does not exist yet.
 */
public class RequestRouter {

    private RequestRouter() { }   // static helpers only, never instantiated

    public static Enterprise findEnterprise(EcoSystem system, EnterpriseType type) {
        for (Network network : system.getNetworks()) {
            Enterprise e = network.getEnterpriseDirectory().findByType(type);
            if (e != null) return e;
        }
        throw new IllegalStateException("No " + type + " enterprise has been set up yet.");
    }

    public static Organization findOrganization(EcoSystem system, EnterpriseType enterpriseType,
            OrganizationType orgType) {
        Enterprise e = findEnterprise(system, enterpriseType);
        Organization org = e.findOrganization(orgType);
        if (org == null) {
            throw new IllegalStateException(e.getName() + " has no " + orgType + " organization yet.");
        }
        return org;
    }
}
