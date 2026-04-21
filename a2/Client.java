import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Descricao: Cliente TCP binario da atividade 2 com menu para operacoes de arquivos.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
public class Client {
    private static final Logger LOGGER = Logger.getLogger(Client.class.getName());
    private static final byte REQUEST_TYPE = 0x01;
    private static final byte RESPONSE_TYPE = 0x02;
    private static final byte CMD_ADD_FILE = 0x01;
    private static final byte CMD_DELETE_FILE = 0x02;
    private static final byte CMD_GET_FILES_LIST = 0x03;
    private static final byte CMD_GET_FILE = 0x04;
    private static final byte STATUS_SUCCESS = 0x01;
    private static final String LOCAL_DOWNLOAD_DIR = "./client_files";

    /**
     * Ponto de entrada do cliente.
     * @param args argumentos de linha de comando (nao utilizados)
     */
    public static void main(String[] args) {
        Scanner inputScanner = new Scanner(System.in);

        try {
            int serverPort = 6666;
            InetAddress serverAddr = InetAddress.getByName("127.0.0.1");

            try (
                    Socket clientSocket = new Socket(serverAddr, serverPort);
                    DataInputStream inputStream = new DataInputStream(clientSocket.getInputStream());
                    DataOutputStream outputStream = new DataOutputStream(clientSocket.getOutputStream())) {

                while (true) {
                    System.out.println();
                    System.out.println("Escolha uma operacao:");
                    System.out.println("1 - ADD");
                    System.out.println("2 - DELETE");
                    System.out.println("3 - GETFILESLIST");
                    System.out.println("4 - GETFILE");
                    System.out.println("FIM - Encerrar");
                    System.out.print("Opcao: ");

                    String selectedOption = inputScanner.nextLine().trim();

                    if (selectedOption.equalsIgnoreCase("FIM")) {
                        break;
                    }

                    switch (selectedOption) {
                        case "1":
                            sendAddFile(inputScanner, outputStream, inputStream);
                            break;
                        case "2":
                            sendDelete(inputScanner, outputStream, inputStream);
                            break;
                        case "3":
                            sendGetFilesList(outputStream, inputStream);
                            break;
                        case "4":
                            sendGetFile(inputScanner, outputStream, inputStream);
                            break;
                        default:
                            System.out.println("Opcao invalida.");
                            break;
                    }
                }
            }
        } catch (UnknownHostException unknownHostException) {
            LOGGER.log(Level.SEVERE, "Host nao encontrado", unknownHostException);
        } catch (IOException ioException) {
            LOGGER.log(Level.SEVERE, "Erro de IO no cliente", ioException);
        }
    }

    /**
     * Envia comando ADDFILE para o servidor.
     * @param inputScanner leitor de entrada do usuario
     * @param outputStream stream de saida para o servidor
     * @param inputStream stream de entrada vindo do servidor
     * @throws IOException em falha de comunicacao
     */
    private static void sendAddFile(Scanner inputScanner, DataOutputStream outputStream, DataInputStream inputStream)
            throws IOException {
        System.out.print("Caminho do arquivo local: ");
        String inputPath = inputScanner.nextLine().trim();
        if (inputPath.isEmpty()) {
            System.out.println("Caminho invalido.");
            return;
        }

        Path filePath = Paths.get(inputPath);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            System.out.println("Arquivo nao encontrado: " + filePath);
            return;
        }

        byte[] fileContent = Files.readAllBytes(filePath);
        String fileName = filePath.getFileName().toString();
        byte[] fileNameBytes = fileName.getBytes(StandardCharsets.UTF_8);
        if (fileNameBytes.length > 255) {
            System.out.println("Nome do arquivo excede 255 bytes.");
            return;
        }

        outputStream.writeByte(REQUEST_TYPE);
        outputStream.writeByte(CMD_ADD_FILE);
        outputStream.writeByte(fileNameBytes.length);
        outputStream.write(fileNameBytes);
        outputStream.writeInt(fileContent.length);
        outputStream.write(fileContent);
        outputStream.flush();

        int[] responseHeader = readResponseHeader(inputStream);
        if (responseHeader == null
                || responseHeader[0] != Byte.toUnsignedInt(RESPONSE_TYPE)
                || responseHeader[1] != Byte.toUnsignedInt(CMD_ADD_FILE)) {
            System.out.println("Resposta invalida do servidor.");
            return;
        }

