package Laboratory10;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(8080)) {
            while (true) {
                System.out.println("Сервер ждёт клиента на порту 8080...");
                try (Socket client = server.accept();
                     DataInputStream input = new DataInputStream(client.getInputStream());
                     DataOutputStream output = new DataOutputStream(client.getOutputStream())) {

                    System.out.println("Подключился клиент: " + client.getInetAddress());
                    while (true) {
                        int number = input.readInt();
                        System.out.println("Получено от клиента: " + number);
                        long result = number + 1L;
                        output.writeLong(result);
                        output.flush();
                        System.out.println("Отправлено клиенту: " + result);
                    }
                } catch (EOFException e) {
                    System.out.println("Клиент отключился.");
                } catch (IOException e) {
                    System.out.println("Ошибка соединения: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка запуска сервера: " + e.getMessage());
        }
    }
}