ATIVIDADE 1 - CLIENTE/SERVIDOR TCP (COMANDOS TEXTUAIS)

Autores:
- Mateus Santos Fernandes
- Matheus Floriano Saito da Silva

1) Como compilar
No diretorio atividade0/a1:

javac *.java

2) Como executar
Terminal 1 (servidor):
java Server

Terminal 2 (cliente):
java Client

3) Bibliotecas usadas
- Apenas bibliotecas padrao do Java (JDK):
  - java.net (sockets)
  - java.io (streams)
  - java.nio.charset (UTF-8)
  - java.security (SHA-512)
  - java.util (colecoes e scanner)
- Nao ha bibliotecas externas.

4) Exemplo de uso
No cliente, enviar os comandos abaixo em sequencia:
CONNECT mateus 123
PWD
GETDIRS
GETFILES
CHDIR teste
PWD
EXIT

Observacoes:
- O cliente converte a senha para SHA-512 no CONNECT.
- O servidor responde SUCCESS/ERROR e encerra com o delimitador ---END---.
