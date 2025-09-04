package com.example.googol.backend;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface URLqueueInterface extends Remote {
    public void addURL(String url) throws RemoteException;
    public String getURL() throws RemoteException;
}