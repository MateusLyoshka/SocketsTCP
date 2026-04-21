ATIVIDADE 2 - CLIENTE/SERVIDOR TCP (PROTOCOLO BINARIO)

Autores:
- Mateus Santos Fernandes
- Matheus Floriano Saito da Silva

1) Como compilar
No diretorio atividade0/a2:

javac *.java

2) Como executar
Terminal 1 (servidor):
java Server

Terminal 2 (cliente):
java Client

3) Bibliotecas usadas
- Apenas bibliotecas padrao do Java (JDK):
  - java.net (sockets)
  - java.io (streams binarios)
  - java.nio.file e java.nio.charset (arquivos e UTF-8)
  - java.util.logging (logs do servidor)
- Nao ha bibliotecas externas.

4) Exemplo de uso
No cliente, usar o menu:
- 1 para ADDFILE (informar caminho local)
- 2 para DELETE (informar nome no servidor)
- 3 para GETFILESLIST
- 4 para GETFILE (baixa para ./client_files)
- FIM para encerrar

Fluxo sugerido:
1. Opcao 3 (listar)
2. Opcao 1 (enviar arquivo)
3. Opcao 3 (listar novamente)
4. Opcao 4 (baixar arquivo)
5. Opcao 2 (remover arquivo)
6. FIM
