import java.util.concurrent.Semaphore;

/**
 * A runnable task that simulates sending a friend request between two users.
 */
public class FriendRequestThread implements Runnable {
    private UniversityStudent sender;
    private UniversityStudent receiver;

    private static final Semaphore semaphore = new Semaphore(1);

    /**
     * Constructs a new friend equest between the given sender and receiver.
     * 
     * @param sender    the student who initiates the friend request
     * @param receiver  the student who receives the friend request   
     */
    public FriendRequestThread(UniversityStudent sender, UniversityStudent receiver) {
        this.sender = sender;
        this.receiver = receiver;
    }

    /**
     * Executes this friend request operation.
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();

            sender.addFriend(receiver);

            System.out.println("Friend Request (Thread-Safe): " + sender.name + " sent a friend request to " + receiver.name);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("FriendRequest interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
