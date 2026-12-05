/**
 * Abstract base class shared by every person in the park.
 * Holds the common identity data: a numeric-only ID, a name and an age.
 */
public abstract class Person {

    /** Numeric-only identifier (digits only). */
    private final String id;
    /** Full name of the person. */
    private final String name;
    /** Age in years. */
    private final int age;

    /**
     * Constructs a Person after validating the supplied identity.
     *
     * @param id   numeric-only identifier
     * @param name person's name
     * @param age  age in years, must be zero or positive
     */
    public Person(String id, String name, int age) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("ID must contain digits only: " + id);
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative: " + age);
        }
        this.id = id;
        this.name = name;
        this.age = age;
    }

    // Read-only accessors: external code can read the data but cannot put
    // the object into an invalid state (encapsulation).
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return "ID=" + id + ", name='" + name + "', age=" + age;
    }
}
