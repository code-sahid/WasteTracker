import java.util.Scanner;
import java.time.LocalDate;

public class Main {

    // Fixed-size arrays with counters instead of ArrayList
    static User[] users = new User[20];
    static int userCount = 0;

    static WasteEntry[] entries = new WasteEntry[100];
    static int entryCount = 0;

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Seed one default Admin account
        users[userCount] = new Admin("System Admin", "admin", "admin123");
        userCount++;

        boolean running = true;

        while (running) {
            System.out.println("\n===== NEIGHBORHOOD WASTE COLLECTION TRACKER =====");
            System.out.println("1. Login");
            System.out.println("2. Register (Household)");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.print("Are you sure you want to exit? (y/n): ");
                    String confirm = sc.nextLine().trim().toLowerCase();
                    if (confirm.equals("y")) {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // Registration
    static void register() {
        System.out.print("Enter your name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty. Registration cancelled.");
            return;
        }

        System.out.print("Choose an ID (username): ");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("ID cannot be empty. Registration cancelled.");
            return;
        }

        if (findUser(id) != null) {
            System.out.println("That ID is already taken. Try again.");
            return;
        }

        System.out.print("Choose a password: ");
        String password = sc.nextLine().trim();
        if (password.isEmpty()) {
            System.out.println("Password cannot be empty. Registration cancelled.");
            return;
        }

        if (userCount >= users.length) {
            System.out.println("User limit reached. Cannot register more accounts.");
            return;
        }

        users[userCount] = new Household(name, id, password);
        userCount++;
        System.out.println("Registration successful! You can now log in.");
    }

