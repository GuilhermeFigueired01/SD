package com.example.googol.backend;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.StringTokenizer;


public class Downloader extends UnicastRemoteObject implements Runnable{
    private String name;
    private String link;
    private URLqueueInterface queue;

    Downloader(String threadname, URLqueueInterface queue) throws RemoteException {
        super();
        name = threadname;
        this.link = ""; // Corrigido aqui
        this.queue = queue;
        new Thread(this,name).start();
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public void run() {
        try {
             // String vazia
            while(true) {
                //geturlqueue:
                this.link = queue.getURL();
                if (!this.link.isEmpty()) {
                    System.out.println(this.link);
                    buscapaginaweb(this.link);
                    Thread.sleep(1000);
                }
                this.link="";
            }
        } catch (InterruptedException e) {
            System.out.println(name + " Interrupted");
        } catch (RemoteException e) {
            System.out.println("Downloader remote Exception: " + e);
            throw new RuntimeException(e);
        }
        System.out.println(name + " Exiting.");
    }
    public void sendAddWebPage(String url, String title, String text, ArrayList<String> links){
        if(url.length() < 1 || title.length() < 1 || text.length() < 1) return;
        String mensagem="";
        for (String a: links){
            mensagem+=" ``` "+a;

        }
        String message =  url + " ... " + title + " ... " + text + "´´´" + mensagem ;

        System.out.println(message);
        MulticastSend multicastSend = new MulticastSend(message);
        multicastSend.run();
    }



    public void buscapaginaweb(String url) {
        System.out.println(url);
        try {
            Document doc = Jsoup.connect(url).get();

            StringTokenizer tokens = new StringTokenizer(doc.text(), " ,.:;!?()|\n\t");

            String url_title = removeSpecialChars(doc.title());
            if(url_title.length() < 1) url_title = "Untitled Page";

            String url_text = removeSpecialChars(doc.text().replaceAll("|", ""));
            if(doc.text().length() > 100){
                url_text = removeSpecialChars(doc.text().substring(0, 100).replaceAll("|", ""));
                url_text += "...";
            }

            int countTokens = 0;
            ArrayList<String> links1=new ArrayList<>();
            while (tokens.hasMoreElements() && countTokens++ < 100)
                System.out.println(tokens.nextToken().toLowerCase());
            Elements links = doc.select("a[href]");
            for (Element link : links) {
                System.out.println(link.text() + "\n" + link.attr("abs:href") + "\n");
                this.queue.addURL(link.attr("abs:href"));
                links1.add(link.attr("abs:href"));

            }
            sendAddWebPage(url,url_title,url_text,links1);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String removeSpecialChars(String text) {
        String normalizedText = Normalizer.normalize(text, Normalizer.Form.NFD);
        normalizedText = normalizedText.replaceAll("\\p{M}", "");
        normalizedText = normalizedText.replaceAll("[^a-zA-Z0-9 ]", "");
        return normalizedText;
    }

    public static void main(String[] args) throws RemoteException {
        try {
            URLqueueInterface que = (URLqueueInterface) LocateRegistry.getRegistry(9000).lookup("URLqueue");
            Downloader downloader1 = new Downloader(args[0], que);
            System.out.println("Downloader connected to URLQueue");
        } catch (IllegalArgumentException e) {
            System.err.println("Erro: " + e.getMessage());
        } catch(RemoteException re) {
            System.out.println("Downloader remote Exception: Cannot connect to URLQueue");
        } catch(Exception e) {
            System.out.println("Downloader Exception in constructor " + e);
        }
    }
}

class MulticastSend implements Runnable{
    private String MULTICAST_ADDRESS = "224.3.2.1";
    private int PORT = 4321;
    private String mensagem;

    public MulticastSend(String mensagem) {
        this.mensagem = mensagem;
    }

    public void run() {
        MulticastSocket socket = null;
        try {
            socket = new MulticastSocket();  // create socket without binding it (only for sending)
            byte[] buffer = mensagem.getBytes();
            InetAddress group = InetAddress.getByName(MULTICAST_ADDRESS);
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, PORT);
            socket.send(packet);
            System.out.println("Mensagem enviada");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            socket.close();
        }
    }
}