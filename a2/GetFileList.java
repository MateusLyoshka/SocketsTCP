import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Descricao: Processa o comando GETFILESLIST preparando nomes e payload de resposta.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-21
 * Ultima atualizacao: 2026-04-21
 */
class GetFileList {

    private static final Logger LOGGER = Logger.getLogger(GetFileList.class.getName());
    private static final String BASE_DIR = "./server_files";

    /**
     * Coleta os nomes dos arquivos do servidor para resposta.
     * @return vetor de nomes ou null em erro de validacao
     */
    String[] process() {
        File baseDir = new File(BASE_DIR);
        File[] files = baseDir.listFiles(File::isFile);

        if (files == null) {
            files = new File[0];
        }

        Arrays.sort(files, Comparator.comparing(File::getName));

        try {
            if (files.length > 65535) {
                LOGGER.warning("Quantidade de arquivos excede o limite do protocolo: " + files.length);
                return null;
            }

            String[] names = Arrays.stream(files)
                    .map(File::getName)
                    .toArray(String[]::new);

            for (String name : names) {
                byte[] nameBytes = name.getBytes(StandardCharsets.UTF_8);
                if (nameBytes.length > 255) {
                    LOGGER.warning("Nome de arquivo excede 255 bytes: " + name);
                    return null;
                }
            }

            LOGGER.info("Lista de arquivos preparada com sucesso. Total: " + names.length);
            return names;
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Falha ao preparar lista de arquivos", ex);
            return null;
        }
    }

    /**
     * Escreve payload de resposta do GETFILESLIST.
     * @param out stream de saida para o cliente
     * @param names nomes de arquivos a serializar
     * @throws IOException em falha de escrita
     */
    void write(DataOutputStream out, String[] names) throws IOException {
        out.writeShort(names.length);
        for (String name : names) {
            byte[] nameBytes = name.getBytes(StandardCharsets.UTF_8);
            out.writeByte(nameBytes.length);
            out.write(nameBytes);
        }
        out.flush();
        LOGGER.info("Lista de arquivos enviada com sucesso. Total: " + names.length);
    }
}
