import java.util.ArrayList;

/**
 * RegistrationManager.java
 * 
 * Manages all student party registrations using Core Java's ArrayList.
 * Provides operations to add registrations, search by student name or roll number,
 * retrieve by student ID, and serialize records to JSON.
 */
public class RegistrationManager {
    // List storing all student registrations in memory
    private ArrayList<Registration> registrationList;

    // Constructor initializes the ArrayList and seeds default sample registrations
    public RegistrationManager() {
        this.registrationList = Database.loadRegistrations();
        if (this.registrationList.isEmpty()) {
            seedInitialRegistrations();
            for (Registration registration : registrationList) Database.saveRegistration(registration);
        }
    }

    /**
     * Seeds initial sample registrations matching the frontend defaults.
     */
    private void seedInitialRegistrations() {
        registrationList.add(new Registration(
            "2026-11-15 10:15 AM",
            "STU-101",
            "Aarav Sen",
            "CSE-2023-042",
            "CSE",
            "5th Sem",
            "9830123456",
            "aarav.sen@college.edu",
            "Google Form",
            1,
            "Annual Freshers Welcome Party 2026",
            "Vivekananda Main Auditorium",
            "2026-12-05",
            "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            "Veg Meal",
            300,
            "Paid",
            "TXN-908412",
            "PARTY-FD-2026-841",
            "Unused"
        ));

        registrationList.add(new Registration(
            "2026-11-15 11:02 AM",
            "STU-102",
            "Aarav Sen",
            "CSE-2023-042",
            "CSE",
            "5th Sem",
            "9830123456",
            "aarav.sen@college.edu",
            "Web Portal",
            2,
            "TechFest DJ & Cultural Gala Night",
            "Open Air Amphitheatre",
            "2026-12-15",
            "Street Food Chaat Counter + Special Biryani Dinner Box",
            "Non-Veg Meal",
            350,
            "Pending",
            "-",
            null,
            "Locked"
        ));

        registrationList.add(new Registration(
            "2026-11-15 11:40 AM",
            "STU-103",
            "Sneha Roy",
            "ECE-2023-018",
            "ECE",
            "5th Sem",
            "9831987654",
            "sneha.roy@college.edu",
            "Google Form",
            1,
            "Annual Freshers Welcome Party 2026",
            "Vivekananda Main Auditorium",
            "2026-12-05",
            "Welcome Drink, Gala Dinner Buffet (Veg/Non-Veg/Jain) & Dessert",
            "Jain Meal",
            300,
            "Paid",
            "TXN-908599",
            "PARTY-FD-2026-519",
            "Redeemed"
        ));
    }

    /**
     * Returns all registered student records.
     */
    public ArrayList<Registration> getAllRegistrations() {
        return registrationList;
    }

    /**
     * Adds a new registration to the list.
     */
    public void addRegistration(Registration reg) {
        if (reg != null) {
            Database.saveRegistration(reg);
            // Add to the front so the latest registration shows at the top
            registrationList.add(0, reg);
        }
    }

    /** Returns whether this roll number is already registered for the party. */
    public boolean hasRegistrationForParty(String rollNo, int partyId) {
        if (rollNo == null) return false;
        for (Registration r : registrationList) {
            if (r.getRollNo() != null && r.getRollNo().equalsIgnoreCase(rollNo.trim()) && r.getPartyId() == partyId) return true;
        }
        return false;
    }

    /**
     * Finds a registration by its Student ID (e.g., "STU-101").
     */
    public Registration getRegistrationById(String studentId) {
        if (studentId == null) return null;
        for (Registration r : registrationList) {
            if (studentId.equalsIgnoreCase(r.getStudentId())) {
                return r;
            }
        }
        return null;
    }

    /**
     * Finds a registration by coupon code.
     */
    public Registration getRegistrationByCouponCode(String couponCode) {
        if (couponCode == null) return null;
        for (Registration r : registrationList) {
            if (couponCode.equalsIgnoreCase(r.getCouponCode())) {
                return r;
            }
        }
        return null;
    }

    /**
     * Searches registrations matching student name, roll number, or department.
     */
    public ArrayList<Registration> searchRegistrations(String query) {
        ArrayList<Registration> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return registrationList;
        }
        String q = query.trim().toLowerCase();
        for (Registration r : registrationList) {
            boolean nameMatch = r.getFullName() != null && r.getFullName().toLowerCase().contains(q);
            boolean rollMatch = r.getRollNo() != null && r.getRollNo().toLowerCase().contains(q);
            boolean deptMatch = r.getDepartment() != null && r.getDepartment().toLowerCase().contains(q);
            boolean couponMatch = r.getCouponCode() != null && r.getCouponCode().toLowerCase().contains(q);

            if (nameMatch || rollMatch || deptMatch || couponMatch) {
                results.add(r);
            }
        }
        return results;
    }

    /**
     * Generates a unique Student Registration ID such as "STU-104".
     */
    public String generateNextStudentId() {
        int maxId = 100;
        for (Registration r : registrationList) {
            String sid = r.getStudentId();
            if (sid != null && sid.startsWith("STU-")) {
                try {
                    int num = Integer.parseInt(sid.substring(4).trim());
                    if (num > maxId) {
                        maxId = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "STU-" + (maxId + 1);
    }

    /**
     * Serializes an arbitrary list of registrations into a JSON array string.
     */
    public String registrationsToJson(ArrayList<Registration> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i).toJson());
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Serializes all registrations into a JSON array string.
     */
    public String registrationsToJson() {
        return registrationsToJson(this.registrationList);
    }
}
