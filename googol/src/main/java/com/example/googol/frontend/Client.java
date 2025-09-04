package com.example.googol.frontend;

import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.util.*;

import com.example.googol.backend.BarrelInfo;
import com.example.googol.backend.GatewayInterface;

public class Client{
    private GatewayInterface gateway;

    public Client(){
        try{
            this.gateway = (GatewayInterface) LocateRegistry.getRegistry(8000).lookup("Gateway");
        } catch(RemoteException re) {
            System.out.println("Client remote Exception: Cannot connect to Gateway" + re);
        } catch(Exception e) {
            System.out.println("Client Exception in constructor " + e);
        }
    }

    public void adiciona_url(String url) throws RemoteException {
        this.gateway.new_url(url);
    }

    public ArrayList<String> pesquisa_site(String mensagem) throws RemoteException {
        if (mensagem == null){
            return new ArrayList<String>();
        }
        HashSet<String> palavras = new HashSet<>(List.of(mensagem.split(" ")));
        System.out.println("palavras escolhidas: " + palavras);
        ArrayList<String> urls = this.gateway.search_url(palavras);
        return urls;
    }

    public ArrayList<String> linksAssociadosUrl(String link) throws RemoteException {
        ArrayList<String> stringlinksassociados = this.gateway.linksAssociadosaolink(link);
        return stringlinksassociados;
    }

    public ArrayList<String> top10pesquisas() throws RemoteException {
        ArrayList<String> top10pesquisas = this.gateway.top10pesquisas();
        return top10pesquisas;
    }

    public ArrayList<BarrelInfo> barrelsAtivos() throws RemoteException {
        ArrayList<BarrelInfo> barrelsAtivos = this.gateway.listaBarrelsAtivos();
        return barrelsAtivos;
    }

}