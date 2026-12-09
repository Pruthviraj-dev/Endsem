import java.io.*;
import java.net.*;

public class TrigServer {
    public static void main(String[] args) throws Exception {
        int port = 7000;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Trigonometric Calculator Server running on port " + port + "...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected. Waiting for operations...\n");

        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        while (true) {
            // Receive operation choice as text.
            int choice = Integer.parseInt(in.readUTF());

            if (choice == 5) {
                System.out.println("Client requested to exit.");
                break;
            }

            if (choice < 1 || choice > 4) {
                out.writeUTF("Error: Invalid operation. Choose a number from 1 to 5.");
                out.flush();
                continue;
            }

            // Receive angle as text and convert it for calculation.
            double degrees = Double.parseDouble(in.readUTF());
            double radians = Math.toRadians(degrees);
            double result;
            String expression;

            switch (choice) {
                case 1:
                    expression = "sin(" + degrees + " degrees)";
                    result = Math.sin(radians);
                    break;
                case 2:
                    expression = "cos(" + degrees + " degrees)";
                    result = Math.cos(radians);
                    break;
                case 3:
                    expression = "tan(" + degrees + " degrees)";
                    // Tangent is undefined at 90 + k*180 degrees.
                    if (Math.abs((degrees - 90.0) / 180.0
                            - Math.rint((degrees - 90.0) / 180.0)) < 1e-10) {
                        String error = "Math Error: " + expression + " is not defined";
                        System.out.println(error);
                        out.writeUTF(error);
                        out.flush();
                        continue;
                    }
                    result = Math.tan(radians);
                    break;
                case 4:
                    expression = "cot(" + degrees + " degrees)";
                    // Cotangent is undefined at multiples of 180 degrees.
                    if (Math.abs(degrees / 180.0 - Math.rint(degrees / 180.0)) < 1e-10) {
                        String error = "Math Error: " + expression + " is not defined";
                        System.out.println(error);
                        out.writeUTF(error);
                        out.flush();
                        continue;
                    }
                    result = 1.0 / Math.tan(radians);
                    break;
                default:
                    out.writeUTF("Error: Invalid operation");
                    out.flush();
                    continue;
            }

            String response = "Calculation: " + expression + " = " + result;
            System.out.println("Received request: " + expression);
            System.out.println("Sending to client: " + response + "\n");

            // Send the complete calculation as readable text.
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

