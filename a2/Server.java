/**
 * Descricao: Inicializa o servidor TCP da atividade 2 e cria uma thread por cliente.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
import java.net.*;
import java.io.*;
import java.util.logging.Logger;

public class Server {

    private static final Logger LOGGER = Logger.getLogger(Server.class.getName());

    /**
     * Ponto de entrada do servidor.
     * @param args argumentos de linha de comando (nao utilizados)
     */
    public static void main(String args[]) {
        try {
            int serverPort = 6666; // porta do servidor

            /* cria um socket e mapeia a porta para aguardar conexao */
            ServerSocket listenSocket = new ServerSocket(serverPort);

            while (true) {
                LOGGER.info("Servidor aguardando conexao ...");

                /* aguarda conexoes */
                Socket clientSocket = listenSocket.accept();

                LOGGER.info("Cliente conectado ... Criando thread ...");

                /* cria um thread para atender a conexao */
                ServerThread clientThread = new ServerThread(clientSocket);

                /* inicializa a thread */
                clientThread.start();
            } //while

        } catch (IOException e) {
            System.out.println("Listen socket:" + e.getMessage());
        } //catch
    } //main
} //class