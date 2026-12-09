import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TrigClient {
    public static void main(String[] args) throws Exception {
        String serverAddress = "localhost"; // Use server IPv4 address on another computer
        int port = 7000;

        Socket socket = new Socket(serverAddress, port);
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        Scanner scanner = new Scanner(System.in);

        System.out.println("Connected to Trigonometric Calculator Server.");

        while (true) {
            System.out.println("\n--- Trigonometric Menu ---");
            System.out.println("1. Sine (sin)");
            System.out.println("2. Cosine (cos)");
            System.out.println("3. Tangent (tan)");
            System.out.println("4. Cotangent (cot)");
            System.out.println("5. Exit");
            System.out.print("Enter your choice (1-5): ");

            int choice = scanner.nextInt();

            // Send the choice as text for readable Wireshark inspection.
            out.writeUTF(String.valueOf(choice));
            out.flush();

            if (choice == 5) {
                System.out.println("Exiting the calculator...");
                break;
            }

            if (choice >= 1 && choice <= 4) {
                System.out.print("Enter angle in degrees: ");
                double degrees = scanner.nextDouble();

                // Send the angle as text instead of binary double data.
                out.writeUTF(String.valueOf(degrees));
                out.flush();

                String response = in.readUTF();
                System.out.println(">> Server: " + response);
            } else {
                String response = in.readUTF();
                System.out.println(">> Server: " + response);
            }
        }

        scanner.close();
        in.close();
        out.close();
        socket.close();
    }
}

