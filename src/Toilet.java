/**
 * A park toilet: a facility, not an attraction, but it can still be
 * inspected. It shares no common ancestor with a Ride, which is why the
 * Inspectable interface is used instead of inheritance.
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private boolean closed;
    private String inspectionResult;

    public Toilet(String id, String name) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Toilet ID must be digits only: " + id);
        }
        this.id = id;
        this.name = name;
    }

    @Override
    public void closeForInspection() {
        closed = true;
        System.out.println("[Toilet " + id + "] Closed for inspection.");
    }

    @Override
    public void reopen() {
        closed = false;
        System.out.println("[Toilet " + id + "] Reopened after inspection.");
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void recordInspection(String outcome, Staff inspector) {
        inspectionResult = outcome + " (inspected by " + inspector.getName() + ")";
        System.out.println("[Toilet " + id + "] Inspection recorded: " + inspectionResult);
    }

    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Toilet {id=" + id + ", name='" + name + "', closed=" + closed + "}";
    }
}
