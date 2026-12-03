package Business.UserAccount;

import Business.Employee.Employee;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.Role.Role;
import Business.Util.IdGenerator;
import Business.Util.PasswordUtil;
import Business.WorkQueue.WorkQueue;
import java.time.LocalDateTime;

/**
 * A login. It remembers which organization it lives in, so after login
 * the app knows the user's enterprise without searching every level.
 */
public class UserAccount {

    private final String id;
    private final String username;
    private String salt;
    private String passwordHash;
    private Employee employee;
    private Role role;
    private final Organization organization;
    private final WorkQueue workQueue = new WorkQueue();
    private LocalDateTime lastLogin;

    UserAccount(String username, String password, Employee employee, Role role, Organization organization) {
        this.id = IdGenerator.next("USR");
        this.username = username;
        this.employee = employee;
        this.role = role;
        this.organization = organization;
        setPassword(password);
    }

    /** Package-private: only the directory changes passwords, after validating them. */
    void setPassword(String password) {
        this.salt = PasswordUtil.newSalt();
        this.passwordHash = PasswordUtil.hash(password, salt);
    }

    public boolean checkPassword(String attempt) {
        return attempt != null && PasswordUtil.hash(attempt, salt).equals(passwordHash);
    }

    public void recordLogin() { lastLogin = LocalDateTime.now(); }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Organization getOrganization() { return organization; }
    public Enterprise getEnterprise() { return organization.getEnterprise(); }
    public WorkQueue getWorkQueue() { return workQueue; }
    public LocalDateTime getLastLogin() { return lastLogin; }

    @Override
    public String toString() { return username; }
}
