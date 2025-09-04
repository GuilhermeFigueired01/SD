package com.example.googol.backend;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.Semaphore;


public class StorageBarrelThread extends UnicastRemoteObject implements StorageBarrelThreadInterface, Runnable{
    private int contagemPesquisas=0;
    private long tempoMedioResposta=0;
    private String name;
    private HashMap<String, HashSet<String>> hashmaplinksassociados;
    private HashMap<String, HashSet<String>> hashmapPesquisaPalavras;
    private ArrayList<URLdata> dadosUrls;
    private String MULTICAST_ADDRESS = "224.3.2.1";
    private int PORT = 4321;
    private String mensagem;
    private String ficheiroTexto;
    private String arquivolinksassociados;
    private static Semaphore semaphore = new Semaphore(1);
    private ArrayList<Double> tempos;
    
    public StorageBarrelThread(String threadname, String ficheiroTexto, String arquivolinksassociados) throws RemoteException {
        this.name = threadname;
        this.ficheiroTexto=ficheiroTexto;
        this.arquivolinksassociados=arquivolinksassociados;
        this.dadosUrls = new ArrayList<>();
        this.hashmapPesquisaPalavras=new HashMap<>();
        this.hashmaplinksassociados=new HashMap<>();

        new Thread(this,name).start();
    }
    public void readDB(){
        File f = new File(this.ficheiroTexto);
        if (f.exists() && f.isFile()) {
            try {
                FileReader fr = new FileReader(f);
                BufferedReader br = new BufferedReader(fr);

                String line;
                while ((line = br.readLine()) != null) {
                    adicionaAoArray(line);
                    adicionaAoHashmapPesquisaPalavras(line);

                }
                br.close();
                fr.close();
            } catch (FileNotFoundException ex) {
                System.out.println("[ISB] Error: File not Found");
            } catch (IOException ex) {
                System.out.println("[ISB] Error: cannot read File");
            } catch (NumberFormatException | IndexOutOfBoundsException ex){
                System.out.println("[ISB] Error: parsing information error" + ex);
            } catch (Exception e){
                System.out.println("[ISB] Exception in database reader " + e);
            }
        } else {
            System.out.println("[ISB] Error: database not found... creating new file");
        }
    }
    public void readDBlinksassociados(){

        File f = new File(this.arquivolinksassociados);
        if (f.exists() && f.isFile()) {
            try {
                FileReader fr = new FileReader(f);
                BufferedReader br = new BufferedReader(fr);

                String line;
                while ((line = br.readLine()) != null) {

                    adicionaAoHashmalinksassociados(line);

                }
                // imprimir mapa links associados
                System.out.println("chegou\n");
                for (Map.Entry<String, HashSet<String>> entry : this.hashmaplinksassociados.entrySet()) {
                    String chave = entry.getKey();
                    HashSet<String> valores = entry.getValue();

                    // Imprime a chave
                    System.out.println("Chave: " + chave);

                    // Itera sobre os valores do HashSet e os imprime
                    for (String valor : valores) {
                        System.out.println("Valor: " + valor);
                    }
                }


                br.close();
                fr.close();
            } catch (FileNotFoundException ex) {
                System.out.println("[ISB] Error: File not Found");
            } catch (IOException ex) {
                System.out.println("[ISB] Error: cannot read File");
            } catch (NumberFormatException | IndexOutOfBoundsException ex){
                System.out.println("[ISB] Error: parsing information error" + ex);
            } catch (Exception e){
                System.out.println("[ISB] Exception in database reader " + e);
            }
        } else {
            System.out.println("[ISB] Error: database not found... creating new file");
        }
    }
    public void adicionaAoArray(String linha){



            // Lê cada linha do arquivo até o final

                String[] tokens = linha.split(" ... ");
                URLdata a = new URLdata(tokens[0], tokens[1], tokens[2]);
                dadosUrls.add(a);

    }


