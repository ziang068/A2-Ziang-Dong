/**
 * A visitor who queues for and takes part in attractions.
 * Implements Comparable so visitors can be ordered directly by age,
 * and overrides equals/hashCode so two visitors with the same ID count
 * as the same person.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type, e.g. "Adult", "Child", "Senior". */
    private final String ticketType;

    /**
     * Full constructor.
     *
     * @param id         numeric-only visitor ID
     * @param name       visitor name
     * @param age        age in years
     * @param ticketType ticket category
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = ticketType == null ? "Standard" : ticketType;
    }

    /** Convenience constructor that defaults the ticket type. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Standard");
    }

    public String getTicketType() {
        return ticketType;
    }

    /** Natural ordering: compare visitors by age. */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.getAge(), other.getAge());
    }

    /** Two visitors are the same person when their IDs match. */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor other)) {
            return false;
        }
        return this.getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Visitor {" + super.toString() + ", ticket='" + ticketType + "'}";
    }
}
