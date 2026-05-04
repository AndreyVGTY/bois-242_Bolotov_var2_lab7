import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class EchoServer {
    private static final int DEFAULT_PORT = 12345;

    public static void main(String[] args) {
        int port = getPort(args);
        String secret = getSecret(args);

        System.out.println("Сервер запущен на порту " + port);
        if (secret != null) {
            System.out.println("Включена проверка свой-чужой по секретному слову.");
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Подключился клиент: " + clientSocket.getInetAddress());
                handleClient(clientSocket, secret);
            }
        } catch (IOException e) {
            System.err.println("Ошибка в работе сервера: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket, String secret) {
        try (clientSocket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            if (secret != null && !checkClient(in, out, secret)) {
                System.out.println("Клиент не прошел проверку: " + clientSocket.getInetAddress());
                return;
            }

            int messageNumber = 1;
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                System.out.println("Получено от клиента: " + inputLine);
                out.println("[" + messageNumber + "] " + inputLine);
                messageNumber++;
            }

            System.out.println("Клиент отключился: " + clientSocket.getInetAddress());
        } catch (IOException e) {
            System.err.println("Ошибка при обработке клиента: " + e.getMessage());
        }
    }

    private static boolean checkClient(BufferedReader in, PrintWriter out, String secret) throws IOException {
        String authLine = in.readLine();

        if (("AUTH " + secret).equals(authLine)) {
            out.println("AUTH OK");
            return true;
        }

        out.println("AUTH ERROR");
        return false;
    }

    private static int getPort(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }

        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.err.println("Некорректный порт, используется порт по умолчанию: " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    private static String getSecret(String[] args) {
        if (args.length < 2 || args[1].isBlank()) {
            return null;
        }

        return args[1];
    }
}
