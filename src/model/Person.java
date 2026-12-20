package model;

/**
 *
 * @author Mostafa
 */
public abstract class Person implements Identifiable {
    private String name;
    private String id;
    private String phone;

    public Person(String name, String id, String phone) {
        this.name = name;
        this.id = id;
        this.phone = phone;
    }
    
    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }    
}
