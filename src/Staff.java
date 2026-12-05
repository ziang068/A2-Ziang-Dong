/**
 * A staff member who operates an attraction.
 * Adds a job role and years of experience on top of the common Person data.
 */
public class Staff extends Person {

    /** Job role, e.g. "Ride Operator", "Show Host". */
    private final String role;
    /** Years the staff member has worked at the park. */
    private final int yearsExperience;

    /**
     * Full constructor.
     *
     * @param id              numeric-only staff ID
     * @param name            staff name
     * @param age             age in years
     * @param role            job role
     * @param yearsExperience years at the park (non-negative)
     */
    public Staff(String id, String name, int age, String role, int yearsExperience) {
        super(id, name, age);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role cannot be blank.");
        }
        if (yearsExperience < 0) {
            throw new IllegalArgumentException("Experience cannot be negative.");
        }
        this.role = role;
        this.yearsExperience = yearsExperience;
    }

    /** Convenience constructor that defaults experience to zero. */
    public Staff(String id, String name, int age, String role) {
        this(id, name, age, role, 0);
    }

    public String getRole() {
        return role;
    }

    public int getYearsExperience() {
        return yearsExperience;
    }

    /**
     * Carries out an inspection on any Inspectable item: closes it while the
     * inspection runs, records the outcome, then reopens it.
     *
     * @param item    the item to inspect
     * @param outcome result of the inspection
     */
    public void performInspection(Inspectable item, String outcome) {
        item.closeForInspection();
        System.out.println("    Item closed during inspection? " + item.isClosed());
        item.recordInspection(outcome, this);
        item.reopen();
    }

    @Override
    public String toString() {
        return "Staff {" + super.toString() + ", role='" + role
                + "', experience=" + yearsExperience + "y}";
    }
}
