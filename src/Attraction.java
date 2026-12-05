import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract base for every attraction (ride or show).
 * Holds the shared state and behaviour once: identifier, name, operator,
 * waiting line, visit history, batch size and cycle count. Subclasses supply
 * their own rule for whether a cycle may run.
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    /** Maximum visitors admitted in one cycle. */
    private final int batchSize;
    private Staff operator;

    /** FIFO waiting line: first to arrive is first to be served. */
    private final Queue<Visitor> waiting = new LinkedList<>();
    /** Everyone this attraction has served (repeats are allowed). */
    private final List<Visitor> history = new ArrayList<>();

    private int cycleCount;
    private boolean closedForInspection;
    private String inspectionResult;

    /**
     * Constructs an attraction.
     *
     * @param id        unique attraction identifier
     * @param name      attraction name
     * @param batchSize visitors admitted per cycle (positive)
     */
    public Attraction(String id, String name, int batchSize) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Attraction ID must be digits only: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name cannot be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive: " + batchSize);
        }
        this.id = id;
        this.name = name;
        this.batchSize = batchSize;
    }

    // ---- Operator management ------------------------------------------------

    /** Assigns the staff member who operates this attraction. */
    public void assignOperator(Staff staff) {
        this.operator = staff;
        System.out.println("[Attraction " + id + "] Operator assigned: " + staff);
    }

    /** Removes the current operator. */
    public void removeOperator() {
        System.out.println("[Attraction " + id + "] Operator removed: " + operator);
        this.operator = null;
    }

    // ---- Part 3: waiting line -----------------------------------------------

    /** Adds a visitor to the back of the waiting line. */
    public void addToLine(Visitor visitor) {
        waiting.offer(visitor);
        System.out.println("[Line " + id + "] " + visitor.getName()
                + " joined the waiting line. Queue size: " + waiting.size());
    }

    /** Removes and returns the visitor at the front of the line. */
    public Visitor removeNextVisitor() {
        Visitor next = waiting.poll();
        if (next == null) {
            System.out.println("[Line " + id + "] Cannot serve: the waiting line is empty.");
        } else {
            System.out.println("[Line " + id + "] " + next.getName()
                    + " is next and is removed from the line.");
        }
        return next;
    }

    /** Prints every waiting visitor in arrival order. */
    public void displayWaitingLine() {
        System.out.println("[Line " + id + "] Waiting visitors (" + waiting.size() + "):");
        if (waiting.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor v : waiting) {
            System.out.println("    " + position + ". " + v);
            position++;
        }
    }

    // ---- Part 4: visit history ----------------------------------------------

    /** Records that a visitor has been served. */
    public void addToHistory(Visitor visitor) {
        history.add(visitor);
    }

    /** @return true if the visitor already appears in the history. */
    public boolean containsVisitor(Visitor visitor) {
        return history.contains(visitor);
    }

    /** @return how many visitors are recorded in the history. */
    public int historyCount() {
        return history.size();
    }

    /** Prints the history in the order visitors were served. */
    public void displayHistory() {
        System.out.println("[History " + id + "] Served visitors (" + history.size() + "):");
        if (history.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor v : history) {
            System.out.println("    - " + v);
        }
    }

    /** Prints the history ordered by age (natural Comparable order). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("[History " + id + "] Ordered by age:");
        for (Visitor v : sorted) {
            System.out.println("    - " + v);
        }
    }

    /** Prints the history ordered by name, then age for ties. */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        sorted.sort(new VisitorNameComparator());
        System.out.println("[History " + id + "] Ordered by name then age:");
        for (Visitor v : sorted) {
            System.out.println("    - " + v);
        }
    }

    // ---- Part 5: operating a cycle ------------------------------------------

    /** Subclass rule: whether the queue state allows this kind to run. */
    protected abstract boolean queueAllowsRun();

    /**
     * Runs one cycle. Shared machinery lives here; the queue rule is supplied
     * by the subclass. Refuses and reports a reason when it cannot run.
     *
     * @return number of visitors served in this cycle (0 if it refused).
     */
    public final int runCycle() {
        if (closedForInspection) {
            System.out.println("[Cycle " + id + "] Refused: closed for inspection.");
            return 0;
        }
        if (operator == null) {
            System.out.println("[Cycle " + id + "] Refused: no operator assigned.");
            return 0;
        }
        if (!queueAllowsRun()) {
            System.out.println("[Cycle " + id + "] Refused: nobody is waiting.");
            return 0;
        }

        int served = 0;
        while (served < batchSize && !waiting.isEmpty()) {
            Visitor v = waiting.poll();
            history.add(v);
            served++;
            System.out.println("[Cycle " + id + "] Admitted " + v.getName()
                    + " to the attraction.");
        }
        cycleCount++;
        System.out.println("[Cycle " + id + "] Cycle completed: served " + served
                + " visitor(s). Total cycles: " + cycleCount);
        return served;
    }

    // ---- Inspection state (used only by inspectable attractions) ------------

    protected void setClosedForInspection(boolean closed) {
        this.closedForInspection = closed;
    }

    protected boolean isClosedForInspection() {
        return closedForInspection;
    }

    protected void setInspectionResult(String result) {
        this.inspectionResult = result;
    }

    protected String getInspectionResultInternal() {
        return inspectionResult;
    }

    // ---- Getters ------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    /** Restores the cycle count after a backup is loaded. */
    public void setCycleCount(int cycleCount) {
        this.cycleCount = cycleCount;
    }

    public Queue<Visitor> getWaiting() {
        return waiting;
    }

    public List<Visitor> getHistory() {
        return history;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " {id=" + id + ", name='" + name
                + "', batchSize=" + batchSize + ", cycles=" + cycleCount
                + ", waiting=" + waiting.size() + ", served=" + history.size() + "}";
    }
}
