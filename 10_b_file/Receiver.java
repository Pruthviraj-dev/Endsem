import java.io.*;
import java.net.*;

public class Receiver {

    static boolean isAllowed(String name) {
        name = name.toLowerCase();

        return name.endsWith(".txt")
                || name.endsWith(".pdf")
                || name.endsWith(".doc")
                || name.endsWith(".docx")
                || name.endsWith(".rtf")
                || name.endsWith(".odt");
    }

    public static void main(String[] args) throws Exception {

        int port = 5000;

        ServerSocket serverSocket = new ServerSocket(port);

        System.out.println("Receiver listening on port " + port + "...");
        System.out.println("Waiting for sender...");

        Socket socket = serverSocket.accept();

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        System.out.println("Sender connected!");

        // Receive file information
        String fileName = in.readUTF();
        long fileSize = in.readLong();

        if (!isAllowed(fileName) || fileSize < 0) {
            System.out.println("Transfer rejected: unsupported file.");
            socket.close();
            serverSocket.close();
            return;
        }

        // Use only the filename, not any supplied directory path
        fileName = new File(fileName).getName();

        String saveAs = "received_" + fileName;

        System.out.println("\nReceiving file: " + fileName);
        System.out.println("File size: " + fileSize + " bytes");

        FileOutputStream fileOut = new FileOutputStream(saveAs);

        byte[] buffer = new byte[4096];
        long totalReceived = 0;

        while (totalReceived < fileSize) {

            int bytesToRead = (int) Math.min(
                    buffer.length, fileSize - totalReceived);

            int bytesRead = in.read(buffer, 0, bytesToRead);

            if (bytesRead == -1)
                break;

            fileOut.write(buffer, 0, bytesRead);
            totalReceived += bytesRead;
        }

        fileOut.close();

        if (totalReceived == fileSize) {
            System.out.println("File received successfully!");
            System.out.println("Saved as: " + saveAs);
            System.out.println("Total bytes received: " + totalReceived);
        } else {
            System.out.println("Transfer incomplete.");
        }

        socket.close();
        serverSocket.close();
    }
}
