package model;

public class Lesson {

    private int subjectId;
    private String subjectName;
    private int units;

    // Empty constructor (important for flexibility)
    public Lesson() {
    }

    // Constructor for reading from DB
    public Lesson(int subjectId, String subjectName, int units) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.units = units;
    }

    // Constructor for inserting new subject
    public Lesson(String subjectName, int units) {
        this.subjectName = subjectName;
        this.units = units;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }
}
