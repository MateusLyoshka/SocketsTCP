/**
 * Descricao: Inicializa o servidor TCP da atividade 1 e cria uma thread por cliente.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */
import java.net.*;
import java.io.*;


public class Server {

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
                System.out.println("Servidor aguardando conexao ...");

                /* aguarda conexoes */
                Socket clientSocket = listenSocket.accept();

                System.out.println("Cliente conectado ... Criando thread ...");

                /* cria um thread para atender a conexao */
                ClientThread clientThread = new ClientThread(clientSocket);

                /* inicializa a thread */
                clientThread.start();
            } //while

        } catch (IOException e) {
            System.out.println("Listen socket:" + e.getMessage());
        } //catch
    } //main
} //class
