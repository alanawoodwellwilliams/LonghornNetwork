import java.util.*;

/**
 * Uses Dijkstra's algorithm over the student graph to find referral paths to students who have interned at a specific company.
 */
public class ReferralPathFinder {
    
    /**
     * Constructs a new referral path finder for the given student graph. 
     * 
     * @param graph the student graph used to represent student relationships
     */
    public ReferralPathFinder(StudentGraph graph) {
        // Constructor
    }

    /**
     * Finds a referral path form a starting student to a any student who has interned at the specified target company.
     * 
     * @param start         the student from whom to strat the search
     * @param targetCompany the company name to search for in previous internships
     * @return a list representing the referral path from the start to a student with the target internship; an empty list if no path exists
     */
    public List<UniversityStudent> findReferralPath(UniversityStudent start, String targetCompany) {
        // Method signature only
        return new ArrayList<>();
    }
}
