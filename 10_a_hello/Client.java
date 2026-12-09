import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) throws IOException {

        // Connect to the server running on this laptop
        Socket socket = new Socket("localhost", 5000);

        // For another laptop:
        // Replace "localhost" with the server laptop's IPv4 address.
        // Example: new Socket("192.168.1.5", 5000);
        // Both laptops must be on the same network.
        // Allow Java through Windows Firewall if necessary.

        System.out.println("Connected to server!");
        System.out.println("Type 'exit' to close the connection.");

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        String message;

        while (true) {

            // Send message to server
            System.out.print("You (Client): ");
            message = sc.nextLine();

            out.println(message);

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            // Receive reply from server
            message = in.readLine();

            if (message == null || message.equalsIgnoreCase("exit")) {
                System.out.println("Server disconnected.");
                break;
            }

            System.out.println("Server: " + message);
        }

        socket.close();
        sc.close();

        System.out.println("Client stopped.");
    }
}
