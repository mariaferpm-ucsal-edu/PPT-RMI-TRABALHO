### Pedra, Papel e Tesoura (só instruções de como testar)


## teste na própria máquina

# 1. Compile todos os arquivos
javac *.java

Para fazer o "papel" de cada jogador em uma mesma máquina, 3 terminais vão ser abertos na mesma IDE:
Um para o servidor, outro para o jogador 1 e por fim, um para o jogador 2.

# Servidor (porta 8080)
java -jar target/*.jar \
--app.modo=servidor \
--server.port=8080 \
--server.servlet.session.cookie.name=SESSION_8080

# Cliente 1 (porta 8081)
java -jar target/*.jar \
--app.modo=cliente \
--app.servidor.ip=localhost \
--server.port=8081 \
--server.servlet.session.cookie.name=SESSION_8081

# Cliente 2 (porta 8082)
java -jar target/*.jar \
--app.modo=cliente \
--app.servidor.ip=localhost \
--server.port=8082 \
--server.servlet.session.cookie.name=SESSION_8082

## em máquinas diferentes 

# 1. mude o endereço "localhost" na classe CLiente.java para o IP correspondente da máquina
String enderecoServidor = "192.168.x.x"; // IP da máquina servidora