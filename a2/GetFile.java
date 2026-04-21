import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Descricao: Processa o comando GETFILE preparando e serializando arquivos do servidor.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
class GetFile {

    private static final Logger LOGGER = Logger.getLogger(GetFile.class.getName());
    private static final String BASE_DIR = "./server_files";

    /**
     * Le o arquivo solicitado para envio.
     * @param fileName nome do arquivo solicitado
     * @return bytes do arquivo ou null em erro
     */
    byte[] process(String fileName) {
        String safeName = sanitizeFileName(fileName);
        if (safeName.isEmpty()) {
            LOGGER.warning("Nome de arquivo invalido para get: " + fileName);
            return null;
        }

        File targetFile = Paths.get(BASE_DIR, safeName).toFile();
        if (!targetFile.exists() || !targetFile.isFile()) {
            LOGGER.warning("Arquivo nao encontrado para get: " + targetFile.getPath());
            return null;
        }

        try {
            long fileLength = targetFile.length();
            if (fileLength > Integer.MAX_VALUE) {
                LOGGER.warning("Arquivo muito grande para o protocolo: " + targetFile.getPath());
                return null;
            }

            try (FileInputStream fis = new FileInputStream(targetFile)) {
                byte[] content = fis.readAllBytes();
                LOGGER.info("Arquivo preparado com sucesso: " + targetFile.getPath() + " (" + fileLength + " bytes)");
                return content;
            }
        } catch (IOException ioe) {
            LOGGER.log(Level.SEVERE, "Falha ao preparar arquivo", ioe);
            return null;
        }
    }

    /**
     * Escreve payload de resposta do GETFILE.
     * @param out stream de saida para o cliente
     * @param content conteudo do arquivo
     * @throws IOException em falha de escrita
     */
    void write(DataOutputStream out, byte[] content) throws IOException {
        out.writeInt(content.length);
        out.write(content);
        out.flush();
    }

    /**
     * Mantem apenas o nome do arquivo para evitar path traversal.
     * @param fileName nome recebido no protocolo
     * @return nome seguro para uso local
     */
    private String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "";
        }
        Path path = Paths.get(fileName).getFileName();
        return path == null ? "" : path.toString();
    }
}
