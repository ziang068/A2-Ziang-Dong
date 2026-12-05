/**
 * A reusable contract for anything the park can inspect for safety.
 * Implemented by otherwise unrelated types (a Ride and a Toilet), so a
 * Staff member can inspect them through one shared idea.
 */
public interface Inspectable {

    /** Close the item so it cannot be used while an inspection runs. */
    void closeForInspection();

    /** Reopen the item once the inspection is finished. */
    void reopen();

    /** @return true if the item is currently closed for inspection. */
    boolean isClosed();

    /**
     * Record the outcome of an inspection.
     *
     * @param outcome  description such as "Passed" or "Fault found"
     * @param inspector the staff member who carried out the inspection
     */
    void recordInspection(String outcome, Staff inspector);

    /** @return the recorded inspection result, or null if not inspected. */
    String getInspectionResult();
}
