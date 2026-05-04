import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class NetworkScanner {
    private static final int DEFAULT_PORT = 12345;
    private static final int CONNECT_TIMEOUT_MS = 500;

    public static void main(String[] args) throws SocketException {
        String myIp = getMyIp();
        String baseIp = getBaseIp(args, myIp);
        int port = getPort(args);
        String secret = getSecret(args);

        System.out.println("Мой IP: " + myIp);
        System.out.println("Сканируем сеть " + baseIp + "1-254 на наличие эхо-серверов...");

        for (int i = 1; i <= 254; i++) {
            String ip = baseIp + i;

            if (ip.equals(myIp)) {
                continue;
            }

            checkAddress(ip, port, secret);
        }

        System.out.println("Сканирование завершено.");
    }

    private static void checkAddress(String ip, int port, String secret) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip, port), CONNECT_TIMEOUT_MS);

            try (BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                if (secret != null) {
                    out.println("AUTH " + secret);
                    if (!"AUTH OK".equals(in.readLine())) {
                        System.out.println("Найден сервер на " + ip + ", но секрет не подошел.");
                        return;
                    }
                }

                out.println("ping");
                String response = in.readLine();
                System.out.println("Найден эхо-сервер на " + ip + ". Ответ: " + response);
            }
        } catch (IOException e) {
            // Сервер на этом адресе не найден. Для сканера это нормальная ситуация.
        }
    }

    private static String getMyIp() throws SocketException {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (IOException e) {
            throw new SocketException("Не удалось определить IP текущего компьютера: " + e.getMessage());
        }
    }

    private static String getBaseIp(String[] args, String myIp) {
        if (args.length > 0 && !args[0].isBlank()) {
            return args[0].endsWith(".") ? args[0] : args[0] + ".";
        }

        int lastDotIndex = myIp.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "192.168.1.";
        }

        return myIp.substring(0, lastDotIndex + 1);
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
