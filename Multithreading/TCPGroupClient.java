
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPGroupClient {

    private static boolean isWaiting = false;
    private static final Object lock = new Object();

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            System.out.println("Connected to TCP Group Server.");

            // Thread 1: Receive messages and ACKs
            Thread receiveThread = new Thread(() -> {
                try {
                    String incomingMsg;

                    while ((incomingMsg = in.readLine()) != null) {

                        if (incomingMsg.equals("SERVER_ACK")) {
                            synchronized (lock) {
                                isWaiting = false;
                                lock.notifyAll();
                            }

                            System.out.println(
                                    "\nACK received. You can send a message.");
                        } else {
                            System.out.println("\n" + incomingMsg);
                        }
                    }

                } catch (IOException e) {
                    System.out.println("Connection to server lost.");
                } finally {
                    try {
                        socket.close();
                    } catch (IOException ignored) {
                    }

                    synchronized (lock) {
                        lock.notifyAll();
                    }
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Thread 2: Read and send user messages
            try (Scanner scanner = new Scanner(System.in)) {

                while (!socket.isClosed()) {
                    String myMsg = scanner.nextLine();

                    if (myMsg.equalsIgnoreCase("exit")) {
                        socket.close();
                        break;
                    }

                    synchronized (lock) {
                        if (isWaiting) {
                            System.out.println(
                                    "Waiting for ACK. Message not sent.");
                        } else {
                            out.println(myMsg);
                            isWaiting = true;

                            System.out.println(
                                    "Message sent. Waiting for ACK...");
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Client error: " + e.getMessage());
        }
    }
}
