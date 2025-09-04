package com.example.googol.backend;


import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public interface StorageBarrelThreadInterface extends Remote {
    public String RetornaNome() throws RemoteException;
    public ArrayList<URLdata> urlsPesquisados(HashSet<String> palavras) throws RemoteException;
    public HashMap<String,Integer> contagemlinksassociados() throws  RemoteException;
    public ArrayList<String> retornaArrayLinksAssciados(String link) throws RemoteException;
    public boolean VerificaSeNaoTemErro() throws RemoteException;
    public void adicionaTempo(Double tempo) throws RemoteException;
    public String retornaTempoMedioResposta() throws RemoteException;
}
