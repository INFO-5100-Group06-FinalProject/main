package Business.Employee;

import Business.Util.IdGenerator;

/** A person who works in an organization. Accounts point at an employee. */
public class Employee {

    private final String id;
    private String name;
    private String email;

    public Employee(String name, String email) {
        this.id = IdGenerator.next("EMP");
        this.name = name;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() { return name; }
}
