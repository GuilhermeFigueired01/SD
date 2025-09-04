package com.example.googol.backend;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;

public class URLqueue extends UnicastRemoteObject implements URLqueueInterface{
    private Queue<String> queue;
    private HashSet<String> urls;
    public URLqueue() throws RemoteException{
        super();
        this.queue = new LinkedList<>();
        this.urls = new HashSet<>();
    }
    public void addURL(String url) throws RemoteException {
        if(!urls.contains(url)) {
            this.queue.add(url);
            this.urls.add(url);
            System.out.println("url: " + url);
        }
    }

    public String getURL() throws RemoteException {
        if(this.queue.size() < 1) return "";
        String url = this.queue.element();
        this.queue.remove(url);
        return url;
    }


    public static void main(String[] args) throws RemoteException {
        try{
            URLqueueInterface que = new URLqueue();
            Registry r = LocateRegistry.createRegistry(9000);
            r.rebind("URLqueue",que);
            System.out.println("URLqueue criado");
            //que.addURL("https://www.uc.pt");
        } catch(RemoteException re) {
            System.out.println("URLqueue Remote Exception: Cannot connect to URLQueue");
        } catch(Exception e) {
            System.out.println("URLqueue Exception in constructor " + e);
        }
    }
}
