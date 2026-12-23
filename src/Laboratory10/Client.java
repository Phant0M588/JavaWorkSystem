package Laboratory10;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 8080);
             DataInputStream input = new DataInputStream(socket.getInputStream());
             DataOutputStream output = new DataOutputStream(socket.getOutputStream());
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Подключено к серверу. Для выхода введите 0 или exit.");
            while (true) {
                System.out.print("Введите целое число: ");
                if (!scanner.hasNextLine()) break;
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("exit")) break;

                int number;
                try {
                    number = Integer.parseInt(line);
                } catch (NumberFormatException e) {
                    System.out.println("Введите целое число от -2147483648 до 2147483647.");
                    continue;
                }
                if (number == 0) break;

                output.writeInt(number);
                output.flush();
                System.out.println("Отправлено серверу: " + number);
                System.out.println("Ответ сервера: " + input.readLong());
            }
        } catch (IOException e) {
            System.out.println("Ошибка соединения: " + e.getMessage());
        }
    }
}