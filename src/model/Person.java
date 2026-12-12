package model;

/**
 *
 * @author Mostafa
 */
public abstract class Person {
    private String name;
    private String id;

    public Person(String name, String id) {
        this.name = name;
        this.id = id;
    }
    
    public String getid() {
        return id;
    }

    public String getName() {
        return name;
    }
    
}
