import java.io.*;
import java.net.*;

public class ChatCliente {

    private static final String SERVER = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {

        try (Socket socket = new Socket(SERVER, PORT)) {

            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);

            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            // Thread para receber mensagens do servidor
            Thread receiver = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Conexão encerrada.");
                }
            });

            receiver.start();

            // Enviar mensagens para o servidor
            String input;
            while ((input = console.readLine()) != null) {
                out.println(input);
                if (input.equalsIgnoreCase("/sair")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Erro ao conectar ao servidor: " + e.getMessage());
        }
    }
}
