
import java.net.*;
import java.util.Scanner;

public class sender
{
    public static void main(String[] args) throws Exception
    {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of bits for sequence number (r): ");
        int r = scanner.nextInt();

        if (r < 1 || r > 10)
        {
            System.out.println("Enter r between 1 and 10.");
            scanner.close();
            return;
        }

        int windowSize = (1 << r) - 1;
        int sequenceNumbers = 1 << r;

        System.out.println("Sequence numbers: " + sequenceNumbers);
        System.out.println("Window Size: " + windowSize);

        System.out.print("Enter total number of frames to send: ");
        int totalFrames = scanner.nextInt();

        if (totalFrames < 1)
        {
            System.out.println("Total frames must be positive.");
            scanner.close();
            return;
        }

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(2000);

        InetAddress ip = InetAddress.getByName("localhost");
        int base = 0;
        int nextSeqNum = 0;

        while (base < totalFrames)
        {
            // Send all frames in the current window
            while (nextSeqNum < base + windowSize && nextSeqNum < totalFrames)
            {
                int seq = nextSeqNum % sequenceNumbers;
                String message = "Frame:" + nextSeqNum + ":" + seq;

                byte[] sendData = message.getBytes();

                socket.send(new DatagramPacket(sendData, sendData.length, ip, 3333));

                System.out.println("Sent Frame " + nextSeqNum +" (Sequence number: " + seq + ")");
                nextSeqNum++;
            }

            try
            {
                byte[] receiveData = new byte[1024];

                DatagramPacket ackPacket = new DatagramPacket(receiveData, receiveData.length);

                socket.receive(ackPacket);

                String ack = new String(ackPacket.getData(),0,ackPacket.getLength()).trim();

                System.out.println("Received: " + ack);

                if (ack.startsWith("ACK:"))
                {
                    int ackNum = Integer.parseInt(ack.substring(4));

                    // ACK contains the last consecutively received
                    // absolute frame number.
                    if (ackNum >= base && ackNum < nextSeqNum)
                    {
                        base = ackNum + 1;
                    }
                }
            }
            catch (SocketTimeoutException e)
            {
                System.out.println(
                    "Timeout! Retransmitting from Frame " + base
                );

                // Go-Back-N: retransmit every unacknowledged frame
                nextSeqNum = base;
            }
        }

        System.out.println("All frames sent successfully!");

        socket.close();
        scanner.close();
    }
}
