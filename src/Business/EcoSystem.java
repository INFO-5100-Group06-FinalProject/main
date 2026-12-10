package Business;

import Business.Network.Network;
import Business.Organization.Organization;
import Business.Role.Role;
import Business.Role.SystemAdminRole;
import Business.UserAccount.UserAccount;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * The single root of the whole system (singleton). It owns the networks and
 * an index of every account by username, which makes login one lookup and
 * makes usernames unique across all enterprises.
 */
public class EcoSystem extends Organization {

    private static EcoSystem instance;

    private final ArrayList<Network> networks = new ArrayList<>();
    private final HashMap<String, UserAccount> accountIndex = new HashMap<>();

    private EcoSystem() {
        super("SYS", "Organ Donation EcoSystem");
    }

    public static synchronized EcoSystem getInstance() {
        if (instance == null) instance = new EcoSystem();
        return instance;
    }

    /** Lets a loaded (persisted) ecosystem replace the in-memory one. */
    public static synchronized void setInstance(EcoSystem system) { instance = system; }

    /** For tests only: start from an empty ecosystem. */
    public static synchronized void reset() { instance = null; }

    @Override
    public ArrayList<Role> getSupportedRoles() {
        ArrayList<Role> roles = new ArrayList<>();
        roles.add(new SystemAdminRole());
        return roles;
    }

    public Network createAndAddNetwork(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Network name is required.");
        Network n = new Network(name.trim());
        networks.add(n);
        return n;
    }

    public boolean removeNetwork(Network n) { return networks.remove(n); }
    public ArrayList<Network> getNetworks() { return networks; }

    // ----- account index -----

    public boolean isUsernameAvailable(String username) {
        return username != null && !accountIndex.containsKey(username.toLowerCase());
    }

    public void registerAccount(UserAccount account) {
        accountIndex.put(account.getUsername().toLowerCase(), account);
    }

    public void unregisterAccount(UserAccount account) {
        accountIndex.remove(account.getUsername().toLowerCase());
    }

    /** Returns the matching account, or null when the username or password is wrong. */
    public UserAccount authenticate(String username, String password) {
        if (username == null || password == null) return null;
        UserAccount account = accountIndex.get(username.trim().toLowerCase());
        if (account == null || !account.checkPassword(password)) return null;
        account.recordLogin();
        return account;
    }

    public int getAccountCount() { return accountIndex.size(); }

    public UserAccount authentication(String username, String password) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