    public void adicionaAoHashmapPesquisaPalavras(String linha){

                String[] tokens = linha.split(" ... ");
                URLdata a = new URLdata(tokens[0], tokens[1], tokens[2]);
                String textoetitulo=a.getTitulo()+" "+a.getTexto();
                hashmapPesquisaPalavras.put(a.getURL(),removerPalavrasRepetidas(textoetitulo));

    }
    public void adicionaAoHashmalinksassociados(String linha){




        String[] tokens = linha.split(" ``` ");
        String line=("");
        for (String token1:tokens){
            if (token1.equals(tokens[0])){

            }
            else{
            line += token1+("  ");
            }

        }
        System.out.println("linha: "+line);


        hashmaplinksassociados.put(tokens[0],removerlinksRepetidos(line));




    }



    public synchronized void escreveNoFicheiro(MulticastSocket socket, byte[] buffer) throws IOException {

    }



    public void run() {
        MulticastSocket socket = null;
        try {
            socket = new MulticastSocket(PORT); // create socket and bind it
            InetAddress mcastaddr = InetAddress.getByName(MULTICAST_ADDRESS);
            socket.joinGroup(new InetSocketAddress(mcastaddr, 0), NetworkInterface.getByIndex(0));
            byte[] buffer = new byte[8192];
            while (true) {
                synchronized (this) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                    try {
                        semaphore.acquire();
                        socket.receive(packet);
                        // Cria um objeto FileWriter com o segundo argumento como true para adicionar conteúdo ao final do arquivo
                        FileWriter fw = new FileWriter(ficheiroTexto, true);
                        BufferedWriter writer = new BufferedWriter(fw);
                        FileWriter fw1 = new FileWriter(arquivolinksassociados, true);
                        BufferedWriter writer1 = new BufferedWriter(fw1);

                        mensagem = new String(packet.getData(), 0, packet.getLength());
                        String[] novamensagem = mensagem.split("´´´");
                        novamensagem[0] += "\n";


                        writer.write(novamensagem[0]);
                        writer.close();
                        String[] novamensagem1 = novamensagem[0].split(" ... ");
                        String d = novamensagem1[0] + novamensagem[1] + "\n";

                        writer1.write(d);
                        writer1.close();


                    } catch (IOException e) {
                        // Lidar com exceções de IO, se ocorrerem
                        e.printStackTrace();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } finally {
                        semaphore.release();
                    }
                }

                try { Thread.sleep((long) (Math.random() * 1000)); } catch (InterruptedException e) { }

            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            socket.close();
            System.out.println(name + " Exiting.");
        }
    }
    public static HashSet<String> removerlinksRepetidos(String texto) {

        String[] palavras = texto.split("  ");


        HashSet<String> hashSet = new HashSet<>();


        for (String palavra : palavras) {
            if (!hashSet.equals(palavra)){
                hashSet.add(palavra);
            }

        }

        return hashSet;
    }
    public static HashSet<String> removerPalavrasRepetidas(String texto) {

        String[] palavras = texto.split(" ");


        HashSet<String> hashSet = new HashSet<>();


        for (String palavra : palavras) {
            if (!hashSet.equals(palavra)){
                hashSet.add(palavra);
            }
        }
        return hashSet;
    }

