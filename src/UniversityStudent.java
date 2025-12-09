import java.util.*;

/**
 * A concrete implmentation of the abstract Student class. 
 */
public class UniversityStudent extends Student {
    private UniversityStudent roommate; 

    private final List<UniversityStudent> friends = Collections.synchronizedList(new ArrayList<>());

    private final Map<UniversityStudent, List<String>> chatHistory = Collections.synchronizedMap(new HashMap<>());

    public UniversityStudent(String n, int a, String gen, int y, String m, double g, List<String> rP, List<String> pI) {
        this.name = n;
        this.age = a;
        this.gender = gen;
        this.year = y;
        this.major = m;
        this.gpa = g;
        this.roommatePreferences = rP;
        this.previousInternships = pI;
        this.roommate = null;
    }

    public String getName() {
        return(this.name);
    }

    public List<UniversityStudent> getFriends() {
        synchronized (friends) {
            return(new ArrayList<>(friends));
        }
    }

    public Map<UniversityStudent, List<String>> getChatHistory() {
        Map<UniversityStudent, List<String>> copy = new HashMap<>();
        
        synchronized (chatHistory) {
            for (Map.Entry<UniversityStudent, List<String>> entry : chatHistory.entrySet()) {
                copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            }
        }

        return(copy);
    }

    public void addFriend(UniversityStudent other) {
        if (other == null || other == this) {
            return;
        }

        synchronized (friends) {
            if (!friends.contains(other)) {
                friends.add(other);
            }
        }

        synchronized (other.friends) {
            if (!other.friends.contains(this)) {
                other.friends.add(this);
            }
        }
    }

    public void addChatMessage(UniversityStudent other, String message) {
        if (other == null || message == null) {
            return;
        }

        synchronized (chatHistory) {
            chatHistory.computeIfAbsent(other, k -> Collections.synchronizedList(new ArrayList<>())).add(message);
        }

        synchronized (other.chatHistory) {
            other.chatHistory.computeIfAbsent(this, k -> Collections.synchronizedList(new ArrayList<>())).add(message);
        }
    }

    public void setRoommate(UniversityStudent roommate) {
        this.roommate = roommate; 
    }

    public UniversityStudent getRoommate() {
        return(roommate);
    }

    @Override
    public int calculateConnectionStrength(Student other) {
        int strength = 0; 

        if (other instanceof UniversityStudent) {
            UniversityStudent o = (UniversityStudent) other;

            if (this.roommate != null && this.roommate.equals(o)) {
                strength += 4;
            }

            for (String internship : this.previousInternships) {
                if (o.previousInternships.contains(internship)) {
                    strength += 3;
                }
            }

            if (this.major.equals(o.major)) {
                strength += 2;
            }

            if (this.age == o.age) {
                strength += 1; 
            }
        }

        return(strength);
    }

    @Override
    public String toString() {
        return("UniversityStudent{" +
            "name='" + name + '\'' +
            ", age=" + age +
            ", gender='" + gender + '\'' +
            ", year=" + year +
            ", major='" + major + '\'' +
            ", gpa=" + gpa +
            ", roommatePrefs=" + roommatePreferences +
            ", internships=" + previousInternships +
            '}');
    }
}

