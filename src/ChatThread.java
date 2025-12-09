import java.util.concurrent.Semaphore;

/**
 * A runable task that simulates sending a chat message between two users. 
 */
public class ChatThread implements Runnable {
    private UniversityStudent sender;
    private UniversityStudent receiver;
    private String message;

    private static final Semaphore semaphore = new Semaphore(1);
    
    /**
     * Constructs a new chat task between the given sender and reciever. 
     * 
     * @param sender    the user sending the message
     * @param receiver  the user recieving the message
     * @param message   the message to send 
     */
    public ChatThread(UniversityStudent sender, UniversityStudent receiver, String message) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
    }

    /**
     * Executes this chat operation in a thread safe manner. 
     */
    @Override
    public void run() {
        try {
            semaphore.acquire();

            sender.addChatMessage(receiver, message);

            System.out.println("Chat (Thread-Safe): " + sender.name + " to " + receiver.name + ": " + message); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Chat interrupted: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
