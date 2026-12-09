
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;

public class UDPGroupServer {

    private static final int PORT = 5000;
    private static final int BUFFER_SIZE = 2048;

    // Store the addresses of active clients
    private static final Set<SocketAddress> allClients =
            new LinkedHashSet<>();

    public static void main(String[] args) {

        try (DatagramSocket serverSocket = new DatagramSocket(PORT)) {

            System.out.println("UDP Group Server Started!");
            System.out.println("Listening on port " + PORT + "...");

            byte[] buffer = new byte[BUFFER_SIZE];

            while (true) {
                // Receive a message from any client
                DatagramPacket receivePacket =
                        new DatagramPacket(buffer, buffer.length);

                serverSocket.receive(receivePacket);

                String msg = new String(
                        receivePacket.getData(),
                        receivePacket.getOffset(),
                        receivePacket.getLength(),
                        StandardCharsets.UTF_8);

                SocketAddress senderAddress =
                        receivePacket.getSocketAddress();

                // Handle client exit
                if (msg.startsWith("__EXIT__:")) {
                    if (allClients.remove(senderAddress)) {
                        System.out.println(
                                "Client left: " + senderAddress);
                    }
                    continue;
                }

                // Register new clients automatically
                if (allClients.add(senderAddress)) {
                    System.out.println(
                            "New client joined: " + senderAddress);
                }

                System.out.println("Received: " + msg);

                // Broadcast to every client except the sender
                byte[] sendData = msg.getBytes(StandardCharsets.UTF_8);

                for (SocketAddress clientAddr : allClients) {
                    if (!clientAddr.equals(senderAddress)) {
                        DatagramPacket sendPacket = new DatagramPacket(
                                sendData,
                                sendData.length,
                                clientAddr);

                        try {
                            serverSocket.send(sendPacket);
                        } catch (IOException e) {
                            System.out.println(
                                    "Could not send to " + clientAddr);
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Server error: " + e.getMessage());
        }
    }
}
