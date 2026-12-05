import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Backs the park up to a plain text file and restores it on restart.
 * One record per line, comma-separated. Missing files and malformed lines
 * are reported and skipped rather than crashing the program. Resources are
 * closed automatically with try-with-resources.
 */
public class ParkBackup {

    private static final String DELIMITER = ",";

    /** Writes every attraction, its operator, waiting line and history. */
    public static void save(Park park, String filename) {
        try (PrintWriter writer = new PrintWriter(filename, StandardCharsets.UTF_8)) {
            for (Attraction a : park.getAttractions().values()) {
                Staff op = a.getOperator();
                String opId = op == null ? "" : op.getId();
                String opName = op == null ? "" : op.getName();
                String opAge = op == null ? "" : String.valueOf(op.getAge());
                String opRole = op == null ? "" : op.getRole();
                String opExp = op == null ? "" : String.valueOf(op.getYearsExperience());

                writer.println("ATTR" + DELIMITER + a.getClass().getSimpleName()
                        + DELIMITER + a.getId() + DELIMITER + a.getName()
                        + DELIMITER + a.getBatchSize() + DELIMITER + a.getCycleCount()
                        + DELIMITER + opId + DELIMITER + opName + DELIMITER + opAge
                        + DELIMITER + opRole + DELIMITER + opExp);

                for (Visitor v : a.getWaiting()) {
                    writer.println("WAIT" + DELIMITER + a.getId() + DELIMITER + v.getId()
                            + DELIMITER + v.getName() + DELIMITER + v.getAge()
                            + DELIMITER + v.getTicketType());
                }
                for (Visitor v : a.getHistory()) {
                    writer.println("HIST" + DELIMITER + a.getId() + DELIMITER + v.getId()
                            + DELIMITER + v.getName() + DELIMITER + v.getAge()
                            + DELIMITER + v.getTicketType());
                }
            }
            System.out.println("[Backup] Park saved successfully to " + filename);
        } catch (IOException e) {
            System.out.println("[Backup] Could not save the park: " + e.getMessage());
        }
    }

    /** Rebuilds a park from the file; a bad line is reported and skipped. */
    public static Park load(String filename) {
        Park park = new Park();
        Map<String, Attraction> byId = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    String[] p = line.split(DELIMITER);
                    switch (p[0]) {
                        case "ATTR" -> parseAttraction(p, park, byId);
                        case "WAIT" -> parseVisitor(p, byId, true);
                        case "HIST" -> parseVisitor(p, byId, false);
                        default -> System.out.println("[Restore] Unknown record skipped: " + line);
                    }
                } catch (Exception e) {
                    System.out.println("[Restore] Malformed line skipped: " + line
                            + " (" + e.getMessage() + ")");
                }
            }
            System.out.println("[Restore] Park loaded successfully from " + filename);
        } catch (IOException e) {
            System.out.println("[Restore] Could not read file " + filename + ": " + e.getMessage());
        }
        return park;
    }

    /** Reconstructs an attraction and its operator from an ATTR record. */
    private static void parseAttraction(String[] p, Park park, Map<String, Attraction> byId) {
        String type = p[1];
        String id = p[2];
        String name = p[3];
        int batchSize = Integer.parseInt(p[4]);
        int cycleCount = Integer.parseInt(p[5]);

        Attraction attraction;
        if (type.equals("Ride")) {
            attraction = new Ride(id, name, batchSize);
        } else {
            attraction = new Show(id, name, batchSize);
        }
        attraction.setCycleCount(cycleCount);
        park.register(attraction);
        byId.put(id, attraction);

        if (!p[6].isBlank()) {
            Staff op = new Staff(p[6], p[7], Integer.parseInt(p[8]), p[9], Integer.parseInt(p[10]));
            attraction.assignOperator(op);
        }
    }

    /** Reconstructs a visitor and places it in the waiting line or history. */
    private static void parseVisitor(String[] p, Map<String, Attraction> byId, boolean waiting) {
        String attractionId = p[1];
        Attraction attraction = byId.get(attractionId);
        if (attraction == null) {
            System.out.println("[Restore] Visitor references unknown attraction " + attractionId);
            return;
        }
        Visitor v = new Visitor(p[2], p[3], Integer.parseInt(p[4]), p[5]);
        if (waiting) {
            attraction.getWaiting().offer(v);
        } else {
            attraction.getHistory().add(v);
        }
    }
}
