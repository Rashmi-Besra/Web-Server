import java.io.*;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RequestHandler implements Runnable {

    private Socket socket;
    private int clientId;

    public RequestHandler(Socket socket, int clientId) {
        this.socket = socket;
        this.clientId = clientId;
    }

    public void run() {

        try {

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            OutputStream out = socket.getOutputStream();

            String requestLine = in.readLine();

            if (requestLine == null) {
                socket.close();
                return;
            }

            System.out.println("[SERVER - CLIENT" + clientId + "] " + requestLine);

            String[] parts = requestLine.split(" ");
            String path = parts[1];

            if (path.equals("/"))
                path = "/index.html";

            File file = new File("." + path);

            if (file.exists()) {

                send200Response(out, file);

                log("CLIENT" + clientId + " requested " + path + " -> 200 OK");

            } else {

                send404Response(out);

                log("CLIENT" + clientId + " requested " + path + " -> 404 NOT FOUND");
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void send200Response(OutputStream out, File file) throws IOException {

        PrintWriter header = new PrintWriter(out);

        String contentType = getContentType(file.getName());

        header.println("HTTP/1.0 200 OK");
        header.println("Content-Type: " + contentType);
        header.println("Content-Length: " + file.length());
        header.println();
        header.flush();

        FileInputStream fis = new FileInputStream(file);

        byte[] buffer = new byte[4096];
        int bytes;

        while ((bytes = fis.read(buffer)) != -1) {
            out.write(buffer, 0, bytes);
        }

        fis.close();
    }

    private void send404Response(OutputStream out) throws IOException {

        PrintWriter header = new PrintWriter(out);

        String body =
                "<html><title>Error</title><body><h1>404 File Not Found</h1></body></html>";

        header.println("HTTP/1.0 404 Not Found");
        header.println("Content-Type: text/html");
        header.println("Content-Length: " + body.length());
        header.println();
        header.println(body);
        header.flush();
    }

    private String getContentType(String fileName) {

        if (fileName.endsWith(".html") || fileName.endsWith(".htm"))
            return "text/html";

        if (fileName.endsWith(".css"))
            return "text/css";

        if (fileName.endsWith(".js"))
            return "application/javascript";

        if (fileName.endsWith(".png"))
            return "image/png";

        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg"))
            return "image/jpeg";

        if (fileName.endsWith(".txt"))
            return "text/plain";

        return "application/octet-stream";
    }

    private void log(String message) {

        try {

            FileWriter fw = new FileWriter("server.log", true);

            String time =
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                            .format(new Date());

            fw.write("[" + time + "] " + message + "\n");

            fw.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}