package Laboratory11;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatServer implements Runnable {
    static final String[] COLORS = {
            "\u001B[31m", "\u001B[32m", "\u001B[33m",
            "\u001B[34m", "\u001B[35m", "\u001B[36m"
    };
    static final String RESET = "\u001B[0m";
    static final String GRAY = "\u001B[90m";
    static final AtomicInteger counter = new AtomicInteger();
    static final Map<String, ChatServer> clients = new ConcurrentHashMap<>();

    final Socket socket;
    String name, colored;
    PrintWriter out;
    volatile String target;

    ChatServer(Socket socket) {
        this.socket = socket;
    }

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("Сервер запущен на порту 5000");
            while (true) {
                Socket s = server.accept();
                new Thread(new ChatServer(s)).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        boolean join = false;
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream()), true);

            while (true) {
                out.println("Введите имя (без пробелов):");
                String raw = in.readLine();
                if (raw == null) return;
                raw = raw.trim().replace("\u001B", "");
                if (raw.isEmpty() || raw.contains(" ")) continue;
                name = raw;
                colored = COLORS[counter.getAndIncrement() % COLORS.length] + raw + RESET;
                if (clients.putIfAbsent(raw.toLowerCase(), this) == null) {
                    join = true;
                    break;
                }
                out.println("Имя занято.");
            }

            out.println("Команды: /w имя текст | /to имя | /all | /users");
            out.println("Стили: **жирный** *курсив* __подчёркнутый__");
            broadcast(colored + " вошёл в чат");

            String line = in.readLine();
            while (line != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("/")) command(line);
                else if (target == null) broadcast(colored + ": " + format(line));
                else sendPrivate(target, line);
            }
        } catch (IOException e) {
        } finally {
            if (join) {
                clients.remove(name.toLowerCase(), this);
                broadcast(colored + " вышел");
            }
            try {
                socket.close();
            } catch (IOException e) {}
        }
    }

    void command(String line) {
        String[] p = line.split(" ", 3);
        switch (p[0]) {
            case "/w":
                if (p.length < 3) out.println("Использование: /w имя текст");
                else sendPrivate(p[1], p[2]);
                break;
            case "/to":
                if (p.length < 2) {
                    out.println("Использование: /to имя");
                    break;
                }
                ChatServer t = clients.get(p[1].toLowerCase());
                if (t == null) out.println("Пользователь не найден");
                else if (t == this) out.println("С собой нельзя");
                else {
                    target = t.name;
                    out.println("Личка с " + t.colored + ". /all — в общий чат");
                }
                break;
            case "/all":
                target = null;
                out.println("Вы в общем чате");
                break;
            case "/users":
                StringBuilder sb = new StringBuilder("Онлайн: ");
                for (ChatServer c : clients.values()) sb.append(c.colored).append(" ");
                out.println(sb);
                break;
            default:
                out.println("Команды: /w имя текст | /to имя | /all | /users");
        }
    }

    void sendPrivate(String toName, String text) {
        ChatServer to = clients.get(toName.toLowerCase());
        if (to == null) {
            out.println("Пользователь " + toName + " не найден");
            if (toName.equalsIgnoreCase(target)) {
                target = null;
                out.println("Вы вернулись в общий чат");
            }
            return;
        }
        text = format(text);
        to.out.println(GRAY + "[ЛС от " + RESET + colored + GRAY + "]" + RESET + " " + text);
        out.println(GRAY + "[ЛС для " + RESET + to.colored + GRAY + "]" + RESET + " " + text);
    }

    static String format(String text) {
        text = text.replace("\u001B", "");
        text = text.replaceAll("\\*\\*(?=\\S)(.+?)(?<=\\S)\\*\\*", "\u001B[1m$1\u001B[0m");
        text = text.replaceAll("__(?=\\S)(.+?)(?<=\\S)__",         "\u001B[4m$1\u001B[0m");
        text = text.replaceAll("\\*(?=\\S)(.+?)(?<=\\S)\\*",       "\u001B[3m$1\u001B[0m");
        return text + RESET;
    }

    static void broadcast(String msg) {
        System.out.println(msg);
        for (ChatServer c : clients.values()) c.out.println(msg);
    }
}