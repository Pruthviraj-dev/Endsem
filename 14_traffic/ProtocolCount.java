import java.io.*;
import java.util.*;

public class ProtocolCount {

    public static void main(String[] args) {

        String inputFile = "packet.csv";
        String outputFile = "protocol_count.csv";

        Map<String, Integer> protocolCount = new TreeMap<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(inputFile))) {

            String header = br.readLine();

            if (header == null) {
                System.out.println("CSV file is empty.");
                return;
            }

            // Find the Protocol column
            String[] columns = header.split(",", -1);
            int protocolIndex = -1;

            for (int i = 0; i < columns.length; i++) {
                if (columns[i].trim().replace("\"", "")
                        .equalsIgnoreCase("Protocol")) {
                    protocolIndex = i;
                    break;
                }
            }

            if (protocolIndex == -1) {
                System.out.println("Protocol column not found.");
                return;
            }

            String line;
            int totalPackets = 0;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] values = line.split(",", -1);

                if (protocolIndex >= values.length) {
                    continue;
                }

                String protocol = values[protocolIndex]
                        .trim()
                        .replace("\"", "");

                if (protocol.isEmpty()) {
                    protocol = "UNKNOWN";
                }

                // Count any protocol automatically
                protocolCount.put(
                        protocol,
                        protocolCount.getOrDefault(protocol, 0) + 1
                );

                totalPackets++;
            }

            // Write the results to a new CSV file
            try (PrintWriter pw = new PrintWriter(
                    new FileWriter(outputFile))) {

                pw.println("Protocol,Packet_Count,Percentage");

                for (Map.Entry<String, Integer> entry
                        : protocolCount.entrySet()) {

                    String protocol = entry.getKey();
                    int count = entry.getValue();

                    double percentage = totalPackets == 0
                            ? 0.0
                            : (count * 100.0 / totalPackets);

                    pw.printf(Locale.US, "%s,%d,%.2f%%%n",
                            protocol, count, percentage);
                }

                pw.printf("TOTAL,%d,100.00%%%n", totalPackets);
            }

            System.out.println("Protocol analysis completed!");
            System.out.println("Total packets: " + totalPackets);
            System.out.println("Unique protocols: " + protocolCount.size());
            System.out.println("Output saved to: " + outputFile);

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
