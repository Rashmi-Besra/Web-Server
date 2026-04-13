import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

public class WebServer {

    private int port;
    private int clientCounter = 0;

    public WebServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {

        ServerSocket serverSocket = new ServerSocket(port);

        System.out.println("[SERVER] Server started on port " + port);

        while (true) {

            Socket clientSocket = serverSocket.accept();
            clientCounter++;

            System.out.println("[SERVER] Client " + clientCounter + " connected");

            RequestHandler handler = new RequestHandler(clientSocket, clientCounter);

            Thread thread = new Thread(handler);
            thread.start();
        }
    }
}