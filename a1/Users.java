import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Descricao: Mantem os usuarios fixos da atividade 1 com hash de senha e repositorio.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */
public final class Users {

    /**
     * Estrutura imutavel de dados de um usuario.
     */
    public static class UserData {
        private final String user;
        private final String senha;
        private final String repositorio;

        /**
         * Cria os dados do usuario.
         * @param user nome de usuario
         * @param senha hash da senha em SHA-512
         * @param repositorio caminho do repositorio do usuario
         */
        public UserData(String user, String senha, String repositorio) {
            this.user = user;
            this.senha = senha;
            this.repositorio = repositorio;
        }

        /**
         * @return nome de usuario
         */
        public String getUser() {
            return user;
        }

        /**
         * @return hash da senha
         */
        public String getSenha() {
            return senha;
        }

        /**
         * @return caminho do repositorio do usuario
         */
        public String getRepositorio() {
            return repositorio;
        }
    }

    private static final Map<String, UserData> USERS = createDefaultUsers();

    private Users() {
        // Classe utilitária: não permite instanciação.
    }

    /**
     * Cria a lista padrao de usuarios.
     * @return mapa imutavel de usuarios
     */
    private static Map<String, UserData> createDefaultUsers() {
        Map<String, UserData> temp = new HashMap<>();
        // Armazena senhas em SHA-512
        String hashSenha123 = HashUtil.sha512("123");
        // Cria diretórios dentro do projeto
        temp.put("mateus", new UserData("mateus", hashSenha123, "./repositories/mateus"));
        temp.put("saito", new UserData("saito", hashSenha123, "./repositories/saito"));
        return Collections.unmodifiableMap(temp);
    }

    /**
     * Retorna o mapa de usuarios fixos.
     * @return mapa imutavel de usuarios
     */
    public static Map<String, UserData> getUsers() {
        return USERS;
    }

    /**
     * Imprime os usuarios cadastrados para depuracao.
     */
    public static void printUsers() {
        for (Map.Entry<String, UserData> entry : USERS.entrySet()) {
            UserData user = entry.getValue();
            System.out.println(
                "chave=" + entry.getKey()
                + ", user=" + user.getUser()
                + ", senha=" + user.getSenha()
                + ", repositorio=" + user.getRepositorio()
            );
        }
    }
}