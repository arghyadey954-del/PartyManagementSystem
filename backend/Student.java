/**
 * Student.java
 *
 * Represents a student in the College Party Management System.
 * Stores personal and academic credentials required for party registration.
 */
public class Student {
    // Attributes
    private String studentId;
    private String fullName;
    private String rollNo;
    private String department;
    private String semester;
    private String phone;
    private String email;

    // Default Constructor
    public Student() {
    }

    // Parameterized Constructor
    public Student(String studentId, String fullName, String rollNo, String department,
                   String semester, String phone, String email) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.rollNo = rollNo;
        this.department = department;
        this.semester = semester;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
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

    /**
     * Converts the Student object into a JSON formatted string.
     * Useful for sending data to the JavaScript frontend.
     */
    public String toJson() {
        return "{"
                + "\"studentId\":\"" + escapeJson(studentId) + "\","
                + "\"fullName\":\"" + escapeJson(fullName) + "\","
                + "\"rollNo\":\"" + escapeJson(rollNo) + "\","
                + "\"department\":\"" + escapeJson(department) + "\","
                + "\"semester\":\"" + escapeJson(semester) + "\","
                + "\"phone\":\"" + escapeJson(phone) + "\","
                + "\"email\":\"" + escapeJson(email) + "\""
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
        return "Student [ID=" + studentId + ", Name=" + fullName + ", RollNo=" + rollNo + "]";
    }
}
