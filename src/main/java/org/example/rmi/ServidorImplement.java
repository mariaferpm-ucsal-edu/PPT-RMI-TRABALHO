package org.example.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class ServidorImplement extends UnicastRemoteObject implements InterfaceServidor {

    private Map<String, InterfaceCliente> jogadores = new HashMap<>();
    private Map<String, String> jogadas = new HashMap<>();

    public ServidorImplement() throws RemoteException {
        super();
    }

    @Override
    public synchronized void registrarJogador(InterfaceCliente cliente, String nome) throws RemoteException {
        // Se o jogador já está registrado, apenas atualiza a referência (re-entrada após rodada)
        if (jogadores.containsKey(nome)) {
            jogadores.put(nome, cliente);
            cliente.receberResultado("Bem-vindo de volta! Faça sua jogada.");
            return;
        }

        jogadores.put(nome, cliente);
        System.out.println("Jogador conectado: " + nome);
        System.out.println("Total de jogadores: " + jogadores.size());

        if (jogadores.size() == 2) {
            // Notifica todos que o jogo pode começar
            for (InterfaceCliente c : jogadores.values()) {
                c.receberResultado("Dois jogadores conectados! Faça sua jogada.");
            }
        } else {
            cliente.receberResultado("Aguardando segundo jogador...");
        }
    }

    @Override
    public synchronized void enviarJogada(String nome, String jogada) throws RemoteException {
        if (!jogadores.containsKey(nome)) {
            System.out.println("Jogador não registrado: " + nome);
            return;
        }

        jogadas.put(nome, jogada.toUpperCase());
        System.out.println(nome + " jogou: " + jogada);

        // Aguarda as duas jogadas
        if (jogadas.size() == 2) {
            processarRodada();
        } else {
            jogadores.get(nome).receberResultado("Jogada registrada! Aguardando adversário...");
        }
    }

    private void processarRodada() throws RemoteException {
        String[] nomes = jogadores.keySet().toArray(new String[0]);
        String nome1 = nomes[0], nome2 = nomes[1];
        String jogada1 = jogadas.get(nome1), jogada2 = jogadas.get(nome2);

        String resultado = determinarVencedor(nome1, jogada1, nome2, jogada2);
        System.out.println("Resultado: " + resultado);

        jogadas.clear(); // limpa para próxima rodada

        for (InterfaceCliente cliente : jogadores.values()) {
            cliente.receberResultado(resultado);
        }
    }

    private String determinarVencedor(String n1, String j1, String n2, String j2) {
        String detalhes = n1 + " jogou " + j1 + " | " + n2 + " jogou " + j2 + "\n";

        if (j1.equals(j2)) return detalhes + "EMPATE!"; // se as 2 strings de jogada no html se igualarem

        // aqui são as combinações que fazem com que o jogador 1 ganhe
        boolean j1Vence = (j1.equals("PEDRA")   && j2.equals("TESOURA")) ||
                (j1.equals("PAPEL")    && j2.equals("PEDRA"))   ||
                (j1.equals("TESOURA")  && j2.equals("PAPEL"));


        // se todas forem falsas o jogador 2 tem seu nome em "display" como vencedor
        return j1Vence
                ? detalhes + "VENCEDOR: " + n1 + "!"
                : detalhes + "VENCEDOR: " + n2 + "!";
    }

    @Override
    public synchronized void encerrarConexao(InterfaceCliente cliente) throws RemoteException {
        String nome = cliente.getNome();
        jogadores.remove(nome);
        jogadas.remove(nome);
        System.out.println("Jogador desconectado: " + nome);
    }
}
