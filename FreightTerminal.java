import java.util.ArrayList;

/**
 * The hub that receives packages, packs them into containers,
 * dispatches containers, and produces financial reports.
 */
public class FreightTerminal {

    // TODO M1: These fields are declared but not yet initialised.
    // Your constructor (M2) must initialise them.
    private String terminalName;
    private ArrayList<Package> pendingPackages;
    private ArrayList<Container> activeContainers;
    private ArrayList<Container> dispatchedContainers;

    /**
     * TODO M2: Initialise terminalName and all three ArrayLists.
     */
    public FreightTerminal(String terminalName) {
        // TODO M2
        this.terminalName = terminalName;
        this.pendingPackages = new ArrayList<>();
        this.activeContainers = new ArrayList<>();
        this.dispatchedContainers = new ArrayList<>();
    }

    /**
     * TODO M4: Add a non-null package to pendingPackages.
     */
    public void receivePackage(Package p) {
        // TODO M4
        if (p != null) {
            pendingPackages.add(p);
        }
    }

    /**
     * TODO M4: Return the size of pendingPackages.
     */
    public int getPendingCount() {
        return pendingPackages.size(); // TODO M4
    }

    /**
     * TODO M8: This is the HARD method. Group pending packages by destination.
     *   1. Collect unique destinations in the order they first appear.
     *   2. For each destination, create a new Container (default capacity).
     *   3. Add all pending packages for that destination to the container.
     *   4. Move the container to activeContainers.
     *   5. Clear pendingPackages.
     *   6. Return the number of containers created.
     */
    public int packContainers() {
        ArrayList<String> destinations = new ArrayList<String>();
        for (Package p : pendingPackages) {
            if (!destinations.contains(p.getDestination())) {
                destinations.add(p.getDestination());
            }
        }

        int containersCreated = 0;

        for (String d : destinations) {
            Container newContainer = new Container(d);

            for (Package p : pendingPackages) {
                if (p.getDestination().equals(d)) {
                    newContainer.addPackage(p);
                }
            }
            activeContainers.add(newContainer);
            containersCreated++;
        }

        this.pendingPackages.clear();

        return containersCreated; // TODO M8
    }

    /**
     * TODO M9: Move all activeContainers to dispatchedContainers.
     *   Clear activeContainers. Return the count dispatched.
     */
    public int dispatchAll() {
        int count = activeContainers.size();
        dispatchedContainers.addAll(activeContainers);
        activeContainers.clear();
        return count; // TODO M9
    }

    /**
     * TODO M9: Return the sum of getTotalRevenue() across all
     *   dispatched containers.
     */
    public double getTotalRevenue() {
        double totalRevenue = 0.0;
        for (Container c : dispatchedContainers) {
            totalRevenue += c.getTotalRevenue();
        }
        return totalRevenue; // TODO M9
    }

    /**
     * TODO M9: Return the sum of getPackageCount() across all
     *   dispatched containers.
     */
    public int getTotalPackagesShipped() {
        int totalPackages = 0;
        for (Container c : dispatchedContainers) {
            totalPackages += c.getPackageCount();
        }
        return totalPackages; // TODO M9
    }

    /**
     * TODO M9: Search pending, active containers, and dispatched
     *   containers for a package with the given tracking ID.
     *   Return the Package or null if not found.
     */
    public Package findPackage(String trackingId) {
        for (Package p : pendingPackages) {
            if (p.getTrackingId().equals(trackingId)) {
                return p;
            }
        }
        for (Container c : activeContainers) {
            for (Package p : c.getPackages()) { // assuming getPackages() returns the list
                if (p.getTrackingId().equals(trackingId)) {
                    return p;
                }
            }
        }

        for (Container c : dispatchedContainers) {
            for (Package p : c.getPackages()) {
                if (p.getTrackingId().equals(trackingId)) {
                    return p;
                }
            }
        }
        return null; // TODO M9
    }

    /**
     * Returns the list of active containers (for printing manifests in Driver).
     */
    public ArrayList<Container> getActiveContainers() {
        return activeContainers;
    }

    /**
     * TODO M10: Print the formatted daily report.
     * Format:
     *   === Daily Report: Port of Spain Hub ===
     *   Packages received:  12
     *   Containers packed:  5
     *   Packages shipped:   12
     *   Total revenue:      $3248.50
     *
     *   Revenue by destination:
     *     Trinidad:    $199.50 (3 packages)
     *     Barbados:    $1403.00 (3 packages)
     *     ...
     */
    public void printDailyReport() {
        System.out.println("=== Daily Report: Port of Spain Hub ===");

        int totalPackages = getTotalPackagesShipped();
        System.out.println("Packages received: " + totalPackages);
        System.out.println("Containers packed: " + dispatchedContainers.size());
        System.out.println("Packages shipped: " + totalPackages);
        System.out.printf("Total revenue: $%.2f%n", getTotalRevenue());

        System.out.println("Revenue by destination:");

        for (Container c : dispatchedContainers) {
            String destWithColon = c.getDestination() + ":";

            System.out.printf("  %-12s $%.2f (%d packages)%n", destWithColon, c.getTotalRevenue(), c.getPackageCount());
        }
    }
}
