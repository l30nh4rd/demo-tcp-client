package at.ac.hcw;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Minimal TCP client.
 * Usage: App text <message> 
 * .\gradlew run --args="text Hallo Welt"
 *        App file <path>   (any binary data, e.g. images)
 */
public class App {
    static final String HOST = "localhost";
    static final int PORT = 3000;

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || !(args[0].equals("text") || args[0].equals("file"))) {
            System.out.println("Usage: App text <message> | App file <path>");
            return;
        }

        try (Socket socket = new Socket(HOST, PORT);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {

            if (args[0].equals("text")) {
                out.writeUTF("TEXT");
                // Gradle's --args splits on spaces, so join the words back together
                out.writeUTF(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
            } else {
                Path file = Path.of(args[1]);
                byte[] data = Files.readAllBytes(file);
                out.writeUTF("FILE");
                out.writeUTF(file.getFileName().toString());
                out.writeLong(data.length);
                out.write(data);
            }
            out.flush();
            System.out.println("Server: " + in.readUTF());
        }
    }
}
