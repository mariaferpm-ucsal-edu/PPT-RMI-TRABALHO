package org.example.rmi;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClienteImplement extends UnicastRemoteObject implements InterfaceCliente {
    private String nome;

    public ClienteImplement(String nome) throws RemoteException {
        super();
        this.nome = nome;
    }

    @Override
    public void receberResultado(String resultado) throws RemoteException {
        System.out.println("\n=== RESULTADO ===");
        System.out.println(resultado);
        System.out.println("=================\n");
    }

    @Override
    public String getNome() throws RemoteException {
        return nome;
    }
}
