import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Descricao: Utilitario de hash SHA-512 para autenticacao da atividade 1.
 * Autor: Mateus Santos Fernandes; Matheus Floriano Saito da Silva
 * Data de criacao: 2026-04-18
 * Ultima atualizacao: 2026-04-19
 */
public class HashUtil {

    /**
     * Gera hash SHA-512 de uma string
     * @param input String a ser hasheada
     * @return String com o hash em hexadecimal
     */
    public static String sha512(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-512 não disponível", e);
        }
    }

    /**
     * Valida uma senha comparando com o hash armazenado
     * @param inputPassword Senha em texto plano
     * @param storedHash Hash armazenado em hexadecimal
     * @return true se as senhas conferem, false caso contrário
     */
    public static boolean validatePassword(String inputPassword, String storedHash) {
        return sha512(inputPassword).equals(storedHash);
    }
}