        printStatus(responseHeader[2], "arquivo enviado com sucesso.");
    }

    /**
     * Envia comando DELETE para o servidor.
     * @param inputScanner leitor de entrada do usuario
     * @param outputStream stream de saida para o servidor
     * @param inputStream stream de entrada vindo do servidor
     * @throws IOException em falha de comunicacao
     */
    private static void sendDelete(Scanner inputScanner, DataOutputStream outputStream, DataInputStream inputStream)
            throws IOException {
        System.out.print("Nome do arquivo no servidor: ");
        String fileName = inputScanner.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("Nome invalido.");
            return;
        }

        byte[] fileNameBytes = fileName.getBytes(StandardCharsets.UTF_8);
        if (fileNameBytes.length > 255) {
            System.out.println("Nome do arquivo excede 255 bytes.");
            return;
        }

        outputStream.writeByte(REQUEST_TYPE);
        outputStream.writeByte(CMD_DELETE_FILE);
        outputStream.writeByte(fileNameBytes.length);
        outputStream.write(fileNameBytes);
        outputStream.flush();

        int[] responseHeader = readResponseHeader(inputStream);
        if (responseHeader == null
                || responseHeader[0] != Byte.toUnsignedInt(RESPONSE_TYPE)
                || responseHeader[1] != Byte.toUnsignedInt(CMD_DELETE_FILE)) {
            System.out.println("Resposta invalida do servidor.");
            return;
        }

        printStatus(responseHeader[2], "arquivo removido com sucesso.");
    }

    /**
     * Envia comando GETFILESLIST e exibe a lista retornada.
     * @param outputStream stream de saida para o servidor
     * @param inputStream stream de entrada vindo do servidor
     * @throws IOException em falha de comunicacao
     */
    private static void sendGetFilesList(DataOutputStream outputStream, DataInputStream inputStream) throws IOException {
        outputStream.writeByte(REQUEST_TYPE);
        outputStream.writeByte(CMD_GET_FILES_LIST);
        outputStream.writeByte(0);
        outputStream.flush();

        int[] responseHeader = readResponseHeader(inputStream);
        if (responseHeader == null
                || responseHeader[0] != Byte.toUnsignedInt(RESPONSE_TYPE)
                || responseHeader[1] != Byte.toUnsignedInt(CMD_GET_FILES_LIST)) {
            System.out.println("Resposta invalida do servidor.");
            return;
        }

        if (responseHeader[2] != Byte.toUnsignedInt(STATUS_SUCCESS)) {
            System.out.println("ERROR: falha ao listar arquivos.");
            return;
        }

        int fileCount = inputStream.readUnsignedShort();
        System.out.println("Arquivos no servidor: " + fileCount);
        for (int index = 0; index < fileCount; index++) {
            int nameLength = inputStream.readUnsignedByte();
            byte[] nameBytes = new byte[nameLength];
            inputStream.readFully(nameBytes);
            System.out.println("- " + new String(nameBytes, StandardCharsets.UTF_8));
        }
    }

    /**
     * Envia comando GETFILE e salva o arquivo retornado localmente.
     * @param inputScanner leitor de entrada do usuario
     * @param outputStream stream de saida para o servidor
     * @param inputStream stream de entrada vindo do servidor
     * @throws IOException em falha de comunicacao
     */
    private static void sendGetFile(Scanner inputScanner, DataOutputStream outputStream, DataInputStream inputStream)
            throws IOException {
        System.out.print("Nome do arquivo no servidor: ");
        String fileName = inputScanner.nextLine().trim();
        if (fileName.isEmpty()) {
            System.out.println("Nome invalido.");
            return;
        }

        byte[] fileNameBytes = fileName.getBytes(StandardCharsets.UTF_8);
        if (fileNameBytes.length > 255) {
            System.out.println("Nome do arquivo excede 255 bytes.");
            return;
        }

        outputStream.writeByte(REQUEST_TYPE);
        outputStream.writeByte(CMD_GET_FILE);
        outputStream.writeByte(fileNameBytes.length);
        outputStream.write(fileNameBytes);
        outputStream.flush();

        int[] responseHeader = readResponseHeader(inputStream);
        if (responseHeader == null
                || responseHeader[0] != Byte.toUnsignedInt(RESPONSE_TYPE)
                || responseHeader[1] != Byte.toUnsignedInt(CMD_GET_FILE)) {
            System.out.println("Resposta invalida do servidor.");
            return;
        }

        if (responseHeader[2] != Byte.toUnsignedInt(STATUS_SUCCESS)) {
            System.out.println("ERROR: falha ao obter arquivo.");
            return;
        }

        int fileSize = inputStream.readInt();
        if (fileSize < 0) {
            System.out.println("ERROR: tamanho de arquivo invalido.");
            return;
        }

        byte[] fileContent = new byte[fileSize];
        inputStream.readFully(fileContent);

        Path downloadDirectory = Paths.get(LOCAL_DOWNLOAD_DIR);
        if (!Files.exists(downloadDirectory)) {
            Files.createDirectories(downloadDirectory);
        }

        Path localTargetPath = downloadDirectory.resolve(Paths.get(fileName).getFileName().toString());
        Files.write(localTargetPath, fileContent);
        System.out.println("SUCCESS: arquivo salvo em " + localTargetPath);
    }

    /**
     * Le o cabecalho padrao de resposta do servidor.
     * @param inputStream stream de entrada vindo do servidor
     * @return vetor com tipo, comando e status ou null em fim de conexao
     * @throws IOException em falha de leitura
     */
    private static int[] readResponseHeader(DataInputStream inputStream) throws IOException {
        try {
            int responseType = inputStream.readUnsignedByte();
            int responseCommand = inputStream.readUnsignedByte();
            int responseStatus = inputStream.readUnsignedByte();
            return new int[] { responseType, responseCommand, responseStatus };
        } catch (EOFException eofException) {
            return null;
        }
    }

    /**
     * Exibe resultado padrao de operacoes com status simples.
     * @param status codigo de status retornado
     * @param successMessage mensagem de sucesso
     */
    private static void printStatus(int status, String successMessage) {
        if (status == Byte.toUnsignedInt(STATUS_SUCCESS)) {
            System.out.println("SUCCESS: " + successMessage);
        } else {
            System.out.println("ERROR: operacao falhou.");
        }
    }
}
