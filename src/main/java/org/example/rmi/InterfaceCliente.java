package org.example.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceCliente extends Remote {
    void receberResultado(String resultado) throws RemoteException;
    String getNome() throws RemoteException;
}
