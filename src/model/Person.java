package model;

public abstract class Person {

    protected int id;
    protected String name;
    protected String email;

    public Person(String name) {
        this.name = name;
    }

    // Abstract method (forces subclasses to implement)
    public abstract String getRole();

    // Common methods
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}