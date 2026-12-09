import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalcClient {
    public static void main(String[] args) throws Exception {
        String serverAddress = "localhost"; // Replace with server IPv4 address for another computer
        int port = 6000;

        Socket socket = new Socket(serverAddress, port);
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        Scanner scanner = new Scanner(System.in);

        System.out.println("Connected to Calculator Server.");

        while (true) {
            System.out.println("\n--- Calculator Menu ---");
            System.out.println("1. Addition (+)");
            System.out.println("2. Subtraction (-)");
            System.out.println("3. Multiplication (*)");
            System.out.println("4. Division (/)");
            System.out.println("5. Exit");
            System.out.print("Enter your choice (1-5): ");

            int choice = scanner.nextInt();

            // Send the choice as text so it is easier to identify in Wireshark.
            out.writeUTF(String.valueOf(choice));
            out.flush();

            if (choice == 5) {
                System.out.println("Exiting the calculator...");
                break;
            }

            if (choice >= 1 && choice <= 4) {
                System.out.print("Enter first number: ");
                double num1 = scanner.nextDouble();
                System.out.print("Enter second number: ");
                double num2 = scanner.nextDouble();

                // Send both numbers as text rather than binary double values.
                out.writeUTF(String.valueOf(num1));
                out.writeUTF(String.valueOf(num2));
                out.flush();

                // The server returns a readable calculation or error message.
                String response = in.readUTF();
                System.out.println(">> Server: " + response);
            } else {
                System.out.println("Invalid choice. Please pick a number from 1 to 5.");
            }
        }

        scanner.close();
        in.close();
        out.close();
        socket.close();
    }
}

