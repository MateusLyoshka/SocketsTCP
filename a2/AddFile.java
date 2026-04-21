import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Descricao: Processa o comando ADDFILE lendo tamanho e conteudo para salvar no servidor.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
class AddFile {

    private static final Logger LOGGER = Logger.getLogger(AddFile.class.getName());
    private static final String BASE_DIR = "./server_files";

    /**
     * Processa o payload do comando ADDFILE.
     * @param in stream de entrada conectado ao cliente
     * @param fileName nome do arquivo recebido no cabecalho
     * @return true quando o arquivo e salvo com sucesso, false em erro
     */
    boolean process(DataInputStream in, String fileName) {
        try {
            int fileSize = in.readInt();
            if (fileSize < 0) {
                LOGGER.warning("Tamanho de arquivo invalido: " + fileSize);
                return false;
            }

            // Evita path traversal e garante escrita somente na pasta alvo.
            String safeName = Paths.get(fileName).getFileName().toString();
            if (safeName.isEmpty()) {
                LOGGER.warning("Nome de arquivo invalido: " + fileName);
                return false;
            }

            File baseDir = new File(BASE_DIR);
            if (!baseDir.exists() && !baseDir.mkdirs()) {
                LOGGER.warning("Nao foi possivel criar diretorio: " + BASE_DIR);
                return false;
            }

            Path targetPath = Paths.get(BASE_DIR, safeName);
            try (FileOutputStream fos = new FileOutputStream(targetPath.toFile())) {
                for (int i = 0; i < fileSize; i++) {
                    fos.write(in.readUnsignedByte());
                }
                fos.flush();
            }

            LOGGER.info("Arquivo salvo com sucesso: " + targetPath + " (" + fileSize + " bytes)");
            return true;
        } catch (IOException ioe) {
            LOGGER.log(Level.SEVERE, "Falha ao processar comando ADD_FILE", ioe);
            return false;
        }
    }
}
