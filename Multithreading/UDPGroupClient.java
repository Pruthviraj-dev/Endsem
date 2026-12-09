
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPGroupClient {

    public static void main(String[] args) {

        try (DatagramSocket socket = new DatagramSocket(0);
             Scanner scanner = new Scanner(System.in)) {

            InetAddress serverIP = InetAddress.getByName("localhost");
            int serverPort = 5000;

            System.out.print("Enter your name: ");
            String myName = scanner.nextLine().trim();

            if (myName.isEmpty()) {
                System.out.println("Name cannot be empty.");
                return;
            }

            System.out.println(
                    "Welcome to UDP Group Chat, " + myName + "!");
            System.out.println("Type messages to chat. Type 'exit' to quit.");

            // Thread 1: Receive broadcast messages
            Thread receiveThread = new Thread(() -> {
                byte[] buffer = new byte[2048];

                try {
                    while (!socket.isClosed()) {
                        DatagramPacket receivePacket =
                                new DatagramPacket(buffer, buffer.length);

                        socket.receive(receivePacket);

                        String incomingMsg = new String(
                                receivePacket.getData(),
                                receivePacket.getOffset(),
                                receivePacket.getLength(),
                                StandardCharsets.UTF_8);

                        System.out.println("\n" + incomingMsg);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.out.println("Receive error: " + e.getMessage());
                    }
                }
            });

            receiveThread.setDaemon(true);
            receiveThread.start();

            // Thread 2: Read and send messages
            while (true) {
                System.out.print("> ");
                String typedMsg = scanner.nextLine().trim();

                if (typedMsg.equalsIgnoreCase("exit")) {
                    sendMessage(socket, serverIP, serverPort,
                            "__EXIT__:" + myName);
                    System.out.println("Leaving group chat...");
                    break;
                }

                if (typedMsg.isEmpty()) {
                    continue;
                }

                String finalMsg = myName + ": " + typedMsg;

                sendMessage(socket, serverIP, serverPort, finalMsg);
            }

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private static void sendMessage(
            DatagramSocket socket,
            InetAddress serverIP,
            int serverPort,
            String message) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, serverIP, serverPort);

        socket.send(packet);
    }
}
