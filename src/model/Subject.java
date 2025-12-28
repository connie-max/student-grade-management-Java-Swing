package model;

public class Subject {
    private int subjectId;
    private String name;
    private String description;
    private String programCode; // "BSIT" or "BSBA"
    private int yearLevel; // 1, 2, 3, or 4
    private int units; // e.g., 3 units
    private int teacherId; // NEW FIELD - ID of assigned teacher

    // --- Constructors ---
    public Subject() {
        // Default constructor
    }

    public Subject(int subjectId, String name, String description) {
        this.subjectId = subjectId;
        this.name = name;
        this.description = description;
    }

    // Existing constructor
    public Subject(int subjectId, String name, String description,
            String programCode, int yearLevel, int units) {
        this.subjectId = subjectId;
        this.name = name;
        this.description = description;
        this.programCode = programCode;
        this.yearLevel = yearLevel;
        this.units = units;
    }

    // NEW constructor with teacherId
    public Subject(int subjectId, String name, String description,
            String programCode, int yearLevel, int units, int teacherId) {
        this.subjectId = subjectId;
        this.name = name;
        this.description = description;
        this.programCode = programCode;
        this.yearLevel = yearLevel;
        this.units = units;
        this.teacherId = teacherId;
    }

    // --- Getters and Setters ---
    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProgramCode() {
        return programCode;
    }

    public void setProgramCode(String programCode) {
        this.programCode = programCode;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(int yearLevel) {
        this.yearLevel = yearLevel;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    // NEW: Teacher ID getter and setterA
    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    // --- For JComboBox display ---
    @Override
    public String toString() {
        return name + " (" + programCode + " Y" + yearLevel + ")";
    }
}