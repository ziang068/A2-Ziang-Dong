/**
 * A show (e.g. live stage performance).
 * A show goes ahead even when nobody is waiting, so it always allows a
 * cycle on queue grounds. It does not need a technical inspection.
 */
public class Show extends Attraction {

    public Show(String id, String name, int batchSize) {
        super(id, name, batchSize);
    }

    /** A show performs to an empty house, so the queue never blocks it. */
    @Override
    protected boolean queueAllowsRun() {
        return true;
    }
}
