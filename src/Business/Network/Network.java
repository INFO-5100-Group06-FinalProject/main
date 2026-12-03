package Business.Network;

import Business.Enterprise.EnterpriseDirectory;
import Business.Util.IdGenerator;

/** A region that groups partner enterprises. We use one: the North American Organ Exchange. */
public class Network {

    private final String id;
    private String name;
    private final EnterpriseDirectory enterpriseDirectory = new EnterpriseDirectory();

    public Network(String name) {
        this.id = IdGenerator.next("NET");
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EnterpriseDirectory getEnterpriseDirectory() { return enterpriseDirectory; }

    @Override
    public String toString() { return name; }
}
