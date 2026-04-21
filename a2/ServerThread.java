/**
 * Descricao: Thread de atendimento da atividade 2 para comandos binarios de arquivos.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerThread extends Thread {

    private static final Logger LOGGER = Logger.getLogger(ServerThread.class.getName());
    private static final byte REQUEST_TYPE = 0x01;
    private static final byte RESPONSE_TYPE = 0x02;
    private static final byte CMD_ADD_FILE = 0x01;
    private static final byte CMD_DELETE_FILE = 0x02;
    private static final byte CMD_GET_FILES_LIST = 0x03;
    private static final byte CMD_GET_FILE = 0x04;
    private static final byte STATUS_SUCCESS = 0x01;
    private static final byte STATUS_ERROR = 0x02;

    DataInputStream in;
    DataOutputStream out;
    Socket clientSocket;

    /**
     * Cria a thread de atendimento para um cliente conectado.
     * @param clientSocket socket conectado ao cliente
     */
    public ServerThread(Socket clientSocket) {
        try {
            this.clientSocket = clientSocket;
            in = new DataInputStream(clientSocket.getInputStream());
            out = new DataOutputStream(clientSocket.getOutputStream());
        } catch (IOException ioe) {
            System.out.println("Connection:" + ioe.getMessage());
        } //catch
    } //construtor

    /**
     * Loop principal de leitura do protocolo binario e roteamento de comandos.
     */
    @Override
    public void run() {
        try {
            while (true) {
                int requestType;
                int requestCommand;
                int fileNameLength;

                try {
                    requestType = in.readUnsignedByte();
                    requestCommand = in.readUnsignedByte();
                    fileNameLength = in.readUnsignedByte();
                } catch (EOFException eof) {
                    LOGGER.info("Cliente encerrou a conexao.");
                    break;
                }

                byte[] fileNameBytes = new byte[fileNameLength];
                in.readFully(fileNameBytes);
                String fileName = new String(fileNameBytes, StandardCharsets.UTF_8);

                LOGGER.info("Requisicao recebida: tipo=" + requestType + ", comando=" + requestCommand + ", nome=" + fileName);

                if (requestType != REQUEST_TYPE) {
                    LOGGER.warning("Tipo de requisicao invalido: " + requestType);
                    writeResponse((byte) requestCommand, STATUS_ERROR);
                    continue;
                }

                if (requestCommand == CMD_ADD_FILE) {
                    AddFile addFile = new AddFile();
                    boolean saved = addFile.process(in, fileName);
                    writeResponse((byte) requestCommand, saved ? STATUS_SUCCESS : STATUS_ERROR);
                } else if (requestCommand == CMD_DELETE_FILE) {
                    DeleteFile deleteFile = new DeleteFile();
                    boolean deleted = deleteFile.process(fileName);
                    writeResponse((byte) requestCommand, deleted ? STATUS_SUCCESS : STATUS_ERROR);
                } else if (requestCommand == CMD_GET_FILES_LIST) {
                    GetFileList getFileList = new GetFileList();
                    String[] fileNames = getFileList.process();
                    if (fileNames == null) {
                        writeResponse((byte) requestCommand, STATUS_ERROR);
                    } else {
                        writeResponse((byte) requestCommand, STATUS_SUCCESS);
                        getFileList.write(out, fileNames);
                    }
                } else if (requestCommand == CMD_GET_FILE) {
                    GetFile getFile = new GetFile();
                    byte[] fileContent = getFile.process(fileName);
                    if (fileContent == null) {
                        writeResponse((byte) requestCommand, STATUS_ERROR);
                    } else {
                        writeResponse((byte) requestCommand, STATUS_SUCCESS);
                        getFile.write(out, fileContent);
                    }
                } else {
                    LOGGER.warning("Comando nao suportado: " + requestCommand);
                    writeResponse((byte) requestCommand, STATUS_ERROR);
                }
            }
        } catch (IOException ioe) {
            LOGGER.log(Level.SEVERE, "Erro de IO na thread do cliente", ioe);
        } finally {
            try {
                in.close();
                out.close();
                clientSocket.close();
            } catch (IOException ioe) {
                LOGGER.log(Level.WARNING, "Erro ao fechar recursos", ioe);
            }
        }
        LOGGER.info("Thread comunicacao cliente finalizada.");
    } //run

    /**
     * Escreve o cabecalho padrao de resposta.
     * @param command id do comando processado
     * @param status codigo de status da operacao
     * @throws IOException em falha de escrita no socket
     */
    private void writeResponse(byte command, byte status) throws IOException {
        out.writeByte(RESPONSE_TYPE);
        out.writeByte(command);
        out.writeByte(status);
        out.flush();
    }
} //class
