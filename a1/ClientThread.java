import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Descricao: Thread de atendimento da atividade 1 que processa autenticacao e comandos textuais.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */
class ClientThread extends Thread {

    BufferedReader in;
    PrintWriter out;
    Socket clientSocket;
    private Users.UserData currentUser;      // usuário autenticado
    private CommandExecutor commandExecutor; // executor de comandos do usuário

    /**
     * Cria a thread de atendimento para um cliente.
     * @param clientSocket socket conectado com o cliente
     */
    public ClientThread(Socket clientSocket) {
        try {
            this.clientSocket = clientSocket;
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);

        } catch (IOException ioe) {
            System.out.println("Connection:" + ioe.getMessage());
        } //catch
    } //construtor

    /**
     * Loop principal de atendimento de comandos textuais do cliente.
     */
    @Override
    public void run() {
        try {
            String receivedCommand = "";
            
            while (true) {
                receivedCommand = in.readLine();   /* aguarda o envio de dados */
                
                // Verifica se conexão foi fechada
                if (receivedCommand == null) {
                    break;
                }
                
                // Ignora linhas vazias
                if (receivedCommand.trim().isEmpty()) {
                    continue;
                }

                System.out.println("Cliente disse: " + receivedCommand);

                if (receivedCommand.equals("EXIT")) {
                    if (currentUser != null) {
                        System.out.println("Desconectando usuário: " + currentUser.getUser());
                        currentUser = null;
                        commandExecutor = null;
                    }
                    break;
                }
                
                // Processa comando CONNECT
                if (receivedCommand.startsWith("CONNECT ")) {
                    String response = processConnect(receivedCommand);
                    out.println(response);
                    out.println("---END---");
                    continue;
                }
                
                // Verifica se usuário está autenticado para outros comandos
                if (currentUser == null) {
                    out.println("ERROR: Você não está autenticado. Use CONNECT user password");
                    out.println("---END---");
                    continue;
                }
                
                // Processa comandos do usuário autenticado (com trim para remover espaços)
                String command = receivedCommand.trim().toUpperCase();
                
                if (command.equals("PWD")) {
                    out.println(commandExecutor.executePwd());
                    out.println("---END---");
                } else if (command.startsWith("CHDIR")) {
                    String[] parts = receivedCommand.trim().split("\\s+", 2);
                    if (parts.length < 2) {
                        out.println("ERROR");
                    } else {
                        out.println(commandExecutor.executeChdir(parts[1]));
                    }
                    out.println("---END---");
                } else if (command.equals("GETFILES")) {
                    String[] lines = commandExecutor.executeGetFiles().split("\n");
                    for (String l : lines) {
                        out.println(l);
                    }
                    out.println("---END---");
                } else if (command.equals("GETDIRS")) {
                    String[] lines = commandExecutor.executeGetDirs().split("\n");
                    for (String l : lines) {
                        out.println(l);
                    }
                    out.println("---END---");
                } else {
                    out.println("ERROR");
                    out.println("---END---");
                }
            }
        } catch (EOFException eofe) {
            System.out.println("EOF: " + eofe.getMessage());
        } catch (IOException ioe) {
            System.out.println("IOE: " + ioe.getMessage());
        } finally {
            try {
                in.close();
                out.close();
                clientSocket.close();
            } catch (IOException ioe) {
                System.err.println("IOE: " + ioe);
            }
        }
        System.out.println("Thread comunicação cliente finalizada.");
    } //run
    
    /**
     * Processa o comando CONNECT user password
     * @param command String no formato "CONNECT user password"
     * @return "SUCCESS" se autenticação OK, "ERROR" caso contrário
     */
    private String processConnect(String command) {
        try {
            // Parse do comando: "CONNECT user password"
            String[] parts = command.split(" ", 3);
            
            if (parts.length < 3) {
                return "ERROR";
            }
            
            String user = parts[1];
            String password = parts[2];
            
            // Busca o usuário na lista de usuários
            Users.UserData userData = Users.getUsers().get(user);
            
            if (userData == null) {
                System.out.println("Usuário não encontrado: " + user);
                return "ERROR";
            }
            
            // SERVIDOR recebe o hash SHA-512 do cliente
            String hashPasswordReceived = password;
            
            // SERVIDOR compara com o hash armazenado
            if (hashPasswordReceived.equals(userData.getSenha())) {
                System.out.println("Autenticação bem-sucedida para: " + user);
                this.currentUser = userData;
                // Cria executor de comandos para o diretório do usuário
                this.commandExecutor = new CommandExecutor(userData.getRepositorio());
                System.out.println("Repositório acessível: " + userData.getRepositorio());
                return "SUCCESS";
            } else {
                System.out.println("Credênciais inválidas " + user);
                return "ERROR";
            }
        } catch (Exception e) {
            System.out.println("Erro ao processar CONNECT: " + e.getMessage());
            return "ERROR";
        }
    }
} //class
