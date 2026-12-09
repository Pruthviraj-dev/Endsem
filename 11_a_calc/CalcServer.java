import java.io.*;
import java.net.*;

public class CalcServer {
    public static void main(String[] args) throws Exception {
        int port = 6000;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Calculator Server running on port " + port + "...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected. Waiting for operations...\n");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        while (true) {
            // Receive the operation choice as text.
            int choice = Integer.parseInt(in.readUTF());

            if (choice == 5) {
                System.out.println("Client requested to exit.");
                break;
            }

            if (choice < 1 || choice > 4) {
                out.writeUTF("Error: Invalid operation");
                out.flush();
                continue;
            }

            // Receive the numbers as text and convert them to doubles for calculation.
            double num1 = Double.parseDouble(in.readUTF());
            double num2 = Double.parseDouble(in.readUTF());

            String expression;
            double result;

            switch (choice) {
                case 1:
                    expression = num1 + " + " + num2;
                    result = num1 + num2;
                    break;
                case 2:
                    expression = num1 + " - " + num2;
                    result = num1 - num2;
                    break;
                case 3:
                    expression = num1 + " * " + num2;
                    result = num1 * num2;
                    break;
                case 4:
                    expression = num1 + " / " + num2;
                    if (num2 == 0) {
                        String error = "Math Error: Division by zero is not defined (" + expression + ")";
                        System.out.println(error);
                        out.writeUTF(error);
                        out.flush();
                        continue;
                    }
                    result = num1 / num2;
                    break;
                default:
                    // The earlier validation makes this branch unnecessary in normal use.
                    out.writeUTF("Error: Invalid operation");
                    out.flush();
                    continue;
            }

            String response = "Calculation: " + expression + " = " + result;
            System.out.println("Received calculation request: " + expression);
            System.out.println("Sending to client: " + response);

            // Send the complete calculation as readable text for Wireshark analysis.
            out.writeUTF(response);
            out.flush();
        }

        System.out.println("Closing server connections...");
        in.close();
        out.close();
        socket.close();
        serverSocket.close();
    }
}

