package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;

/**
 * Each role builds its own work area. Login calls
 * account.getRole().createWorkArea(...) and shows whatever comes back,
 * without asking which role it is.
 */
public abstract class Role {

    public abstract JPanel createWorkArea(JPanel container, UserAccount account,
            Organization organization, Enterprise enterprise, EcoSystem system);

    /** Display name, e.g. "Donor Coordinator". */
    public abstract String getName();

    @Override
    public String toString() { return getName(); }

    /** Two Role objects of the same class are the same role. */
    @Override
    public boolean equals(Object o) { return o != null && o.getClass() == getClass(); }

    @Override
    public int hashCode() { return getClass().hashCode(); }
}
