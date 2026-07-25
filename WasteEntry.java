public class WasteEntry {

    private String householdName;
    private String category;
    private double amount;
    private String date;

    public WasteEntry(String householdName, String category, double amount, String date) {
        this.householdName = householdName;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getHouseholdName() {
        return householdName;
    }

    public void setHouseholdName(String householdName) {
        this.householdName = householdName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