    //  Login
    static void login() {
        System.out.print("Enter ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        User user = findUser(id);

        if (user == null || !user.getPassword().equals(password)) {
            System.out.println("Invalid ID or password.");
            return;
        }

        System.out.println("Login successful. Welcome, " + user.getName() + " (" + user.getRole() + ")");

        // Polymorphism: behaviour depends on actual object type, accessed via User reference
        if (user instanceof Admin) {
            adminMenu((Admin) user);
        } else if (user instanceof Household) {
            householdMenu((Household) user);
        }
    }

    static User findUser(String id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getId().equals(id)) {
                return users[i];
            }
        }
        return null;
    }

    // Household menu
    static void householdMenu(Household household) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Household Menu (" + household.getName() + ") ---");
            System.out.println("1. Log recyclables collected");
            System.out.println("2. View my entries");
            System.out.println("3. Update my entry");
            System.out.println("4. Generate my report");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    logWaste(household);
                    break;
                case 2:
                    viewMyEntries(household);
                    break;
                case 3:
                    updateMyEntry(household);
                    break;
                case 4:
                    // Calling through the Reportable interface reference
                    Reportable r = household;
                    System.out.println(r.generateReport());
                    break;
                case 5:
                    loggedIn = false;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    static void logWaste(Household household) {
        if (entryCount >= entries.length) {
            System.out.println("Storage limit reached. Cannot log more entries.");
            return;
        }

        System.out.println("Category (plastic / paper / metal): ");
        String category = sc.nextLine().trim().toLowerCase();

        if (!category.equals("plastic") && !category.equals("paper") && !category.equals("metal")) {
            System.out.println("Invalid category. Entry cancelled.");
            return;
        }

        System.out.print("Amount collected (kg): ");
        String amountInput = sc.nextLine().trim();
        double amount;

        try {
            amount = Double.parseDouble(amountInput);
            if (amount <= 0) {
                System.out.println("Amount must be greater than zero. Entry cancelled.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Entry cancelled.");
            return;
        }

        String date = LocalDate.now().toString();

        entries[entryCount] = new WasteEntry(household.getName(), category, amount, date);
        entryCount++;

        household.addToTotal(amount);
        System.out.println("Entry logged successfully on " + date + ".");
    }

    static void viewMyEntries(Household household) {
        System.out.println("\n--- Your Waste Entries ---");
        boolean found = false;

        for (int i = 0; i < entryCount; i++) {
            if (entries[i].getHouseholdName().equals(household.getName())) {
                System.out.println(entries[i].getDate() + " | " + entries[i].getCategory()
                        + " | " + entries[i].getAmount() + " kg");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No entries logged yet.");
        }
    }

    static void updateMyEntry(Household household) {
        // Build a list of array indexes that belong to this household only
        int[] myIndexes = new int[entryCount];
        int myCount = 0;

        System.out.println("\n--- Your Waste Entries ---");
        for (int i = 0; i < entryCount; i++) {
            if (entries[i].getHouseholdName().equals(household.getName())) {
                myIndexes[myCount] = i;
                System.out.println((myCount + 1) + ". " + entries[i].getDate() + " | "
                        + entries[i].getCategory() + " | " + entries[i].getAmount() + " kg");
                myCount++;
            }
        }

        if (myCount == 0) {
            System.out.println("No entries logged yet.");
            return;
        }

        System.out.print("Enter the number of the entry to update: ");
        int choice = readInt();

        if (choice < 1 || choice > myCount) {
            System.out.println("Invalid entry number. Update cancelled.");
            return;
        }

        int targetIndex = myIndexes[choice - 1];
        WasteEntry entry = entries[targetIndex];

        System.out.print("New category (plastic / paper / metal): ");
        String category = sc.nextLine().trim().toLowerCase();
        if (!category.equals("plastic") && !category.equals("paper") && !category.equals("metal")) {
            System.out.println("Invalid category. Update cancelled.");
            return;
        }

        System.out.print("New amount (kg): ");
        String amountInput = sc.nextLine().trim();
        double newAmount;
        try {
            newAmount = Double.parseDouble(amountInput);
            if (newAmount <= 0) {
                System.out.println("Amount must be greater than zero. Update cancelled.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Update cancelled.");
            return;
        }

        // Adjust the household's running total: remove old amount, add new amount
        household.addToTotal(-entry.getAmount());
        household.addToTotal(newAmount);

        entry.setCategory(category);
        entry.setAmount(newAmount);
        System.out.println("Entry updated successfully.");
    }

    //  Admin menu
    static void adminMenu(Admin admin) {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View all entries");
            System.out.println("2. View totals per household");
            System.out.println("3. Show most active contributor");
            System.out.println("4. Update an entry");
            System.out.println("5. Delete an entry");
            System.out.println("6. Generate system report");
            System.out.println("7. Logout");
            System.out.print("Choose an option: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    viewAllEntries();
                    break;
                case 2:
                    viewTotalsPerHousehold();
                    break;
                case 3:
                    showMostActiveContributor();
                    break;
                case 4:
                    updateAnyEntry();
                    break;
                case 5:
                    deleteEntry();
                    break;
                case 6:
                    Reportable r = admin;
                    System.out.println(r.generateReport());
                    break;
                case 7:
                    loggedIn = false;
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    static void viewAllEntries() {
        if (entryCount == 0) {
            System.out.println("No entries recorded yet.");
            return;
        }

        System.out.println("\n--- All Waste Entries ---");
        for (int i = 0; i < entryCount; i++) {
            System.out.println(entries[i].getDate() + " | " + entries[i].getHouseholdName()
                    + " | " + entries[i].getCategory() + " | " + entries[i].getAmount() + " kg");
        }
    }

    static void viewTotalsPerHousehold() {
        // Track distinct household names and totals using simple parallel arrays
        String[] names = new String[userCount];
        double[] totals = new double[userCount];
        int distinctCount = 0;

        for (int i = 0; i < entryCount; i++) {
            String hName = entries[i].getHouseholdName();
            boolean matched = false;

            for (int j = 0; j < distinctCount; j++) {
                if (names[j].equals(hName)) {
                    totals[j] += entries[i].getAmount();
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                names[distinctCount] = hName;
                totals[distinctCount] = entries[i].getAmount();
                distinctCount++;
            }
        }

        if (distinctCount == 0) {
            System.out.println("No entries recorded yet.");
            return;
        }

        System.out.println("\n--- Totals Per Household ---");
        for (int i = 0; i < distinctCount; i++) {
            System.out.println(names[i] + ": " + totals[i] + " kg");
        }
    }

    static void showMostActiveContributor() {
        if (entryCount == 0) {
            System.out.println("No entries recorded yet.");
            return;
        }

        String[] names = new String[userCount];
        double[] totals = new double[userCount];
        int distinctCount = 0;

        for (int i = 0; i < entryCount; i++) {
            String hName = entries[i].getHouseholdName();
            boolean matched = false;

            for (int j = 0; j < distinctCount; j++) {
                if (names[j].equals(hName)) {
                    totals[j] += entries[i].getAmount();
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                names[distinctCount] = hName;
                totals[distinctCount] = entries[i].getAmount();
                distinctCount++;
            }
        }

        int topIndex = 0;
        for (int i = 1; i < distinctCount; i++) {
            if (totals[i] > totals[topIndex]) {
                topIndex = i;
            }
        }

        System.out.println("\nMost active contributor: " + names[topIndex]
                + " with " + totals[topIndex] + " kg collected.");
    }

    static void updateAnyEntry() {
        if (entryCount == 0) {
            System.out.println("No entries recorded yet.");
            return;
        }

        System.out.println("\n--- All Waste Entries ---");
        for (int i = 0; i < entryCount; i++) {
            System.out.println((i + 1) + ". " + entries[i].getDate() + " | " + entries[i].getHouseholdName()
                    + " | " + entries[i].getCategory() + " | " + entries[i].getAmount() + " kg");
        }

        System.out.print("Enter the number of the entry to update: ");
        int choice = readInt();

        if (choice < 1 || choice > entryCount) {
            System.out.println("Invalid entry number. Update cancelled.");
            return;
        }

        WasteEntry entry = entries[choice - 1];

        System.out.print("New category (plastic / paper / metal): ");
        String category = sc.nextLine().trim().toLowerCase();
        if (!category.equals("plastic") && !category.equals("paper") && !category.equals("metal")) {
            System.out.println("Invalid category. Update cancelled.");
            return;
        }

        System.out.print("New amount (kg): ");
        String amountInput = sc.nextLine().trim();
        double newAmount;
        try {
            newAmount = Double.parseDouble(amountInput);
            if (newAmount <= 0) {
                System.out.println("Amount must be greater than zero. Update cancelled.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Update cancelled.");
            return;
        }

        // Keep the matching household's running total in sync with the edited entry
        Household owner = findHouseholdByName(entry.getHouseholdName());
        if (owner != null) {
            owner.addToTotal(-entry.getAmount());
            owner.addToTotal(newAmount);
        }

        entry.setCategory(category);
        entry.setAmount(newAmount);
        System.out.println("Entry updated successfully.");
    }

    static void deleteEntry() {
        if (entryCount == 0) {
            System.out.println("No entries recorded yet.");
            return;
        }

        System.out.println("\n--- All Waste Entries ---");
        for (int i = 0; i < entryCount; i++) {
            System.out.println((i + 1) + ". " + entries[i].getDate() + " | " + entries[i].getHouseholdName()
                    + " | " + entries[i].getCategory() + " | " + entries[i].getAmount() + " kg");
        }

        System.out.print("Enter the number of the entry to delete: ");
        int choice = readInt();

        if (choice < 1 || choice > entryCount) {
            System.out.println("Invalid entry number. Deletion cancelled.");
            return;
        }

        int targetIndex = choice - 1;
        WasteEntry entry = entries[targetIndex];

        // Keep the matching household's running total in sync with the removed entry
        Household owner = findHouseholdByName(entry.getHouseholdName());
        if (owner != null) {
            owner.addToTotal(-entry.getAmount());
        }

        // Shift every later entry down by one slot to close the gap left by the deleted entry
        for (int i = targetIndex; i < entryCount - 1; i++) {
            entries[i] = entries[i + 1];
        }
        entries[entryCount - 1] = null;
        entryCount--;

        System.out.println("Entry deleted successfully.");
    }

    static Household findHouseholdByName(String name) {
        for (int i = 0; i < userCount; i++) {
            if (users[i] instanceof Household && users[i].getName().equals(name)) {
                return (Household) users[i];
            }
        }
        return null;
    }

    // Input helper with exception handling
    static int readInt() {
        String input = sc.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1; // will fall into "Invalid option" in the calling menu
        }
    }
}
