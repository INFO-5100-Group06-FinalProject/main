package Business.Employee;

import Business.Util.Validator;
import java.util.ArrayList;

public class EmployeeDirectory {

    private final ArrayList<Employee> employees = new ArrayList<>();

    public Employee createEmployee(String name, String email) {
        if (!Validator.isValidName(name)) throw new IllegalArgumentException("Invalid name: " + name);
        if (!Validator.isValidEmail(email)) throw new IllegalArgumentException("Invalid email: " + email);
        Employee e = new Employee(name.trim(), email.trim());
        employees.add(e);
        return e;
    }

    public boolean removeEmployee(Employee e) { return employees.remove(e); }

    public Employee findById(String id) {
        for (Employee e : employees) if (e.getId().equals(id)) return e;
        return null;
    }

    public ArrayList<Employee> getEmployees() { return employees; }
}
