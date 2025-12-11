import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {

    private static final int PORT = 12345;
    // Lista thread-safe de clientes
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Servidor iniciado na porta " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Novo cliente conectado: " + socket.getInetAddress());

                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                handler.start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Envia mensagem para todos os clientes, exceto o remetente
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler c : clients) {
            if (c != sender) {
                c.sendMessage(message);
            }
        }
    }

    // Classe responsável por tratar cada cliente individualmente
    static class ClientHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void sendMessage(String msg) {
            out.println(msg);
        }

        @Override
        public void run() {
            try {
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Digite seu nome:");
                name = in.readLine();

                System.out.println(name + " entrou no chat.");
                broadcast("📢 " + name + " entrou no chat!", this);

                String message;
                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("/sair")) {
                        break;
                    }

                    System.out.println(name + ": " + message);
                    broadcast(name + ": " + message, this);
                }

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    System.out.println(name + " saiu do chat.");
                    broadcast("📢 " + name + " saiu do chat!", this);
                    clients.remove(this);
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
