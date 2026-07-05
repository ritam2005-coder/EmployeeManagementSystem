import java.io.*;
import java.util.*;

/**
 * Handles loading, saving and CRUD operations for Employee records.
 * Persists everything to a single serialized file ("employees.dat") so the
 * whole list can be shown in a table at once (the original console version
 * used one .txt file per employee, which doesn't scale well to a live
 * table view).
 */
public class EmployeeStore {

    private static final String DATA_FILE = "employees.dat";

    private final Map<String, Employee> employees = new LinkedHashMap<>();

    public EmployeeStore() {
        load();
    }

    public boolean exists(String id) {
        return employees.containsKey(id);
    }

    public Employee get(String id) {
        return employees.get(id);
    }

    public List<Employee> getAll() {
        return new ArrayList<>(employees.values());
    }

    public void add(Employee e) throws IllegalArgumentException {
        if (employees.containsKey(e.getId())) {
            throw new IllegalArgumentException("An employee with ID '" + e.getId() + "' already exists.");
        }
        employees.put(e.getId(), e);
        save();
    }

    public void update(Employee e) throws IllegalArgumentException {
        if (!employees.containsKey(e.getId())) {
            throw new IllegalArgumentException("No employee found with ID '" + e.getId() + "'.");
        }
        employees.put(e.getId(), e);
        save();
    }

    public boolean remove(String id) {
        boolean removed = employees.remove(id) != null;
        if (removed) save();
        return removed;
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            List<Employee> list = (List<Employee>) in.readObject();
            for (Employee e : list) {
                employees.put(e.getId(), e);
            }
        } catch (Exception e) {
            System.err.println("Could not load employee data: " + e.getMessage());
        }
    }

    private void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(new ArrayList<>(employees.values()));
        } catch (IOException e) {
            System.err.println("Could not save employee data: " + e.getMessage());
        }
    }
}
