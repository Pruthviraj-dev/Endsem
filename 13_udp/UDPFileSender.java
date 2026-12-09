
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPFileSender {

    static final int PORT = 5000;
    static final int CHUNK_SIZE = 1200;
    static final int TIMEOUT = 1000;
    static final int MAX_RETRIES = 10;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        InetAddress address = InetAddress.getByName("localhost");

        System.out.println("1. Send existing file");
        System.out.println("2. Create and send new file");
        System.out.print("Enter choice: ");

        int choice = Integer.parseInt(sc.nextLine());
        File file;

        if (choice == 1) {
            System.out.print("Enter file path: ");
            file = new File(sc.nextLine());

            if (!file.isFile()) {
                System.out.println("File not found!");
                return;
            }

        } else if (choice == 2) {
            System.out.print("Enter file name: ");
            file = new File(sc.nextLine());

            System.out.println("Enter data (type END to finish):");

            try (FileWriter fw = new FileWriter(file)) {
                while (true) {
                    String line = sc.nextLine();
                    if (line.equals("END")) break;
                    fw.write(line + System.lineSeparator());
                }
            }

        } else {
            System.out.println("Invalid choice!");
            return;
        }

        try (DatagramSocket socket = new DatagramSocket();
             FileInputStream fis = new FileInputStream(file)) {

            socket.setSoTimeout(TIMEOUT);

            // Send file metadata
            String meta = file.getName() + "\n" + file.length();
            send(socket, address, meta.getBytes(StandardCharsets.UTF_8),
                    "META_ACK");

            byte[] buffer = new byte[CHUNK_SIZE];
            int count, seq = 0;

            // Send file data in chunks
            while ((count = fis.read(buffer)) != -1) {

                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                DataOutputStream dos = new DataOutputStream(bos);

                dos.writeInt(seq);
                dos.writeInt(count);
                dos.write(buffer, 0, count);

                send(socket, address, bos.toByteArray(), "ACK " + seq);

                System.out.println("Sent packet: " + seq);
                seq++;
            }

            // Send end signal
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);

            dos.writeInt(-1);
            dos.writeInt(0);

            send(socket, address, bos.toByteArray(), "END_ACK");

            System.out.println("\nFile transferred successfully!");
            System.out.println("Total packets: " + seq);
        }

        sc.close();
    }

    static void send(DatagramSocket socket, InetAddress address,
                     byte[] data, String expectedAck) throws IOException {

        byte[] ackBuffer = new byte[512];

        for (int i = 1; i <= MAX_RETRIES; i++) {

            socket.send(new DatagramPacket(
                    data, data.length, address, PORT));

            try {
                DatagramPacket ack = new DatagramPacket(
                        ackBuffer, ackBuffer.length);

                socket.receive(ack);

                String response = new String(
                        ack.getData(), 0, ack.getLength(),
                        StandardCharsets.UTF_8);

                if (response.equals(expectedAck)) return;

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Retry " + i);
            }
        }

        throw new SocketTimeoutException("ACK not received: " + expectedAck);
    }
}
