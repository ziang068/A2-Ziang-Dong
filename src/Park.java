import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole park: all attractions and the park-wide visitor tally.
 * A HashMap looks an attraction up directly by its identifier; a HashSet
 * counts distinct visitors across the day without duplicates.
 */
public class Park {

    /** Maps attraction ID -> attraction, for single-step lookup by ID. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /**
     * Registers an attraction in the park.
     *
     * @param attraction attraction to register
     */
    public void register(Attraction attraction) {
        attractions.put(attraction.getId(), attraction);
        System.out.println("[Park] Registered " + attraction);
    }

    /**
     * Finds an attraction directly by its identifier.
     *
     * @param id attraction identifier
     * @return the attraction, or null if none matches
     */
    public Attraction findById(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("[Park] No attraction found with ID " + id);
        } else {
            System.out.println("[Park] Looked up ID " + id + " -> " + found.getName());
        }
        return found;
    }

    /**
     * Counts "seats" served by one attraction: repeats on the same attraction
     * count again, so this is simply the size of that attraction's history.
     */
    public int seatsServed(Attraction attraction) {
        return attraction.historyCount();
    }

    /**
     * Counts distinct visitors admitted across the whole park. A visitor who
     * attended several attractions is counted only once, thanks to the Set
     * and the Visitor equals/hashCode based on ID.
     */
    public int distinctVisitors() {
        Set<Visitor> unique = new HashSet<>();
        for (Attraction a : attractions.values()) {
            unique.addAll(a.getHistory());
        }
        return unique.size();
    }

    /** Prints the seats served by every registered attraction. */
    public void reportSeatsPerAttraction() {
        System.out.println("[Park] Seats served per attraction:");
        for (Attraction a : attractions.values()) {
            System.out.println("    " + a.getName() + " (ID " + a.getId() + "): "
                    + seatsServed(a) + " seat(s), " + a.getCycleCount() + " cycle(s)");
        }
    }

    public Map<String, Attraction> getAttractions() {
        return attractions;
    }
}
