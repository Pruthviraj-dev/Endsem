
import java.net.*;
import java.util.Random;

public class receiver
{
    public static void main(String[] args) throws Exception
    {
        DatagramSocket socket = new DatagramSocket(3333);

        Random random = new Random();
        int expected = 0;

        System.out.println("Receiver is running...");
        System.out.println("Waiting for frames...");

        while (true)
        {
            byte[] receiveData = new byte[1024];

            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket);

            String message = new String(receivePacket.getData(),0,receivePacket.getLength()).trim();

            InetAddress ip = receivePacket.getAddress();
            int port = receivePacket.getPort();

            String[] parts = message.split(":");

            if (parts.length != 3 || !parts[0].equals("Frame"))
            {
                System.out.println("Invalid frame received.");
                continue;
            }

            int frame;
            int seq;

            try
            {
                frame = Integer.parseInt(parts[1]);
                seq = Integer.parseInt(parts[2]);
            }
            catch (NumberFormatException e)
            {
                System.out.println("Invalid frame number.");
                continue;
            }

            System.out.println(
                "Arrived: Frame " + frame +
                " (Sequence number: " + seq + ")"
            );

            // Simulate 20% frame loss
            int chance = random.nextInt(100);

            if (chance < 20)
            {
                System.out.println("Frame " + frame + " LOST");
                continue;
            }

            // Simulate 20% frame corruption
            if (chance < 40)
            {
                System.out.println("Frame " + frame + " CORRUPTED");
                continue;
            }

            if (frame == expected)
            {
                System.out.println(
                    "Frame " + frame + " received successfully."
                );

                expected++;
            }
            else if (frame < expected)
            {
                System.out.println(
                    "Duplicate Frame " + frame + " received."
                );
            }
            else
            {
                System.out.println(
                    "Out-of-order Frame " + frame + " discarded."
                );
            }
            // Cumulative ACK: last consecutively received frame
            String ackMsg = "ACK:" + (expected - 1);
            byte[] ackData = ackMsg.getBytes();

            socket.send(new DatagramPacket(ackData, ackData.length, ip, port));
            System.out.println("Sent " + ackMsg);
        }
    }
}
