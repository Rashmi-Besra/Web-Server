import java.io.IOException;

public class ServerInitializer {

    public static void main(String[] args) {

        int port = 8080;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                System.out.println("Invalid port. Using default 8080");
            }
        }

        try {
            WebServer server = new WebServer(port);
            server.start();
        } catch (IOException e) {
            System.out.println("Error starting server: " + e.getMessage());
        }
    }
}