    public static boolean todasPalavrasNoHashSet(HashSet<String> hashSet1, HashSet<String> frase) {
        // Itera sobre o conjunto de palavras

        int contador=0;

        for (String palavra : frase) {
            // Verifica se a palavra não está presente no HashSet
            for (String elemento:hashSet1)
                if (palavra.equals(elemento)) {
               contador++; // Retorna falso se alguma palavra não for encontrada
            }
        }
        if (contador==frase.size()) {
            return true; // Retorna verdadeiro se todas as palavras forem encontradas
        }
        return false;
    }
    public  URLdata retornaoUrl(String chave){
        for (URLdata url:this.dadosUrls){
            if (chave.equals(url.getURL())){
                return url;
            }
        }
        URLdata url=new URLdata("","","");

        return url;
    }
    public ArrayList<URLdata> urlsPesquisados(HashSet<String> palavras) throws RemoteException{
        contagemPesquisas++;
        long startTime = System.nanoTime();
        readDB();
        
        ArrayList<URLdata> urls1 = new ArrayList<>();
        for (Map.Entry <String, HashSet<String>> entry:hashmapPesquisaPalavras.entrySet()) {
            String chave = entry.getKey();
            HashSet<String> valor = entry.getValue();
            if(todasPalavrasNoHashSet(valor,palavras)){
                URLdata url1=retornaoUrl(chave);
                //System.out.print("encontrou:\n");
                //System.out.println("\n");
                //System.out.println(" URL: " + url1.getURL() +"     titulo    :"+url1.getTitulo()+"    texto: "+url1.getTexto()+"\n");
                urls1.add(url1);
            }
        }
        long endTime = System.nanoTime();

        tempoMedioResposta = (((contagemPesquisas-1)/contagemPesquisas)*tempoMedioResposta)+(1/contagemPesquisas)*(endTime - startTime);
        tempoMedioResposta = ((contagemPesquisas-1)*tempoMedioResposta+(endTime - startTime))/contagemPesquisas;

        //System.out.println("Titulo: " + urls1.get(0).getTitulo());
        return urls1;
    }
    public String retornaTempoMedioResposta() throws RemoteException{
        String tempo = String.valueOf(tempoMedioResposta);
        return tempo;
    }
    public int retornaconatgem(String link){
        int contador=0;
        for (Map.Entry <String, HashSet<String>> entry:hashmaplinksassociados.entrySet()){
            String chave = entry.getKey();
            HashSet<String> valor = entry.getValue();
            for(String elemento: valor){
                if(link.equals(elemento))
                    contador++;

            }

        }
        return contador;

    }
    public HashMap<String,Integer> contagemlinksassociados() throws RemoteException{
        HashMap<String,Integer> novohashmap = new HashMap<>();
        readDBlinksassociados();
        readDB();
        for (URLdata urLdata: dadosUrls){
            novohashmap.put(urLdata.getURL(),retornaconatgem(urLdata.getURL()));


        }
        for (Map.Entry<String, Integer> entry : novohashmap.entrySet()) {
            System.out.println("Chave: " + entry.getKey() + ", Valor: " + entry.getValue());
        }
        hashmapPesquisaPalavras.clear();
        dadosUrls.clear();
        hashmaplinksassociados.clear();
        return novohashmap;

    }


    public ArrayList<String> retornaArrayLinksAssciados(String link) throws RemoteException {
        readDBlinksassociados();
        readDB();
        ArrayList<String> linksassocidados1=new ArrayList<>();
        System.out.print("\nchegou\n");
        for (Map.Entry <String, HashSet<String>> entry:hashmaplinksassociados.entrySet()){
            String chave = entry.getKey();
            HashSet<String> valor = entry.getValue();
            System.out.print("\n"+link+"\n");
            for(String elemento: valor){
                if (link.equals(elemento)){
                    System.out.print("\nencontrou\n");
                    linksassocidados1.add(chave);
                }
            }

        }
        hashmapPesquisaPalavras.clear();
        dadosUrls.clear();
        hashmaplinksassociados.clear();
        return linksassocidados1;


    }
    public boolean VerificaSeNaoTemErro() throws RemoteException {
        return true;
    }
    public String RetornaNome() throws RemoteException{
        return name;
    }
    public void adicionaTempo(Double tempo) throws RemoteException{
        tempos.add(tempo);
    }
    public static void main(String[] args){
        String nomeArquivo = "ficheirotexto.txt";
        String arquivolinksassociados="guardalinks.txt";
        try {
            // Cria um objeto FileWriter com a opção de sobrescrever o arquivo
            FileWriter writer = new FileWriter(nomeArquivo, false);
            FileWriter writer1=new FileWriter(arquivolinksassociados,false);
            writer.write("");
            writer1.write("");
            // Fecha o escritor para liberar recursos
            writer.close();
            writer1.close();

            System.out.println("Conteúdo do arquivo apagado com sucesso.");
        } catch (IOException e) {
            System.out.println("Ocorreu um erro ao tentar aceder o conteúdo do arquivo.");
            e.printStackTrace();
        }
        try{
            GatewayInterface gateway = (GatewayInterface) LocateRegistry.getRegistry(8000).lookup("Gateway");
            System.out.println("StorageBarrel connected to Gateway");
            StorageBarrelThreadInterface storageBarrelThread = new StorageBarrelThread(args[0],nomeArquivo,arquivolinksassociados);
            gateway.addStorageBarrel(storageBarrelThread);
        } catch(RemoteException re) {
            System.out.println("StorageBarrel remote Exception: " + re);
        } catch(Exception e) {
            System.out.println("StorageBarrel Exception 2 in constructor " + e);
        }
    }
}