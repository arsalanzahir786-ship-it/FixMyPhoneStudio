package staff;

import java.io.Serializable;

// Details of an employee account (login password is kept separately, hashed).
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String username;
    private final String id;
    private final int experienceYears;

    public Employee(String username, String id, int experienceYears) {
        this.username = username;
        this.id = id;
        this.experienceYears = experienceYears;
    }

    public String getUsername() { return username; }
    public String getId() { return id; }
    public int getExperienceYears() { return experienceYears; }
}
