package Business.Organization;

import Business.Employee.EmployeeDirectory;
import Business.Enterprise.Enterprise;
import Business.Role.Role;
import Business.UserAccount.UserAccountDirectory;
import Business.Util.IdGenerator;
import Business.WorkQueue.WorkQueue;
import java.util.ArrayList;

/**
 * A department. Every level of the ecosystem (EcoSystem, Enterprise and the
 * departments themselves) is an Organization, so each one can hold
 * employees, accounts and a work queue.
 */
public abstract class Organization {

    private final String id;
    private String name;
    private final EmployeeDirectory employeeDirectory = new EmployeeDirectory();
    private final UserAccountDirectory userAccountDirectory;
    private final WorkQueue workQueue = new WorkQueue();
    private Enterprise enterprise; // the enterprise this department belongs to

    protected Organization(String idPrefix, String name) {
        this.id = IdGenerator.next(idPrefix);
        this.name = name;
        this.userAccountDirectory = new UserAccountDirectory(this);
    }

    /** The roles a user in this organization may be given. */
    public abstract ArrayList<Role> getSupportedRoles();

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EmployeeDirectory getEmployeeDirectory() { return employeeDirectory; }
    public UserAccountDirectory getUserAccountDirectory() { return userAccountDirectory; }
    public WorkQueue getWorkQueue() { return workQueue; }

    public Enterprise getEnterprise() { return enterprise; }
    /** Set by OrganizationDirectory when a department is created inside an enterprise. */
    public void setEnterprise(Enterprise enterprise) { this.enterprise = enterprise; }

    @Override
    public String toString() { return name; }
}
