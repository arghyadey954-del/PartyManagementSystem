/**
 * Registration.java
 * 
 * Represents a student's registration for a specific college party.
 * Holds complete registration data, meal preference, payment status,
 * and associated food coupon details.
 */
public class Registration {
    // Attributes
    private String timestamp;
    private String studentId;
    private String fullName;
    private String rollNo;
    private String department;
    private String semester;
    private String phone;
    private String email;
    private String source;
    private int partyId;
    private String partyTitle;
    private String venue;
    private String date;
    private String menu;
    private String mealType;
    private int fee;
    private String paymentStatus;
    private String txnId;
    private String couponCode;
    private String foodStatus;

    // Default Constructor
    public Registration() {
    }

    // Parameterized Constructor
    public Registration(String timestamp, String studentId, String fullName, String rollNo,
                        String department, String semester, String phone, String email,
                        String source, int partyId, String partyTitle, String venue,
                        String date, String menu, String mealType, int fee,
                        String paymentStatus, String txnId, String couponCode, String foodStatus) {
        this.timestamp = timestamp;
        this.studentId = studentId;
        this.fullName = fullName;
        this.rollNo = rollNo;
        this.department = department;
        this.semester = semester;
        this.phone = phone;
        this.email = email;
        this.source = (source != null && !source.isEmpty()) ? source : "Web Portal";
        this.partyId = partyId;
        this.partyTitle = partyTitle;
        this.venue = venue;
        this.date = date;
        this.menu = menu;
        this.mealType = mealType;
        this.fee = fee;
        this.paymentStatus = (paymentStatus != null) ? paymentStatus : "Pending";
        this.txnId = (txnId != null) ? txnId : "-";
        this.couponCode = couponCode;
        this.foodStatus = (foodStatus != null) ? foodStatus : "Locked";
    }

    // Getters and Setters
    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getPartyId() {
        return partyId;
    }

    public void setPartyId(int partyId) {
        this.partyId = partyId;
    }

    public String getPartyTitle() {
        return partyTitle;
    }

    public void setPartyTitle(String partyTitle) {
        this.partyTitle = partyTitle;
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

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public int getFee() {
        return fee;
    }

    public void setFee(int fee) {
        this.fee = fee;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTxnId() {
        return txnId;
    }

    public void setTxnId(String txnId) {
        this.txnId = txnId;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getFoodStatus() {
        return foodStatus;
    }

    public void setFoodStatus(String foodStatus) {
        this.foodStatus = foodStatus;
    }

    /**
     * Converts the Registration object into a JSON formatted string.
     */
    public String toJson() {
        return "{"
                + "\"timestamp\":\"" + escapeJson(timestamp) + "\","
                + "\"studentId\":\"" + escapeJson(studentId) + "\","
                + "\"fullName\":\"" + escapeJson(fullName) + "\","
                + "\"rollNo\":\"" + escapeJson(rollNo) + "\","
                + "\"department\":\"" + escapeJson(department) + "\","
                + "\"semester\":\"" + escapeJson(semester) + "\","
                + "\"phone\":\"" + escapeJson(phone) + "\","
                + "\"email\":\"" + escapeJson(email) + "\","
                + "\"source\":\"" + escapeJson(source) + "\","
                + "\"partyId\":" + partyId + ","
                + "\"partyTitle\":\"" + escapeJson(partyTitle) + "\","
                + "\"venue\":\"" + escapeJson(venue) + "\","
                + "\"date\":\"" + escapeJson(date) + "\","
                + "\"menu\":\"" + escapeJson(menu) + "\","
                + "\"mealType\":\"" + escapeJson(mealType) + "\","
                + "\"fee\":" + fee + ","
                + "\"paymentStatus\":\"" + escapeJson(paymentStatus) + "\","
                + "\"txnId\":\"" + escapeJson(txnId) + "\","
                + "\"couponCode\":" + (couponCode == null ? "null" : "\"" + escapeJson(couponCode) + "\"") + ","
                + "\"foodStatus\":\"" + escapeJson(foodStatus) + "\""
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
        return "Registration [ID=" + studentId + ", Student=" + fullName + ", Party=" + partyTitle + ", Status=" + paymentStatus + "]";
    }
}
