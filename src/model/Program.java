package model;

public class Program {
    private int programId;
    private String programCode;
    private String programName;
    private int durationYears;
    
    // Constructors
    public Program() {}
    
    public Program(int programId, String programCode, String programName) {
        this.programId = programId;
        this.programCode = programCode;
        this.programName = programName;
        this.durationYears = 4;
    }
    
    public Program(int programId, String programCode, String programName, int durationYears) {
        this.programId = programId;
        this.programCode = programCode;
        this.programName = programName;
        this.durationYears = durationYears;
    }
    
    // Getters and Setters
    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }
    
    public String getProgramCode() { return programCode; }
    public void setProgramCode(String programCode) { this.programCode = programCode; }
    
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }
    
    public int getDurationYears() { return durationYears; }
    public void setDurationYears(int durationYears) { this.durationYears = durationYears; }
    
    @Override
    public String toString() {
        return programCode + " - " + programName;
    }
}