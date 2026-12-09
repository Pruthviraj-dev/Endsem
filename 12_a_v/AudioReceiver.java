import java.io.*;
import java.net.*;

public class AudioReceiver {
    public static void main(String[] args) throws Exception {
        int port = 7100;

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Audio Receiver running on port " + port + "...");
        System.out.println("Waiting for sender...");

        Socket socket = serverSocket.accept();
        System.out.println("Sender connected.");

        DataInputStream in =
                new DataInputStream(socket.getInputStream());

        String fileName = new File(in.readUTF()).getName();
        long fileSize = in.readLong();

        String name = fileName.toLowerCase();

        if (!(name.endsWith(".mp3") ||
              name.endsWith(".wav") ||
              name.endsWith(".aac") ||
              name.endsWith(".m4a") ||
              name.endsWith(".ogg") ||
              name.endsWith(".flac"))) {

            System.out.println("Unsupported audio file type.");
            in.close();
            socket.close();
            serverSocket.close();
            return;
        }

        String outputName = "received_" + fileName;
        long received = 0;

        FileOutputStream fileOut =
                new FileOutputStream(outputName);

        byte[] buffer = new byte[8192];

        while (received < fileSize) {
            int bytesToRead = (int) Math.min(
                    buffer.length, fileSize - received);

            int count = in.read(buffer, 0, bytesToRead);

            if (count == -1) {
                break;
            }

            fileOut.write(buffer, 0, count);
            received += count;
        }

        fileOut.close();

        if (received == fileSize) {
            System.out.println("Transfer completed successfully.");
            System.out.println("Received file: " + outputName);
            System.out.println("File size: " + received + " bytes");
        } else {
            System.out.println("Transfer incomplete.");
            System.out.println("Received " + received +
                    " of " + fileSize + " bytes.");
        }

        in.close();
        socket.close();
        serverSocket.close();
    }
}
