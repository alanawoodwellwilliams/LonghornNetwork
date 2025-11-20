import java.util.*;

/**
 * An abstrct base class representing a generic student in the Longhorn Network. 
 */
public abstract class Student {
    protected String name;
    protected int age;
    protected String gender;
    protected int year;
    protected String major;
    protected double gpa;
    protected List<String> roommatePreferences;
    protected List<String> previousInternships;

    /**
     * Calculates the connection strength between this student and another. 
     * 
     * @param other another student to compare with
     * @return a non-negative integer representing the connection strength
     */
    public abstract int calculateConnectionStrength(Student other);
}
