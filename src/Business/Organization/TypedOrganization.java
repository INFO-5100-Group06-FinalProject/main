package Business.Organization;

/** Base for the six departments: each one knows its Type. */
public abstract class TypedOrganization extends Organization {

    private final OrganizationType type;

    protected TypedOrganization(OrganizationType type) {
        super("ORG", type.toString());
        this.type = type;
    }

    public OrganizationType getType() { return type; }
}
