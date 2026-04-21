import java.io.*;

/**
 * Descricao: Executa comandos de navegacao e listagem restritos ao repositorio do usuario.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */
public class CommandExecutor {
    
    private final File baseDirectory;
    private String currentDirectory;
    
    /**
     * Inicializa o executor para o repositorio de um usuario.
     * @param repositoryPath caminho base do repositorio do usuario
     */
    public CommandExecutor(String repositoryPath) {
        java.io.File dir = createDirectory(repositoryPath);
        this.baseDirectory = toCanonicalOrAbsolute(dir);
        this.currentDirectory = baseDirectory.getAbsolutePath();
    }
    
    /**
        * Cria um diretório se não existir.
        * @param path caminho do diretorio
        * @return diretorio criado ou existente
     */
    private java.io.File createDirectory(String path) {
        java.io.File dir = new java.io.File(path);
        if (!dir.exists()) {
            if (dir.mkdirs()) {
                System.out.println("Diretório criado: " + path);
            } else {
                System.out.println("Falha ao criar diretório: " + path);
            }
        } else {
            System.out.println("Diretório já existe: " + path);
        }
        return dir;
    }

    /**
     * Retorna arquivo canonico quando possivel.
     * @param file arquivo de entrada
     * @return arquivo canonico ou absoluto
     */
    private File toCanonicalOrAbsolute(File file) {
        try {
            return file.getCanonicalFile();
        } catch (IOException e) {
            return file.getAbsoluteFile();
        }
    }
    
    /**
     * Executa comando PWD - devolve o diretório corrente
     */
    public String executePwd() {
        return currentDirectory;
    }
    
    /**
     * Executa comando CHDIR.
     * @param path Caminho relativo ou absoluto
     * @return SUCCESS ou ERROR
     */
    public String executeChdir(String path) {
        try {
            if (path == null || path.trim().isEmpty()) {
                return "ERROR";
            }

            String requestedPath = path.trim();
            File target = requestedPath.startsWith("/")
                ? new File(requestedPath)
                : new File(currentDirectory, requestedPath);

            File dirFile = target.getCanonicalFile();
            if (!dirFile.isDirectory()) {
                return "ERROR";
            }

            String basePath = baseDirectory.getCanonicalPath();
            String targetPath = dirFile.getCanonicalPath();
            if (!targetPath.equals(basePath) && !targetPath.startsWith(basePath + File.separator)) {
                return "ERROR";
            }

            currentDirectory = targetPath;
            return "SUCCESS";

        } catch (Exception e) {
            return "ERROR";
        }
    }
    
    /**
     * Executa GETFILES - lista apenas arquivos do diretório corrente.
     * @return quantidade e nomes dos arquivos, uma linha por item
     */
    public String executeGetFiles() {
        return listEntries(false);
    }
    
    /**
     * Executa GETDIRS - lista apenas diretórios do diretório corrente.
     * @return quantidade e nomes dos diretórios, uma linha por item
     */
    public String executeGetDirs() {
        return listEntries(true);
    }

    /**
     * Lista arquivos ou diretorios do diretorio corrente.
     * @param directoriesOnly true para listar apenas diretorios, false para listar apenas arquivos
     * @return quantidade seguida dos nomes em linhas separadas
     */
    private String listEntries(boolean directoriesOnly) {
        File dir = new File(currentDirectory);
        File[] files = dir.listFiles();
        if (files == null) {
            return "0";
        }

        StringBuilder result = new StringBuilder();
        int count = 0;

        for (File file : files) {
            if (directoriesOnly && !file.isDirectory()) {
                continue;
            }
            if (!directoriesOnly && !file.isFile()) {
                continue;
            }

            if (count > 0) {
                result.append('\n');
            }
            result.append(file.getName());
            count++;
        }

        return count + (result.length() > 0 ? "\n" + result : "");
    }
}
