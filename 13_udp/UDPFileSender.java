import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPFileSender {
    private static final int PORT = 5000;
    private static final int CHUNK_SIZE = 1200;
    private static final int TIMEOUT_MS = 1000;
    private static final int MAX_RETRIES = 10;

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter receiver IP address: ");
        InetAddress receiverAddress =
                InetAddress.getByName(scanner.nextLine().trim());

        System.out.println("\n--- UDP File Transfer ---");
        System.out.println("1. Send an existing file");
        System.out.println("2. Create a new text/script file and send it");
        System.out.print("Enter your choice: ");

        int choice = Integer.parseInt(scanner.nextLine().trim());
        File file;

        if (choice == 1) {
            System.out.print("Enter complete path of the file: ");
            file = new File(scanner.nextLine().trim());

            if (!file.exists() || !file.isFile()) {
                System.out.println("File not found.");
                scanner.close();
                return;
            }

        } else if (choice == 2) {
            System.out.print(
                    "Enter name for the new file (e.g. notes.txt or code.py): ");

            String fileName =
                    new File(scanner.nextLine().trim()).getName();

            if (fileName.isEmpty()) {
                System.out.println("Invalid file name.");
                scanner.close();
                return;
            }

            file = new File(fileName);

            System.out.println(
                    "Enter data for the file. Type END on a new line when finished:");

            try (FileWriter writer = new FileWriter(file)) {
                while (true) {
                    String line = scanner.nextLine();

                    if (line.equals("END")) {
                        break;
                    }

                    writer.write(line);
                    writer.write(System.lineSeparator());
                }
            }

        } else {
            System.out.println("Invalid choice.");
            scanner.close();
            return;
        }

        System.out.println("\nFile: " + file.getName());
        System.out.println("Size: " + file.length() + " bytes");

        try (DatagramSocket socket = new DatagramSocket();
             FileInputStream fileIn = new FileInputStream(file)) {

            socket.setSoTimeout(TIMEOUT_MS);

            String metadata =
                    file.getName() + "\n" + file.length();

            byte[] metaBytes =
                    metadata.getBytes(StandardCharsets.UTF_8);

            sendWithRetry(
                    socket, receiverAddress, PORT,
                    metaBytes, "META_ACK");

            long sentBytes = 0;
            int sequence = 0;

            byte[] buffer = new byte[CHUNK_SIZE];
            int count;

            while ((count = fileIn.read(buffer)) != -1) {
                ByteArrayOutputStream packetBytes =
                        new ByteArrayOutputStream();

                DataOutputStream dataOut =
                        new DataOutputStream(packetBytes);

                dataOut.writeInt(sequence);
                dataOut.writeInt(count);
                dataOut.write(buffer, 0, count);
                dataOut.flush();

                sendWithRetry(
                        socket, receiverAddress, PORT,
                        packetBytes.toByteArray(),
                        "ACK " + sequence);

                sentBytes += count;

                System.out.println(
                        "Acknowledged packet " + sequence
                        + " (" + count + " bytes)");

                sequence++;
            }

            ByteArrayOutputStream endBytes =
                    new ByteArrayOutputStream();

            DataOutputStream endOut =
                    new DataOutputStream(endBytes);

            endOut.writeInt(-1);
            endOut.writeInt(0);
            endOut.flush();

            sendWithRetry(
                    socket, receiverAddress, PORT,
                    endBytes.toByteArray(), "END_ACK");

            System.out.println("\nFile transfer completed.");
            System.out.println("Total data bytes sent: " + sentBytes);
            System.out.println("Data packets sent: " + sequence);
        }

        scanner.close();
    }

    private static void sendWithRetry(
            DatagramSocket socket,
            InetAddress address,
            int port,
            byte[] data,
            String expectedAck) throws IOException {

        byte[] ackBuffer = new byte[512];

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            DatagramPacket packet =
                    new DatagramPacket(data, data.length, address, port);

            socket.send(packet);

            try {
                DatagramPacket ack =
                        new DatagramPacket(ackBuffer, ackBuffer.length);

                socket.receive(ack);

                String response = new String(
                        ack.getData(), 0, ack.getLength(),
                        StandardCharsets.UTF_8);

                if (response.equals(expectedAck)) {
                    return;
                }

            } catch (SocketTimeoutException e) {
                System.out.println(
                        "Timeout waiting for " + expectedAck
                        + ". Retry " + attempt + "/" + MAX_RETRIES);
            }
        }

        throw new SocketTimeoutException(
                "No acknowledgement received: " + expectedAck);
    }
}
