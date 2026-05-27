package org.example.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceServidor extends Remote {
    void registrarJogador(InterfaceCliente cliente, String nome) throws RemoteException;
    void enviarJogada(String nome, String jogada) throws RemoteException; // "PEDRA", "PAPEL" ou "TESOURA"
    void encerrarConexao(InterfaceCliente cliente) throws RemoteException;
}