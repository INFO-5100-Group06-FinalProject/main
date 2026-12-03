package Business.Medical;

import Business.Util.IdGenerator;

/** Shared fields for donors and recipients. */
public abstract class Patient {

    private final String id;
    private String name;
    private int age;
    private BloodType bloodType;

    protected Patient(String idPrefix, String name, int age, BloodType bloodType) {
        this.id = IdGenerator.next(idPrefix);
        this.name = name;
        this.age = age;
        this.bloodType = bloodType;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public BloodType getBloodType() { return bloodType; }
    public void setBloodType(BloodType bloodType) { this.bloodType = bloodType; }

    @Override
    public String toString() { return name + " (" + id + ")"; }
}
