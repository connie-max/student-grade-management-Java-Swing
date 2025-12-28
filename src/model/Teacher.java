package model;

public class Teacher extends Person {

    private int teacherId;
    private String department;
    private String phone;
    private String status; // Active / Inactive

    public Teacher(int teacherId, String name, String department,
                   String email, String phone) {

        super(name);
        this.teacherId = teacherId;
        setId(teacherId);   // Use setter instead of direct access
        setEmail(email);    // Use setter instead of direct access
        this.department = department;
        this.phone = phone;
        this.status = "Active";
    }

    // Polymorphism: implementation of abstract method
    @Override
    public String getRole() {
        return "Teacher";
    }

    // Getters and Setters
    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { 
        this.teacherId = teacherId; 
        setId(teacherId); // Also update inherited id using setter
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Note: getName(), setName(), getEmail(), setEmail() are already inherited from Person
    // getId() is also inherited from Person

    // Polymorphism: override
    @Override
    public String toString() {
        return getName() + " - " + department + " (" + status + ")";
    }
}