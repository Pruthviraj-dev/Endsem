import java.util.Scanner;

public class WiresharkAnalyzer {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String cleanHexString = "";

        System.out.println("Paste the Wireshark Hex Dump below.");
        System.out.println("Type 'END' on a new line and press Enter when finished pasting:");

        while (true) {
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("END")) {
                break;
            }
            String[] words = line.split("\\s+");
            for (String word : words) {
                if (word.length() == 2) {
                    cleanHexString += word;
                }
            }
        }

        int[] packet = new int[cleanHexString.length() / 2];
        for (int i = 0; i < packet.length; i++) {
            packet[i] = Integer.parseInt(cleanHexString.substring(i * 2, i * 2 + 2), 16);
        }

        System.out.println("\n--- PACKET ANALYSIS ---");
        System.out.println("\n1. ETHERNET LAYER:");
        System.out.printf(" Destination MAC : %02X:%02X:%02X:%02X:%02X:%02X\n",
                packet[0], packet[1], packet[2], packet[3], packet[4], packet[5]);
        System.out.printf(" Source MAC      : %02X:%02X:%02X:%02X:%02X:%02X\n",
                packet[6], packet[7], packet[8], packet[9], packet[10], packet[11]);

        System.out.println("\n2. IP LAYER:");
        System.out.printf(" Source IP       : %d.%d.%d.%d\n", packet[26], packet[27], packet[28], packet[29]);
        System.out.printf(" Destination IP  : %d.%d.%d.%d\n", packet[30], packet[31], packet[32], packet[33]);

        int protocol = packet[23];
        System.out.println(" Protocol Number : " + protocol + (protocol == 6 ? " (TCP)" : protocol == 17 ? " (UDP)" : " (Other)"));

        int srcPort = (packet[34] << 8) | packet[35];
        int destPort = (packet[36] << 8) | packet[37];

        if (protocol == 6) {
            System.out.println("\n3. TCP LAYER:");
            System.out.println(" Source Port     : " + srcPort);
            System.out.println(" Destination Port: " + destPort);
        } else if (protocol == 17) {
            System.out.println("\n3. UDP LAYER:");
            System.out.println(" Source Port     : " + srcPort);
            System.out.println(" Destination Port: " + destPort);
        }

        scanner.close();
    }
}