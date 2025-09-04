package com.example.googol.backend;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashSet;

public interface GatewayInterface extends Remote {
    public void new_url(String url) throws RemoteException;
    public ArrayList<String> search_url(HashSet<String> palavras) throws RemoteException;
    public void addStorageBarrel(StorageBarrelThreadInterface storageBarrel) throws RemoteException;
    public ArrayList<String> linksAssociadosaolink(String link)throws RemoteException;
    public ArrayList<BarrelInfo> listaBarrelsAtivos() throws RemoteException;
    public ArrayList<String> top10pesquisas() throws RemoteException;
}
