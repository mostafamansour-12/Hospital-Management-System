package model;

/**
 *
 * @author Mostafa
 */
public class Department implements Identifiable {
    private String name;
    private String id;

    public Department(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }
}
