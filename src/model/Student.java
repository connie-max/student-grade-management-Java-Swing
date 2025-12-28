package model;

public class Student extends Person {

    private int studentId;
    private int userId;
    private String course;
    private int yearLevel;
    private String username;
    private int programId;
    private String status; // ADD THIS FIELD

    // Existing constructor (backward compatible)
    public Student(int studentId, int userId, String name, String course,
                   int yearLevel, String username) {
        super(name);  // Pass name to parent constructor
        this.studentId = studentId;
        this.userId = userId;
        this.course = course;
        this.yearLevel = yearLevel;
        this.username = username;
        this.programId = 1;        // Default BSIT
        this.status = "Active";    // Default status
    }

    // New constructor with programId
    public Student(int studentId, int userId, String name, String course,
                   int yearLevel, String username, int programId) {
        super(name);  // Pass name to parent constructor
        this.studentId = studentId;
        this.userId = userId;
        this.course = course;
        this.yearLevel = yearLevel;
        this.username = username;
        this.programId = programId;
        this.status = "Active";    // Default status
    }

    // NEW: Constructor for placeholder (no userId, username)
    public Student(int studentId, String name, int yearLevel, int programId, String status) {
        super(name);
        this.studentId = studentId;
        this.userId = 0;           // Placeholder
        this.course = "";
        this.yearLevel = yearLevel;
        this.username = "";        // Placeholder
        this.programId = programId;
        this.status = status;
    }

    // Empty constructor
    public Student() {
        super("");  // Empty name for parent
        this.programId = 1;
        this.yearLevel = 1;
        this.status = "Active";    // Default status
    }

    // Polymorphism: implementation of abstract method
    @Override
    public String getRole() {
        return "Student";
    }

    // Getters and Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public int getYearLevel() { return yearLevel; }
    public void setYearLevel(int yearLevel) { this.yearLevel = yearLevel; }

    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    // NEW: Status getter and setter
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Polymorphism: override
    @Override
    public String toString() {
        if (studentId == 0) {
            return getName(); // For placeholder
        }
        return getName() + " (" + username + ") - " +
                (programId == 1 ? "BSIT" : "BSBA") +
                " Year " + yearLevel;
    }
}