import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPGroupServer {

    private static final int PORT = 5000;
    private static final int MAX_CLIENTS = 9;

    private static final PrintWriter[] clientWriters = new PrintWriter[MAX_CLIENTS + 1];

    private static final Object lock = new Object();
    private static int clientCounter = 0;

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("TCP Group Server started.");
            System.out.println("Waiting for clients on port " + PORT);

            // Thread 1: Server operator manually sends ACKs
            Thread manualAckThread = new Thread(() -> {
                try (Scanner serverScanner = new Scanner(System.in)) {

                    while (true) {
                        System.out.print(
                                "\nEnter client ID to ACK (1-9): ");

                        String input = serverScanner.nextLine().trim();

                        int targetClientId;

                        try {
                            targetClientId = Integer.parseInt(input);
                        } catch (NumberFormatException e) {
                            System.out.println(
                                    "Please enter a valid numeric ID.");
                            continue;
                        }

                        synchronized (lock) {
                            if (targetClientId >= 1 && targetClientId <= MAX_CLIENTS && clientWriters[targetClientId] != null) {

                                clientWriters[targetClientId]
                                        .println("SERVER_ACK");

                                System.out.println(
                                        "ACK sent to Client "
                                                + targetClientId);
                            } else {
                                System.out.println(
                                        "Client does not exist or is disconnected.");
                            }
                        }
                    }

                } catch (Exception e) {
                    System.out.println(
                            "ACK thread stopped: " + e.getMessage());
                }
            });

            manualAckThread.setDaemon(true);
            manualAckThread.start();

            // Main thread: Accept new clients
            while (true) {
                Socket socket = serverSocket.accept();

                final int myId;

                synchronized (lock) {
                    if (clientCounter >= MAX_CLIENTS) {
                        PrintWriter reject = new PrintWriter(socket.getOutputStream(), true);
                        reject.println("Server is full.");
                        socket.close();

                        System.out.println(
                                "Connection rejected: maximum clients reached.");
                        continue;
                    }
                    myId = ++clientCounter;
                    clientWriters[myId] = new PrintWriter(socket.getOutputStream(), true);
                }

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                System.out.println("Client " + myId + " joined the server.");
                clientWriters[myId].println("Welcome! You are Client " + myId);

                // Thread 2: Listen to this client
                Thread clientListener = new Thread(() -> {
                    try {
                        String msg;

                        while ((msg = in.readLine()) != null) {

                            if (msg.equalsIgnoreCase("exit")) {
                                break;
                            }

                            String formattedMessage =
                                    "Client " + myId + ": " + msg;

                            System.out.println(
                                    "Broadcasting: " + formattedMessage);

                            // Broadcast to everyone except the sender
                            synchronized (lock) {
                                for (int i = 1;
                                     i <= MAX_CLIENTS; i++) {

                                    if (i != myId
                                            && clientWriters[i] != null) {
                                        clientWriters[i].println(
                                                formattedMessage);
                                    }
                                }
                            }
                        }

                    } catch (IOException e) {
                        System.out.println("Error with Client " + myId);
                    } finally {
                        synchronized (lock) {
                            clientWriters[myId] = null;
                        }

                        try {
                            socket.close();
                        } catch (IOException ignored) {
                        }

                        System.out.println("Client " + myId + " disconnected.");
                    }
                });

                clientListener.start();
            }

        } catch (IOException e) {
            System.out.println(
                    "Server error: " + e.getMessage());
        }
    }
}
