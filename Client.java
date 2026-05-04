import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

public class Client {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 12345;

    public static void main(String[] args) {
        String host = getHost(args);
        int port = getPort(args);
        String secret = getSecret(args);

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader stdIn = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            if (secret != null && !authorize(in, out, secret)) {
                System.out.println("Сервер отклонил подключение.");
                return;
            }

            System.out.println("Подключено к серверу " + host + ":" + port);
            System.out.println("Вводите строки (Ctrl+D/Ctrl+C для выхода):");

            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
                out.println(userInput);

                String response = in.readLine();
                if (response == null) {
                    System.out.println("Сервер закрыл соединение.");
                    break;
                }

                System.out.println("Ответ сервера: " + response);
            }
        } catch (UnknownHostException e) {
            System.err.println("Неизвестный хост: " + host);
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static boolean authorize(BufferedReader in, PrintWriter out, String secret) throws IOException {
        out.println("AUTH " + secret);
        String response = in.readLine();
        return "AUTH OK".equals(response);
    }

    private static String getHost(String[] args) {
        if (args.length == 0 || args[0].isBlank()) {
            return DEFAULT_HOST;
        }

        return args[0];
    }

    private static int getPort(String[] args) {
        if (args.length < 2) {
            return DEFAULT_PORT;
        }

        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("Некорректный порт, используется порт по умолчанию: " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }

    private static String getSecret(String[] args) {
        if (args.length < 3 || args[2].isBlank()) {
            return null;
        }

        return args[2];
    }
}
