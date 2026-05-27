package org.example.service;

import jakarta.annotation.PostConstruct;
import org.example.rmi.ClienteImplement;
import org.example.rmi.InterfaceServidor;
import org.example.rmi.ServidorImplement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JogoService {

    @Value("${app.modo}") private String modo;
    @Value("${app.servidor.ip}") private String servidorIp;

    private InterfaceServidor servidorRmi;
    private Map<String, ClienteImplement> clientes = new ConcurrentHashMap<>();
    private Map<String, String> resultados = new ConcurrentHashMap<>();

    @PostConstruct
    public void iniciar() throws Exception {
        if (modo.equals("servidor")) {

            // Sobe a conexão RMI e o port Spring juntos
            ServidorImplement servidor = new ServidorImplement();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.bind("PedraPapelTesoura", servidor);
            System.out.println("Servidor RMI rodando na porta 1099");


            servidorRmi = servidor;
        } else {
            // Modo cliente: conecta no servidor remoto
            Registry registry = LocateRegistry.getRegistry(servidorIp, 1099);
            servidorRmi = (InterfaceServidor) registry.lookup("PedraPapelTesoura");
            System.out.println("Conectado ao servidor em " + servidorIp);
        }
    }

    public void entrarNaSala(String nome) throws Exception {
        ClienteImplement cliente = new ClienteImplement(nome) {
            @Override
            public void receberResultado(String res) throws RemoteException {
                // Só salva resultados finais, ignora mensagens de status intermediárias
                if (res.contains("VENCEDOR") || res.contains("EMPATE")) {
                    resultados.put(nome, res);
                }
            }
        };
        clientes.put(nome, cliente);
        servidorRmi.registrarJogador(cliente, nome);
    }

    public void jogar(String nome, String jogada) throws Exception {
        servidorRmi.enviarJogada(nome, jogada);
    }

    public String pegarResultado(String nome) {
        return resultados.getOrDefault(nome, "");
    }

    // Limpa resultado após exibir na tela de fim
    public void limparResultado(String nome) {
        resultados.remove(nome);
    }
    public void sair(String nome) throws Exception {
        ClienteImplement c = clientes.get(nome);
        if (c != null) servidorRmi.encerrarConexao(c);
        clientes.remove(nome);
        resultados.remove(nome);
    }
}