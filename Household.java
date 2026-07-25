public class Household extends User implements Reportable {

    private double totalCollected;

    public Household(String name, String id, String password) {
        super(name, id, password);
        this.totalCollected = 0.0;
    }

    public double getTotalCollected() {
        return totalCollected;
    }

    public void setTotalCollected(double totalCollected) {
        this.totalCollected = totalCollected;
    }

    public void addToTotal(double amount) {
        this.totalCollected += amount;
    }

    // Method overriding (polymorphism)
    @Override
    public String getRole() {
        return "Household";
    }

    // Interface method implementation - different behaviour from Admin's version
    @Override
    public String generateReport() {
        return "=== HOUSEHOLD REPORT (" + getName() + ") ===\nTotal recyclables collected: "
                + totalCollected + " kg";
    }
}
