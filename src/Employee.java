import java.io.Serializable;

/**
 * Simple data model representing one employee record.
 */
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String fatherName;
    private String contact;
    private String email;
    private String position;
    private double salary;

    public Employee(String id, String name, String fatherName, String contact,
                     String email, String position, double salary) {
        this.id = id;
        this.name = name;
        this.fatherName = fatherName;
        this.contact = contact;
        this.email = email;
        this.position = position;
        this.salary = salary;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getFatherName() { return fatherName; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getPosition() { return position; }
    public double getSalary() { return salary; }

    public void setName(String name) { this.name = name; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public void setContact(String contact) { this.contact = contact; }
    public void setEmail(String email) { this.email = email; }
    public void setPosition(String position) { this.position = position; }
    public void setSalary(double salary) { this.salary = salary; }
}