import java.io.*;
import java.util.*;

/**
 * Utility class responsible for parsing student data from an input file.
 */
public class DataParser {

    /**
     * Parses a file containing student information and returns a lits of users. 
     * 
     * @param filename the path to the input file containing student data
     * @return a list of parsed users
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static List<UniversityStudent> parseStudents(String filename) throws IOException {

        List<UniversityStudent> students = new ArrayList<>();

        // Create a File object that takes the function argument 
        // as a parameter in order to read the data to parse. 

        try (BufferedReader fileReader = new BufferedReader(new FileReader(filename))) {
            String line; 

            while ((line = fileReader.readLine()) != null) {

                // Skips blank lines, speeds up computation. 
                if (line.trim().isEmpty()) {
                    continue; 
                }

                try {

                    line = fileReader.readLine();
                    String name = validateField(line, "Name");

                    line = fileReader.readLine();
                    int age = Integer.parseInt(validateField(line, "Age"));

                    line = fileReader.readLine();
                    String gender = validateField(line, "Gender");

                    line = fileReader.readLine();
                    int year = Integer.parseInt(validateField(line, "Year"));

                    line = fileReader.readLine();
                    String major = validateField(line, "Major");

                    line = fileReader.readLine();
                    double gpa = Double.parseDouble(validateField(line, "GPA"));

                    line = fileReader.readLine();
                    List<String> roommatePreferences = validateList(line, "RoommatePreferences");

                    line = fileReader.readLine();
                    List<String> previousInternships = validateList(line, "PreviousInternships");

                    students.add(new UniversityStudent(
                                    name, age, gender, year, major, gpa, 
                                    roommatePreferences, previousInternships
                    ));

                } catch (Exception e) {

                    System.out.println("Skipping malformed student entry: " + e.getMessage());
                    skipUntilBlank(fileReader); 

                }
            }
        }
        
        
        return(students);
    }

    // Helper Functions

    // Validates data for each field of the University Student object.
    private static String validateField(String line, String fieldName) {
        if (line == null || !line.startsWith(fieldName + ": ")) {
            throw new IllegalArgumentException("Bad field data: " + fieldName);
        }

        String data = line.substring(line.indexOf(":") + 1).trim();

        if (data.isEmpty()) {
            throw new IllegalArgumentException("Field '" + fieldName + "' cannot be empty.");
        }

        return(data);
    }

    private static List<String> validateList(String line, String fieldName) {
        if (line == null || !line.startsWith(fieldName + ":")) {
            throw new IllegalArgumentException("Bad field data: " + fieldName);
        }

        String data = line.substring(line.indexOf(":") + 1).trim();

        if (data.isEmpty()) {
            return(new ArrayList<>());
        }

        if (data.equals("None")) {
            return(new ArrayList<>());
        }

        return(Arrays.asList(data.split("\\s*,\\s*")));
    }

    // Call this method to skip over lines until a blank line is found. 
    private static void skipUntilBlank(BufferedReader bufferedReader) throws IOException {
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                break;
            }
        }
    }
}
