import java.io.*;
import java.net.*;
import java.util.Scanner;

public class sender {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of sequence number bits (m): ");
        int m = sc.nextInt();

        if (m < 1 || m > 10) {
            System.out.println("Enter m between 1 and 10.");
            sc.close();
            return;
        }

        int seqSpace = 1 << m;
        int windowSize = seqSpace / 2;

        System.out.println("\nSequence Number Space: " + seqSpace);
        System.out.println("Valid Sequence Numbers: 0 to " + (seqSpace - 1));
        System.out.println("Selective Repeat Window Size: " + windowSize);

        System.out.print("Enter total number of frames: ");
        int totalFrames = sc.nextInt();

        if (totalFrames <= 0) {
            System.out.println("Invalid number of frames.");
            sc.close();
            return;
        }

        Socket socket = new Socket("localhost", 8081);

        DataInputStream in = new DataInputStream(socket.getInputStream());

        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        int timeout = 2000;
        long[] sentAt = new long[totalFrames + 1];
        boolean[] acked = new boolean[totalFrames + 1];

        out.writeUTF("START:" + m + ":" + totalFrames);

        int base = 1;
        int nextFrame = 1;

        System.out.println("\n--- Selective Repeat Sender Started ---");

        while (base <= totalFrames) {

            // Send new frames while the window has space
            while (nextFrame <= totalFrames && nextFrame < base + windowSize) {

                int seq = (nextFrame - 1) % seqSpace;
                System.out.println("Sending Frame " + nextFrame + " [Seq: " + seq + "]");
                out.writeUTF("FRAME:" + nextFrame + ":" + seq);
                sentAt[nextFrame] = System.currentTimeMillis();
                nextFrame++;
            }

            // Find the earliest timeout among unacknowledged frames
            long now = System.currentTimeMillis();
            long waitTime = timeout;

            for (int i = base; i < nextFrame; i++) {
                if (!acked[i]) {
                    long remaining = timeout - (now - sentAt[i]);

                    if (remaining < waitTime)
                        waitTime = Math.max(1, remaining);
                }
            }

            socket.setSoTimeout((int) waitTime);

            try {

                String response = in.readUTF();
                String[] parts = response.split(":");

                if (parts[0].equals("ACK") && parts.length >= 3) {

                    int ackFrame = Integer.parseInt(parts[1]);
                    int ackSeq = Integer.parseInt(parts[2]);

                    if (ackFrame >= base && ackFrame < nextFrame && ackSeq == (ackFrame - 1) % seqSpace) {

                        if (!acked[ackFrame]) {
                            acked[ackFrame] = true;

                            System.out.println("ACK received for Frame "
                                    + ackFrame + " [Seq: " + ackSeq + "]");
                        }

                        // Slide window over consecutively acknowledged frames
                        while (base <= totalFrames && acked[base]) {
                            base++;
                        }
                    }
                }

            } catch (SocketTimeoutException e) {

                now = System.currentTimeMillis();

                // Selectively retransmit expired frames only
                for (int i = base; i < nextFrame; i++) {

                    if (!acked[i] && now - sentAt[i] >= timeout) {

                        int seq = (i - 1) % seqSpace;

                        System.out.println("Timeout! Retransmitting Frame "
                                + i + " [Seq: " + seq + "]");

                        out.writeUTF("FRAME:" + i + ":" + seq);

                        sentAt[i] = System.currentTimeMillis();
                    }
                }
            }
        }

        out.writeUTF("EXIT");

        System.out.println("\nAll frames acknowledged.");
        System.out.println("Transmission completed.");

        socket.close();
        sc.close();
    }
}
