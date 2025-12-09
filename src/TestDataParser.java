import java.util.*;

public class TestDataParser {
    public static void main(String[] args) {
        try {
            // Path to the sample input file
            String filename = "../testing/testing_checkpointone/inputs/testing_invalid_age_exception.txt";

            List<UniversityStudent> students = DataParser.parseStudents(filename);

            System.out.println("Successfully parsed " + students.size() + " students:\n");

            for (UniversityStudent s : students) {
                System.out.println(s);
                System.out.println("--------------------");
            }

        } catch (Exception e) {
            System.out.println("ERROR while parsing:");
            e.printStackTrace();
        }
    }
}
