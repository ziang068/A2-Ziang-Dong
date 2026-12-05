/**
 * A ride (e.g. roller coaster, merry-go-round).
 * A ride only runs when someone is waiting, and it can be inspected for
 * technical safety, so it implements Inspectable.
 */
public class Ride extends Attraction implements Inspectable {

    public Ride(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    /** A ride refuses to run when its line is empty. */
    @Override
    protected boolean queueAllowsRun() {
        return !getWaiting().isEmpty();
    }

    // ---- Inspectable contract ----------------------------------------------

    @Override
    public void closeForInspection() {
        setClosedForInspection(true);
        System.out.println("[Ride " + getId() + "] Closed for inspection.");
    }

    @Override
    public void reopen() {
        setClosedForInspection(false);
        System.out.println("[Ride " + getId() + "] Reopened after inspection.");
    }

    @Override
    public boolean isClosed() {
        return isClosedForInspection();
    }

    @Override
    public void recordInspection(String outcome, Staff inspector) {
        setInspectionResult(outcome + " (inspected by " + inspector.getName() + ")");
        System.out.println("[Ride " + getId() + "] Inspection recorded: " + getInspectionResult());
    }

    @Override
    public String getInspectionResult() {
        return getInspectionResultInternal();
    }
}
