/**
 * Party.java
 * 
 * Represents a college party event in the Party Management System.
 * Stores event details such as title, venue, date, fee, and catering menu.
 */
public class Party {
    // Attributes
    private int id;
    private String title;
    private String venue;
    private String date;
    private int fee;
    private String menu;
    private String banner;
    private String icon;

    // Default Constructor
    public Party() {
    }

    // Constructor with essential fields
    public Party(int id, String title, String venue, String date, int fee, String menu) {
        this.id = id;
        this.title = title;
        this.venue = venue;
        this.date = date;
        this.fee = fee;
        this.menu = menu;
        this.banner = "linear-gradient(135deg, #1e1b4b, #4f46e5)";
        this.icon = "bi-balloon-heart-fill";
    }

    // Full Parameterized Constructor
    public Party(int id, String title, String venue, String date, int fee, String menu, String banner, String icon) {
        this.id = id;
        this.title = title;
        this.venue = venue;
        this.date = date;
        this.fee = fee;
        this.menu = menu;
        this.banner = (banner != null && !banner.isEmpty()) ? banner : "linear-gradient(135deg, #1e1b4b, #4f46e5)";
        this.icon = (icon != null && !icon.isEmpty()) ? icon : "bi-balloon-heart-fill";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getFee() {
        return fee;
    }

    public void setFee(int fee) {
        this.fee = fee;
    }

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public String getBanner() {
        return banner;
    }

    public void setBanner(String banner) {
        this.banner = banner;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    /**
     * Converts the Party object into a JSON formatted string.
     */
    public String toJson() {
        return "{"
                + "\"id\":" + id + ","
                + "\"title\":\"" + escapeJson(title) + "\","
                + "\"venue\":\"" + escapeJson(venue) + "\","
                + "\"date\":\"" + escapeJson(date) + "\","
                + "\"fee\":" + fee + ","
                + "\"menu\":\"" + escapeJson(menu) + "\","
                + "\"banner\":\"" + escapeJson(banner) + "\","
                + "\"icon\":\"" + escapeJson(icon) + "\""
                + "}";
    }

    /**
     * Helper method to safely escape characters for JSON formatting.
     */
    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return "Party [ID=" + id + ", Title=" + title + ", Fee=₹" + fee + "]";
    }
}
