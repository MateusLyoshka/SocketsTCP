import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

/**
 * Descricao: Processa o comando DELETE removendo arquivos do diretorio do servidor.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
class DeleteFile {

    private static final Logger LOGGER = Logger.getLogger(DeleteFile.class.getName());
    private static final String BASE_DIR = "./server_files";

    /**
     * Remove um arquivo existente na pasta do servidor.
     * @param fileName nome do arquivo informado pelo cliente
     * @return true quando removido com sucesso, false caso contrario
     */
    boolean process(String fileName) {
        String safeName = sanitizeFileName(fileName);
        if (safeName.isEmpty()) {
            LOGGER.warning("Nome de arquivo invalido para delete: " + fileName);
            return false;
        }

        File targetFile = Paths.get(BASE_DIR, safeName).toFile();
        if (!targetFile.exists()) {
            LOGGER.warning("Arquivo nao encontrado para delete: " + targetFile.getPath());
            return false;
        }

        boolean deleted = targetFile.delete();
        if (deleted) {
            LOGGER.info("Arquivo removido com sucesso: " + targetFile.getPath());
        } else {
            LOGGER.warning("Falha ao remover arquivo: " + targetFile.getPath());
        }
        return deleted;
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
