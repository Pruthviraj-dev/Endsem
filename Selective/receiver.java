import java.io.*;
import java.net.*;
import java.util.Random;

public class receiver {

    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(8081);

        System.out.println("--- Selective Repeat Receiver Listening ---");

        Socket socket = server.accept();

        System.out.println("Sender Connected!");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        Random rand = new Random();

        String start = in.readUTF();
        String[] settings = start.split(":");

        int m = Integer.parseInt(settings[1]);
        int totalFrames = Integer.parseInt(settings[2]);

        int seqSpace = 1 << m;
        int windowSize = seqSpace / 2;

        System.out.println("Sequence Number Bits: " + m);
        System.out.println("Sequence Number Space: " + seqSpace);
        System.out.println("Window Size: " + windowSize);
        System.out.println("Total Frames: " + totalFrames);

        boolean[] received = new boolean[totalFrames + 1];

        int expectedFrame = 1;

        while (true) {

            String msg;

            try {
                msg = in.readUTF();
            } catch (EOFException e) {
                break;
            }

            if (msg.equals("EXIT")) {
                System.out.println("Sender ended the session.");
                break;
            }

            String[] parts = msg.split(":");

            if (!parts[0].equals("FRAME") || parts.length < 3)
                continue;

            int frame = Integer.parseInt(parts[1]);
            int seq = Integer.parseInt(parts[2]);

            System.out.println("\nReceived Frame " + frame
                    + " [Seq: " + seq + "]");

            // Random frame loss: 10%
            if (rand.nextInt(100) < 10) {
                System.out.println("Frame " + frame + " lost.");
                continue;
            }

            // Verify the sequence number
            if (frame < 1 || frame > totalFrames
                    || seq != (frame - 1) % seqSpace) {

                System.out.println("Invalid frame or sequence number.");
                continue;
            }

            // Old frame: acknowledge again if it is a duplicate
            if (frame < expectedFrame) {

                System.out.println("Duplicate frame received.");

            } else if (frame >= expectedFrame + windowSize) {

                System.out.println("Frame outside receiver window discarded.");
                continue;

            } else {

                received[frame] = true;

                if (frame == expectedFrame) {

                    while (expectedFrame <= totalFrames
                            && received[expectedFrame]) {

                        System.out.println("Frame "
                                + expectedFrame + " delivered in order.");

                        expectedFrame++;
                    }

                } else {

                    System.out.println("Out-of-order frame buffered.");
                }
            }

            // Random ACK loss: 10%
            if (rand.nextInt(100) < 10) {

                System.out.println("ACK for Frame " + frame + " lost.");
                continue;
            }

            // Independent ACK for this particular frame
            out.writeUTF("ACK:" + frame + ":" + seq);

            System.out.println("ACK sent for Frame " + frame
                    + " [Seq: " + seq + "]");
        }

        System.out.println("\nReceiver finished.");

        socket.close();
        server.close();
    }
}
