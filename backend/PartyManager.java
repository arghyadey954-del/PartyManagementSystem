import java.util.ArrayList;

/**
 * PartyManager.java
 * 
 * Manages the collection of Party events using Core Java's ArrayList.
 * Provides operations to add, retrieve, search, and serialize party events.
 */
public class PartyManager {
    // List storing all party events in memory
    private ArrayList<Party> partyList;

    // Constructor initializes the ArrayList and populates default sample parties
    public PartyManager() {
        this.partyList = Database.loadParties();
        if (this.partyList.isEmpty()) {
            seedInitialParties();
            for (Party party : partyList) Database.saveParty(party);
        }
    }

    /**
     * Seeds initial college party events matching the project defaults.
     */
    private void seedInitialParties() {
        partyList.add(new Party(
            1,
            "Annual Freshers Welcome Party 2026",
            "Vivekananda Main Auditorium",
            "2026-12-05",
            300,
            "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            "linear-gradient(135deg, #1e1b4b, #4f46e5)",
            "bi-balloon-heart-fill"
        ));

        partyList.add(new Party(
            2,
            "TechFest DJ & Cultural Gala Night",
            "Open Air Amphitheatre",
            "2026-12-15",
            350,
            "Street Food Chaat Counter + Special Biryani Dinner Box",
            "linear-gradient(135deg, #b45309, #f59e0b)",
            "bi-music-note-beamed"
        ));

        partyList.add(new Party(
            3,
            "Senior Farewell Banquet 2026",
            "College Banquet & Seminar Hall",
            "2026-12-22",
            400,
            "3-Course Royal Dinner + Mocktail & Pastry Coupon",
            "linear-gradient(135deg, #0f766e, #14b8a6)",
            "bi-stars"
        ));
    }

    /**
     * Returns the complete list of all party events.
     */
    public ArrayList<Party> getAllParties() {
        return partyList;
    }

    /**
     * Adds a new party event to the ArrayList.
     */
    public void addParty(Party party) {
        if (party != null) {
            Database.saveParty(party);
            partyList.add(party);
        }
    }

    /**
     * Finds and returns a Party by its unique integer ID.
     * Uses a simple loop through the ArrayList.
     */
    public Party getPartyById(int id) {
        for (Party p : partyList) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Generates the next available integer ID for a new party event.
     */
    public int getNextPartyId() {
        int maxId = 0;
        for (Party p : partyList) {
            if (p.getId() > maxId) {
                maxId = p.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * Serializes all party events in the ArrayList into a JSON array string.
     */
    public String partiesToJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < partyList.size(); i++) {
            sb.append(partyList.get(i).toJson());
            if (i < partyList.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
