/**
 * Descricao: Cliente TCP da atividade 1 para autenticacao e execucao de comandos textuais.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */

import java.net.*;
import java.io.*;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;


public class Client {
    /**
     * Ponto de entrada do cliente.
     * @param args argumentos de linha de comando (nao utilizados)
     */
	public static void main (String args[]) {
	    Socket clientSocket = null; // socket do cliente
            Scanner reader = new Scanner(System.in); // ler mensagens via teclado
            
            try{
                /* Endereço e porta do servidor */
                int serverPort = 6666;   
                InetAddress serverAddr = InetAddress.getByName("127.0.0.1");
                
                /* conecta com o servidor */  
                clientSocket = new Socket(serverAddr, serverPort);  
                
                /* cria objetos de leitura e escrita */
                PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
                
                /* Exibe instruções ao cliente */
                System.out.println("\n=== Bem-vindo ao Cliente TCP ===");
                System.out.println("Comandos disponíveis:");
                System.out.println("  CONNECT <user> <password> - Autentica no servidor");
                System.out.println("  PWD                        - Exibe o diretório corrente");
                System.out.println("  CHDIR <path>               - Altera o diretório corrente");
                System.out.println("  GETFILES                   - Lista arquivos do diretório");
                System.out.println("  GETDIRS                    - Lista diretórios do diretório");
                System.out.println("  EXIT                       - Finaliza a conexão");
                System.out.println("===================================\n");
                
                /* protocolo de comunicação */
                String buffer = "";
                while (true) {
                    System.out.print("Mensagem: ");
                    buffer = reader.nextLine(); // lê mensagem via teclado
                    
                    // Ignora linhas vazias
                    if (buffer.trim().isEmpty()) {
                        continue;
                    }
                
                    // Se for comando CONNECT, hasheia a senha antes de enviar
                    if (buffer.startsWith("CONNECT ")) {
                        String[] parts = buffer.split(" ", 3);
                        if (parts.length == 3) {
                            String user = parts[1];
                            String password = parts[2];
                            String hashedPassword = HashUtil.sha512(password);
                            buffer = "CONNECT " + user + " " + hashedPassword;
                        }
                    }
                    
                    out.println(buffer);      	// envia a mensagem para o servidor
		
                    if (buffer.equals("EXIT")) break;
                    
                    // Lê resposta - pode ser múltiplas linhas até ---END---
                    String response = in.readLine();
                    if (response != null) {
                        System.out.println("Server disse: " + response);
                        
                        // Se houver mais linhas (até ---END---), lê todas
                        if (!response.equals("---END---")) {
                            while (true) {
                                String nextLine = in.readLine();
                                if (nextLine == null || nextLine.equals("---END---")) {
                                    break;
                                }
                                System.out.println("Server disse: " + nextLine);
                            }
                        }
                    }
                } 
	    } catch (UnknownHostException ue){
		System.out.println("Socket:" + ue.getMessage());
            } catch (EOFException eofe){
		System.out.println("EOF:" + eofe.getMessage());
            } catch (IOException ioe){
		System.out.println("IO:" + ioe.getMessage());
            } finally {
                try {
                    if (clientSocket != null) {
                        clientSocket.close();
                    }
                } catch (IOException ioe) {
                    System.out.println("IO: " + ioe);;
                }
            }
     } //main
} //class
