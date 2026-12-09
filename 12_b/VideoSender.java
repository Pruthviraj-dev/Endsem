import java.io.*;
import java.net.*;
import java.util.Scanner;

public class VideoSender {
    public static void main(String[] args) throws Exception {
        String serverAddress = "localhost";
        // Replace localhost with the receiver's IPv4 address
        // when transferring between two computers.

        int port = 7200;

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter path of the video file to send: ");
        String path = scanner.nextLine().trim();

        File file = new File(path);

        if (!file.exists() || !file.isFile()) {
            System.out.println("File not found.");
            scanner.close();
            return;
        }

        String name = file.getName().toLowerCase();

        if (!(name.endsWith(".mp4") ||
              name.endsWith(".mkv") ||
              name.endsWith(".avi") ||
              name.endsWith(".mov") ||
              name.endsWith(".wmv") ||
              name.endsWith(".webm"))) {

            System.out.println("Unsupported video file type.");
            scanner.close();
            return;
        }

        System.out.println("File: " + file.getName());
        System.out.println("Size: " + file.length() + " bytes");

        Socket socket = new Socket(serverAddress, port);

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        FileInputStream fileIn = new FileInputStream(file);

        // Send filename and file size.
        out.writeUTF(file.getName());
        out.writeLong(file.length());

        // Send video file contents.
        byte[] buffer = new byte[8192];
        long sent = 0;
        int count;

        while ((count = fileIn.read(buffer)) != -1) {
            out.write(buffer, 0, count);
            sent += count;
        }

        out.flush();

        System.out.println("Transfer completed.");
        System.out.println("Sent " + sent + " bytes.");

        fileIn.close();
        out.close();
        socket.close();
        scanner.close();
    }
}
