/**
 * Coupon.java
 * 
 * Represents an official food coupon issued to a student for a college party.
 * Tracks coupon code, student credentials, meal type, and redemption status.
 */
public class Coupon {
    // Attributes
    private String couponCode;
    private String studentId;
    private String studentName;
    private String rollNo;
    private String partyTitle;
    private String mealType;
    private String status; // "Unused" or "Redeemed"
    private String issueDate;

    // Default Constructor
    public Coupon() {
    }

    // Parameterized Constructor
    public Coupon(String couponCode, String studentId, String studentName, String rollNo,
                  String partyTitle, String mealType, String status, String issueDate) {
        this.couponCode = couponCode;
        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.partyTitle = partyTitle;
        this.mealType = mealType;
        this.status = (status != null) ? status : "Unused";
        this.issueDate = issueDate;
    }

    // Getters and Setters
    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getPartyTitle() {
        return partyTitle;
    }

    public void setPartyTitle(String partyTitle) {
        this.partyTitle = partyTitle;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    /**
     * Checks if this coupon has already been redeemed at the food counter.
     */
    public boolean isRedeemed() {
        return status != null && status.equalsIgnoreCase("Redeemed");
    }

    /**
     * Marks the coupon as redeemed.
     */
    public void redeem() {
        this.status = "Redeemed";
    }

    /**
     * Converts the Coupon object into a JSON formatted string.
     */
    public String toJson() {
        return "{"
                + "\"couponCode\":\"" + escapeJson(couponCode) + "\","
                + "\"studentId\":\"" + escapeJson(studentId) + "\","
                + "\"studentName\":\"" + escapeJson(studentName) + "\","
                + "\"rollNo\":\"" + escapeJson(rollNo) + "\","
                + "\"partyTitle\":\"" + escapeJson(partyTitle) + "\","
                + "\"mealType\":\"" + escapeJson(mealType) + "\","
                + "\"status\":\"" + escapeJson(status) + "\","
                + "\"issueDate\":\"" + escapeJson(issueDate) + "\""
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
        return "Coupon [Code=" + couponCode + ", Student=" + studentName + ", Status=" + status + "]";
    }
}
