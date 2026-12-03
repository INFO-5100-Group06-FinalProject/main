package Business.UserAccount;

import Business.EcoSystem;
import Business.Employee.Employee;
import Business.Organization.Organization;
import Business.Role.Role;
import Business.Util.Validator;
import java.util.ArrayList;

/**
 * The accounts that belong to one organization. Every create checks the
 * ecosystem-wide username index, so usernames are unique across all
 * enterprises (the gap in the lab's checkIfUserIsUnique).
 */
public class UserAccountDirectory {

    private final ArrayList<UserAccount> accounts = new ArrayList<>();
    private final Organization owner;

    public UserAccountDirectory(Organization owner) {
        this.owner = owner;
    }

    public UserAccount createUserAccount(String username, String password, Employee employee, Role role) {
        if (!Validator.isValidUsername(username)) throw new IllegalArgumentException(Validator.USERNAME_RULES);
        if (!Validator.isStrongPassword(password)) throw new IllegalArgumentException(Validator.PASSWORD_RULES);
        if (employee == null || role == null) throw new IllegalArgumentException("Employee and role are required.");

        EcoSystem system = EcoSystem.getInstance();
        if (!system.isUsernameAvailable(username)) {
            throw new IllegalArgumentException("Username \"" + username + "\" is already taken.");
        }
        UserAccount account = new UserAccount(username, password, employee, role, owner);
        accounts.add(account);
        system.registerAccount(account);
        return account;
    }

    public void changePassword(UserAccount account, String newPassword) {
        if (!Validator.isStrongPassword(newPassword)) throw new IllegalArgumentException(Validator.PASSWORD_RULES);
        account.setPassword(newPassword);
    }

    public boolean removeUserAccount(UserAccount account) {
        boolean removed = accounts.remove(account);
        if (removed) EcoSystem.getInstance().unregisterAccount(account);
        return removed;
    }

    public ArrayList<UserAccount> getUserAccounts() { return accounts; }
}
