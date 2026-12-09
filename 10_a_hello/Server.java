import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Server {

    public static void main(String[] args) throws IOException {

        // Create a server socket on port 5000
        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server started on port 5000.");
        System.out.println("Waiting for client connection...");

        // Accept the client connection
        Socket socket = serverSocket.accept();

        System.out.println("Client connected!");

        // For another laptop:
        // Replace "localhost" in Client.java with this laptop's IPv4 address.
        // Both laptops must be connected to the same network.
        // Allow Java through Windows Firewall if prompted.

        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        String message;

        while (true) {

            // Receive message from client
            message = in.readLine();

            if (message == null || message.equalsIgnoreCase("exit")) {
                System.out.println("Client disconnected.");
                break;
            }

            System.out.println("Client: " + message);

            // Send reply to client
            System.out.print("You (Server): ");
            message = sc.nextLine();

            out.println(message);

            if (message.equalsIgnoreCase("exit")) {
                System.out.println("Closing connection...");
                break;
            }
        }

        socket.close();
        serverSocket.close();
        sc.close();

        System.out.println("Server stopped.");
    }
}
