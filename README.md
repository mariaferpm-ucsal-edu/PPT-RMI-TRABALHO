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

## Testando em máquinas diferentes (rede local)

No Windows (CMD):
```
ipconfig
```

No Linux:
```bash
hostname -I
```

edite a variável:
String enderecoServidor = "192.168.x.x"; // IP da máquina servidora

Anote o IP, exemplo: `172.20.10.5`

### Passo 2 — Inicie o servidor

Na máquina servidora, execute:

```bash
java -Djava.rmi.server.hostname=192.168.1.10 \
     -jar target/PPT-RMI-trabalho-1.0-SNAPSHOT.jar \
     --app.modo=servidor
```

> O parâmetro `-Djava.rmi.server.hostname` é **obrigatório**.
> Sem ele o RMI anuncia um IP interno incorreto e a conexão do cliente falha.

### Passo 3 — Inicie o cliente

Na máquina cliente, execute:

```bash
java -jar target/PPT-RMI-trabalho-1.0-SNAPSHOT.jar \
     --app.modo=cliente \
     --app.servidor.ip=172.20.10.5
```


```bash
java -jar target/PPT-RMI-trabalho-1.0-SNAPSHOT.jar \
     --app.modo=cliente \
     --app.servidor.ip=189.96.20.158
```

Substitua `192.168.1.10` pelo IP real da máquina servidora.

### Passo 4 — Libere as portas no firewall do servidor

Linux:
```bash
sudo ufw allow 1099   # RMI Registry
sudo ufw allow 8080   # Spring Boot
```

Windows (PowerShell como Administrador):
```powershell
netsh advfirewall firewall add rule name="RMI"    dir=in action=allow protocol=TCP localport=1099
netsh advfirewall firewall add rule name="Spring" dir=in action=allow protocol=TCP localport=8080
```

### Passo 5 - Acesso de ambos pela porta 8080

como previamente mencionado, a port do frontend é a mesma pra ambas as máquinas.

O modo (`servidor` ou `cliente`) é passado como argumento na linha de comando via `--app.modo`.
Ele é lido no `JogoService` com `@Value("${app.modo}")` e determina se a instância vai:

- **servidor** — subir o RMI Registry na porta 1099 e aguardar conexões
- **cliente** — conectar no RMI Registry do servidor pelo IP informado em `--app.servidor.ip`
---
 