/*
 * PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System
 *
 * Submission details (fill in before submitting):
 *   MySCU username : ziangdong  (rename the project folder to A2-<username>)
 *   GitHub repo    : <paste your private repository link here>
 *   Video link     : <paste your OneDrive shareable link here>
 *   WakaTime report: attached separately as A2-<username>-WakaTime.[png/jpg/pdf]
 *
 * GenAI declaration (keep the statement that applies to you):
 *   [ ] I acknowledge that I have not knowingly used GenAI to complete this assessment.
 *   [ ] I acknowledge that I have used Generative AI tools to complete this assessment
 *       in accordance with the conditions outlined in the Assessment Brief. I used
 *       <tool name> to <describe how it was used, e.g. check grammar / organise structure>.
 */

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstration entry point. The main method is split into eight logical
 * sections matching Parts 1-8 of the assessment brief.
 */
public class AssignmentTwo {

    public static void main(String[] args) {

        // ------------------------------------------------------------------
        // Part 1 - Modelling the park's people
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 1: People =====");
        Staff anna = new Staff("1", "Anna Reed", 34, "Ride Operator", 6);
        Visitor v1 = new Visitor("101", "Liam Chen", 12, "Child");
        Visitor v2 = new Visitor("102", "Mia Wong", 25, "Adult");
        Visitor v3 = new Visitor("103", "Noah Kim", 8, "Child");
        Visitor v4 = new Visitor("104", "Zoe Tan", 40, "Senior");

        System.out.println(anna);
        System.out.println(v1);
        System.out.println(v2);
        System.out.println(v3);
        System.out.println(v4);

        List<Visitor> visitors = new ArrayList<>(List.of(v1, v2, v3, v4));
        Collections.sort(visitors); // natural order: age
        System.out.println("Visitors ordered by age: " + visitors);

        // ------------------------------------------------------------------
        // Part 2 - Modelling the park's attractions
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 2: Attractions =====");
        Ride coaster = new Ride("201", "Thunder Coaster", 3);
        Show magicShow = new Show("301", "Magic Stage", 4);
        Toilet plazaToilet = new Toilet("401", "Main Plaza Toilet");

        coaster.assignOperator(anna);
        coaster.removeOperator();
        coaster.assignOperator(anna);

        Staff inspector = new Staff("2", "Ben Cole", 41, "Safety Officer", 10);
        inspector.performInspection(coaster, "Passed: all restraints secure");
        inspector.performInspection(plazaToilet, "Passed: clean and stocked");

        System.out.println("Coaster inspection result: " + ((Ride) coaster).getInspectionResult());
        System.out.println("Toilet inspection result: " + plazaToilet.getInspectionResult());
        System.out.println(magicShow + " (shows are not inspected)");

        // ------------------------------------------------------------------
        // Part 3 - The waiting line
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 3: Waiting line =====");
        Ride logFlume = new Ride("202", "Log Flume", 2);
        logFlume.assignOperator(anna);
        logFlume.addToLine(v1);
        logFlume.addToLine(v2);
        logFlume.addToLine(v3);
        logFlume.displayWaitingLine();
        logFlume.removeNextVisitor();
        logFlume.displayWaitingLine();

        // ------------------------------------------------------------------
        // Part 4 - The visit history
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 4: Visit history =====");
        Show comedy = new Show("302", "Comedy Stage", 3);
        comedy.addToHistory(v2);
        comedy.addToHistory(v4);
        comedy.addToHistory(v1);

        Visitor stranger = new Visitor("999", "Stranger Lee", 30, "Adult");
        System.out.println("History contains Mia? " + comedy.containsVisitor(v2));
        System.out.println("History contains stranger? " + comedy.containsVisitor(stranger));
        System.out.println("History count: " + comedy.historyCount());
        comedy.displayHistory();
        comedy.displayHistoryByAge();
        comedy.displayHistoryByNameThenAge();

        // ------------------------------------------------------------------
        // Part 5 - Operating an attraction
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 5: Operating cycles =====");
        Ride bumperCars = new Ride("203", "Bumper Cars", 2);
        bumperCars.assignOperator(anna);
        bumperCars.addToLine(v1);
        bumperCars.addToLine(v2);
        bumperCars.addToLine(v3);
        System.out.println("Before - waiting: " + bumperCars.getWaiting().size()
                + ", served: " + bumperCars.historyCount()
                + ", cycles: " + bumperCars.getCycleCount());
        bumperCars.runCycle();
        bumperCars.runCycle();
        System.out.println("After - waiting: " + bumperCars.getWaiting().size()
                + ", served: " + bumperCars.historyCount()
                + ", cycles: " + bumperCars.getCycleCount());

        // Ride refuses: empty queue
        bumperCars.runCycle();
        // Ride refuses: closed for inspection (held closed while trying to run)
        ((Ride) bumperCars).closeForInspection();
        bumperCars.runCycle();
        ((Ride) bumperCars).reopen();
        // Inspection itself: close, record outcome, reopen
        inspector.performInspection(bumperCars, "Passed: brakes checked");

        // Show runs to an empty house
        Show emptyShow = new Show("303", "Night Cabaret", 3);
        emptyShow.assignOperator(anna);
        System.out.println("Show queue before: " + emptyShow.getWaiting().size());
        emptyShow.runCycle();

        // ------------------------------------------------------------------
        // Part 6 - Managing the park
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 6: Managing the park =====");
        Park park = new Park();
        park.register(bumperCars);
        park.register(comedy);
        park.register(emptyShow);

        Attraction lookedUp = park.findById("302");
        System.out.println("Looked up: " + lookedUp);
        park.reportSeatsPerAttraction();
        System.out.println("Distinct visitors admitted across the park: " + park.distinctVisitors());

        // ------------------------------------------------------------------
        // Part 7 - Backing up and restoring the park
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 7: Backup and restore =====");
        Park backupPark = new Park();
        Ride backupRide = new Ride("210", "Backup Coaster", 2);
        Show backupShow = new Show("310", "Backup Show", 3);
        backupRide.assignOperator(anna);
        backupShow.assignOperator(inspector);
        backupRide.addToLine(v1);
        backupRide.addToLine(v2);
        backupRide.addToHistory(v4);
        backupShow.addToLine(v3);
        backupShow.addToHistory(v2);
        backupShow.addToHistory(v1);
        backupPark.register(backupRide);
        backupPark.register(backupShow);

        ParkBackup.save(backupPark, "park_backup.txt");
        Park restored = ParkBackup.load("park_backup.txt");

        compareParks(backupPark, restored);

        // Missing file
        ParkBackup.load("does_not_exist.txt");

        // Corrupt file: one bad line among no valid records
        try (java.io.PrintWriter bad = new java.io.PrintWriter("corrupt_backup.txt", StandardCharsets.UTF_8)) {
            bad.println("ATTR,NotARide,bad-id,Broken,two,1");
            bad.println("HIST,210,abc,Bad Visitor,not-a-number,Adult");
        } catch (java.io.IOException e) {
            System.out.println("Could not write corrupt file: " + e.getMessage());
        }
        ParkBackup.load("corrupt_backup.txt");

        // ------------------------------------------------------------------
        // Part 8 - Running the park concurrently
        // ------------------------------------------------------------------
        System.out.println("\n===== PART 8: Concurrent operation =====");
        Park concurrentPark = new Park();
        Ride concurrentRide = new Ride("220", "Race Coaster", 2);
        Show concurrentShow = new Show("320", "Live Band", 3);
        concurrentRide.assignOperator(anna);
        concurrentShow.assignOperator(inspector);
        concurrentRide.addToLine(v1);
        concurrentRide.addToLine(v2);
        concurrentRide.addToLine(v3);
        concurrentShow.addToLine(v4);
        concurrentPark.register(concurrentRide);
        concurrentPark.register(concurrentShow);

        AtomicInteger parkTotal = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<Integer>> results = new ArrayList<>();

        for (Attraction a : concurrentPark.getAttractions().values()) {
            results.add(pool.submit(() -> {
                int served = a.runCycle();
                parkTotal.addAndGet(served);
                return served;
            }));
        }

        pool.shutdown();
        try {
            pool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Waiting for tasks was interrupted.");
        }

        int totalFromFutures = 0;
        for (Future<Integer> f : results) {
            try {
                totalFromFutures += f.get();
            } catch (Exception e) {
                System.out.println("Task result unavailable: " + e.getMessage());
            }
        }
        System.out.println("Visitors served per task (future sum): " + totalFromFutures);
        System.out.println("Park-wide concurrent total: " + parkTotal.get());
    }

    /** Compares operator, waiting size and history size between two parks. */
    private static void compareParks(Park original, Park restored) {
        System.out.println("Comparing original and restored park:");
        for (Attraction originalA : original.getAttractions().values()) {
            Attraction restoredA = restored.findById(originalA.getId());
            if (restoredA == null) {
                System.out.println("    Missing after restore: " + originalA.getId());
                continue;
            }
            boolean operatorMatch;
            if (originalA.getOperator() == null && restoredA.getOperator() == null) {
                operatorMatch = true;
            } else if (originalA.getOperator() != null && restoredA.getOperator() != null) {
                operatorMatch = originalA.getOperator().getId().equals(restoredA.getOperator().getId());
            } else {
                operatorMatch = false;
            }
            System.out.println("    " + originalA.getName()
                    + " | waiting " + originalA.getWaiting().size() + "->" + restoredA.getWaiting().size()
                    + " | history " + originalA.getHistory().size() + "->" + restoredA.getHistory().size()
                    + " | operator match: " + operatorMatch);
        }
    }
}
