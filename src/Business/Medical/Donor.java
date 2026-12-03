package Business.Medical;

import java.time.LocalDateTime;
import java.util.ArrayList;

/** A donor registered at the Donor Hospital, with the organs recovered from them. */
public class Donor extends Patient {

    private final ArrayList<Organ> organs = new ArrayList<>();

    public Donor(String name, int age, BloodType bloodType) {
        super("DON", name, age, bloodType);
    }

    /** Records an organ as recovered now; its viability clock starts here. */
    public Organ recoverOrgan(OrganType type) {
        Organ organ = new Organ(type, this, LocalDateTime.now());
        organs.add(organ);
        return organ;
    }

    public ArrayList<Organ> getOrgans() { return organs; }
}
