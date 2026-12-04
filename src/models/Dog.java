package models;

public class Dog {
    public static final String[] STATUSES = {"U skloništu", "Udomljen", "Na liječenju"};
    public static final String[] SIZES = {"Mali", "Srednji", "Veliki"};

    private final String id;
    private final String name;
    private final int age;
    private final String breed;
    private final String status;
    private final String size;

    public Dog(String id, String name, int age, String breed, String status, String size) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ime ne može biti prazno.");
        }
        if (age < 0 || age > 30) {
            throw new IllegalArgumentException("Dob mora biti između 0 i 30 godina.");
        }
        if (breed == null || breed.isBlank()) {
            throw new IllegalArgumentException("Pasmina ne može biti prazna.");
        }
        if (!contains(STATUSES, status)) {
            throw new IllegalArgumentException("Nepoznat status: " + status);
        }
        if (!contains(SIZES, size)) {
            throw new IllegalArgumentException("Nepoznata veličina: " + size);
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.breed = breed.trim();
        this.status = status;
        this.size = size;
    }

    private static boolean contains(String[] values, String value) {
        for (String v : values) {
            if (v.equals(value)) return true;
        }
        return false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() {
        return breed;
    }

    public String getStatus() {
        return status;
    }

    public String getSize() {
        return size;
    }

    @Override
    public String toString() {
        return name + " (" + age + ", " + breed + ", " + status + ", " + size + ")";
    }
}
