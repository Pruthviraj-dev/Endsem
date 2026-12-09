import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class UDPFileReceiver {
    private static final int PORT = 5000;
    private static final int MAX_PACKET_SIZE = 2048;

    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            System.out.println("=================================");
            System.out.println("       UDP FILE RECEIVER");
            System.out.println("=================================");
            System.out.println("Listening on port: " + PORT);
            System.out.println("Waiting for file...");

            byte[] buffer = new byte[MAX_PACKET_SIZE];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            String metadata = new String(
                    packet.getData(), 0, packet.getLength(),
                    StandardCharsets.UTF_8);

            int separator = metadata.lastIndexOf('\n');

            if (separator < 1) {
                System.out.println("Invalid file metadata.");
                return;
            }

            String fileName =
                    new File(metadata.substring(0, separator)).getName();

            long expectedSize =
                    Long.parseLong(metadata.substring(separator + 1));

            InetAddress senderAddress = packet.getAddress();
            int senderPort = packet.getPort();

            sendAck(socket, senderAddress, senderPort, "META_ACK");

            String outputName = "received_" + fileName;
            long received = 0;
            int expectedSequence = 0;
            boolean complete = false;

            try (FileOutputStream fileOut =
                         new FileOutputStream(outputName)) {

                while (!complete) {
                    buffer = new byte[MAX_PACKET_SIZE];
                    packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    if (!packet.getAddress().equals(senderAddress)
                            || packet.getPort() != senderPort) {
                        continue;
                    }

                    DataInputStream dataIn = new DataInputStream(
                            new ByteArrayInputStream(
                                    packet.getData(), 0, packet.getLength()));

                    int sequence = dataIn.readInt();
                    int dataLength = dataIn.readInt();

                    if (sequence == -1) {
                        if (received == expectedSize) {
                            sendAck(socket, senderAddress,
                                    senderPort, "END_ACK");
                            complete = true;
                        } else {
                            sendAck(socket, senderAddress, senderPort,
                                    "ACK " + (expectedSequence - 1));
                        }
                        continue;
                    }

                    if (dataLength < 0
                            || dataLength > packet.getLength() - 8) {
                        continue;
                    }

                    if (sequence == expectedSequence) {
                        byte[] fileData = new byte[dataLength];
                        dataIn.readFully(fileData);

                        fileOut.write(fileData);
                        received += dataLength;
                        expectedSequence++;

                        System.out.println(
                                "Received packet: " + sequence
                                + " (" + dataLength + " bytes)");
                    }

                    if (sequence < expectedSequence) {
                        sendAck(socket, senderAddress,
                                senderPort, "ACK " + sequence);
                    }
                }
            }

            System.out.println("\n=================================");
            System.out.println("File transfer completed!");
            System.out.println("Saved as: " + outputName);
            System.out.println(
                    "Received: " + received + " / "
                    + expectedSize + " bytes");
            System.out.println("=================================");
        }
    }

    private static void sendAck(
            DatagramSocket socket,
            InetAddress address,
            int port,
            String message) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket ackPacket =
                new DatagramPacket(data, data.length, address, port);

        socket.send(ackPacket);
    }
}
