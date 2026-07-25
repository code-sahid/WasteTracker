public class Admin extends User implements Reportable {

    public Admin(String name, String id, String password) {
        super(name, id, password);
    }

    // Method overriding (polymorphism)
    @Override
    public String getRole() {
        return "Admin";
    }

    // Interface method implementation - builds a real report from live system data
    @Override
    public String generateReport() {
        int totalHouseholds = 0;
        int totalEntries = Main.entryCount;
        double totalKg = 0;
        double plasticKg = 0;
        double paperKg = 0;
        double metalKg = 0;

        for (int i = 0; i < Main.userCount; i++) {
            if (Main.users[i] instanceof Household) {
                totalHouseholds++;
            }
        }

        for (int i = 0; i < Main.entryCount; i++) {
            WasteEntry e = Main.entries[i];
            totalKg += e.getAmount();

            if (e.getCategory().equals("plastic")) {
                plasticKg += e.getAmount();
            } else if (e.getCategory().equals("paper")) {
                paperKg += e.getAmount();
            } else if (e.getCategory().equals("metal")) {
                metalKg += e.getAmount();
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("=== ADMIN SYSTEM REPORT ===\n");
        report.append("Registered households: ").append(totalHouseholds).append("\n");
        report.append("Total entries logged: ").append(totalEntries).append("\n");
        report.append("Total waste collected: ").append(totalKg).append(" kg\n");
        report.append("  - Plastic: ").append(plasticKg).append(" kg\n");
        report.append("  - Paper: ").append(paperKg).append(" kg\n");
        report.append("  - Metal: ").append(metalKg).append(" kg");

        return report.toString();
    }
}
