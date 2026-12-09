import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Sender {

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

        String serverAddress = "localhost";
        int port = 5000;

        // For another laptop, replace localhost with the server's IPv4 address.
        // Example: String serverAddress = "192.168.1.5";

        Scanner sc = new Scanner(System.in);

        System.out.println("===== TCP FILE TRANSFER =====");
        System.out.println("1. Send an existing file");
        System.out.println("2. Create a text file and send it");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        File file;

        if (choice == 1) {

            System.out.print("Enter complete file path: ");
            String path = sc.nextLine();

            file = new File(path);

            if (!file.exists() || !file.isFile()) {
                System.out.println("File not found!");
                sc.close();
                return;
            }

        } else if (choice == 2) {

            System.out.print("Enter filename (with .txt extension): ");
            String name = sc.nextLine();

            if (!name.toLowerCase().endsWith(".txt")) {
                System.out.println("Only .txt is allowed for new files.");
                sc.close();
                return;
            }

            file = new File(name);

            System.out.println("Enter file content. Type END on a new line to finish:");

            FileWriter writer = new FileWriter(file);

            while (true) {
                String line = sc.nextLine();

                if (line.equals("END"))
                    break;

                writer.write(line + System.lineSeparator());
            }

            writer.close();

        } else {

            System.out.println("Invalid choice!");
            sc.close();
            return;
        }

        if (!isAllowed(file.getName())) {
            System.out.println("Unsupported file format!");
            System.out.println("Allowed: .txt, .pdf, .doc, .docx, .rtf, .odt");
            sc.close();
            return;
        }

        if (!file.canRead()) {
            System.out.println("File cannot be read.");
            sc.close();
            return;
        }

        System.out.println("\nFile Name: " + file.getName());
        System.out.println("File Size: " + file.length() + " bytes");

        Socket socket = new Socket(serverAddress, port);

        DataOutputStream out =
                new DataOutputStream(socket.getOutputStream());

        FileInputStream fileIn = new FileInputStream(file);

        // Send filename and file size first
        out.writeUTF(file.getName());
        out.writeLong(file.length());

        // Send file contents
        byte[] buffer = new byte[4096];
        int bytesRead;
        long totalSent = 0;

        System.out.println("\nSending file...");

        while ((bytesRead = fileIn.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
            totalSent += bytesRead;
        }

        out.flush();

        System.out.println("File sent successfully!");
        System.out.println("Total bytes sent: " + totalSent);

        fileIn.close();
        socket.close();
        sc.close();
    }
}
