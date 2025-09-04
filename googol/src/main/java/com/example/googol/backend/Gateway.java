package com.example.googol.backend;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.stream.Collectors;


public class Gateway extends UnicastRemoteObject implements GatewayInterface{
    private URLqueueInterface queue;
    private ArrayList<StorageBarrelThreadInterface> listBarrels;
    private HashMap<String, Integer> topPesquisas;
    public Gateway() throws RemoteException {
        super();
        this.listBarrels = new ArrayList<>();
        this.topPesquisas = new HashMap<>();
        try{
            this.queue = (URLqueueInterface) LocateRegistry.getRegistry(9000).lookup("URLqueue");
            System.out.println("Gateway connected to URLQueue");
        } catch(RemoteException re) {
            System.out.println("Gateway remote Exception: Cannot connect to URLQueue" + re);
        } catch(Exception e) {
            System.out.println("Gateway Exception in constructor " + e);
        }
    }
    public void new_url(String url) throws RemoteException {
        queue.addURL(url);
        System.out.println("url " + url + " adicionado");
    }
    public void addStorageBarrel(StorageBarrelThreadInterface storageBarrel) throws RemoteException{
        //System.out.println("Barrel a adicionar...");
        listBarrels.add(storageBarrel);
        System.out.println("Barrel adicionado");
    }
    public HashMap<String, Integer> ordenarHashMapPorValor(HashMap<String, Integer> hashMap) {
        // Converter o HashMap para uma lista de Map.Entry
        List<Map.Entry<String, Integer>> lista = new LinkedList<>(hashMap.entrySet());

        // Classificar a lista com base nos valores (inteiros) em ordem decrescente
        Collections.sort(lista, new Comparator<Map.Entry<String, Integer>>() {
            public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                return o2.getValue().compareTo(o1.getValue());
            }
        });

        // Colocar os elementos ordenados em um novo LinkedHashMap
        LinkedHashMap<String, Integer> hashMapOrdenado = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : lista) {
            hashMapOrdenado.put(entry.getKey(), entry.getValue());
        }

        return hashMapOrdenado;

    }


    public HashMap<String,Integer> resultadosOrdenadosPeloNumeroDeLigacoes() throws RemoteException {
        Random rand = new Random();
        //numero random entre 0 e listBarrels.size(), devolve um storage barrel random
        //System.out.println("Pesquisar barrel: ");
        HashMap<String,Integer> contagens = new HashMap<>();
        /*for (Map.Entry<String, Integer> entry : listBarrels.get(rand.nextInt(listBarrels.size())).contagemlinksassociados().entrySet()) {
            System.out.println("Chave: " + entry.getKey() + ", Valor: " + entry.getValue());
        }*/
        try {
            contagens = listBarrels.get(rand.nextInt(listBarrels.size())).contagemlinksassociados();
            contagens = ordenarHashMapPorValor(contagens);
        } catch (RemoteException re) {
            System.out.println("Exception 3 in Gateway" + re);
        }

        return contagens;

    }


    public ArrayList<String> linksAssociadosaolink(String link) throws RemoteException {

        Random rand = new Random();
        ArrayList<String> minhaString=new ArrayList<>();
        try {
            minhaString = listBarrels.get(rand.nextInt(listBarrels.size())).retornaArrayLinksAssciados(link);


        } catch (RemoteException re) {
            System.out.println("Exception 4 in Gateway" + re);
        }
        return minhaString;
    }

    public ArrayList<String> search_url(HashSet<String> palavras) throws RemoteException {
        for(String palavra: palavras){
            if(this.topPesquisas.containsKey(palavra))
                this.topPesquisas.put(palavra, this.topPesquisas.get(palavra)+1);
            else{
                this.topPesquisas.put(palavra,1);
            }
        }

        System.out.println("Pesquisar barrel: ");
        ArrayList<URLdata> urls = new ArrayList<>();
        try {
            urls = getActiveStorageBarrel().urlsPesquisados(palavras);
        } catch (RemoteException re) {
            System.out.println("Exception 2 in Gateway" + re);
        }

        HashMap <String,Integer> contagens = resultadosOrdenadosPeloNumeroDeLigacoes();

        ArrayList<String> urls_ordenados = new ArrayList<>(contagens.keySet());

        // Ordena a lista de URLdata de acordo com os valores no HashMap
        urls.sort((urlData1, urlData2) -> {
            String url1 = urlData1.getURL();
            String url2 = urlData2.getURL();
            return Integer.compare(urls_ordenados.indexOf(url1), urls_ordenados.indexOf(url2));
        });

        ArrayList<String> urls_em_string = new ArrayList<>();
        int num_musica = 1;
        int num_grupo = 0;
        urls_em_string.add("Grupo: " + num_grupo + "\n");
        for(URLdata url: urls){
            //valor do numero de links associados ao url
            Integer value = contagens.get(url.getURL());

            urls_em_string.add(/*"valor: " + value + */" URL: " + url.getURL() + " Titulo: " + url.getTitulo() + " Texto: " + url.getTexto()+/*.substring(0, url.getTexto().indexOf('.') + 1)*/ "\n");
            //System.out.println("URL: " + url.getURL() + " Titulo: " + url.getTitulo() + " Texto: " + url.getTexto()+/*.substring(0, url.getTexto().indexOf('.') + 1)*/ "\n");
            if (num_musica == 10){
                num_grupo++;
                urls_em_string.add("Grupo: " + num_grupo + "\n");
                num_musica = 0;
            }
            num_musica++;
        }
        return urls_em_string;

    }
    public StorageBarrelThreadInterface getActiveStorageBarrel() throws RemoteException {
        StorageBarrelThreadInterface storageBarrelAtivo = listBarrels.get(0);
        for(StorageBarrelThreadInterface storageBarrel: listBarrels){
            if(VerificaSeStorageBarrelEstaAtivo(storageBarrel)){
                System.out.println("StorageBarrel em movimento: " + storageBarrel.RetornaNome());
                return storageBarrel;
            }
        }
        return storageBarrelAtivo;
    }
    public ArrayList<BarrelInfo> listaBarrelsAtivos() throws RemoteException{
        ArrayList<BarrelInfo> listaBarrels = new ArrayList<>();
        for(StorageBarrelThreadInterface storageBarrel: listBarrels){
            if(VerificaSeStorageBarrelEstaAtivo(storageBarrel)){ 
                BarrelInfo barrelInfo = new BarrelInfo(storageBarrel.RetornaNome(),storageBarrel.retornaTempoMedioResposta());
                listaBarrels.add(barrelInfo);
            }
        }
        return listaBarrels;
    }
    public boolean VerificaSeStorageBarrelEstaAtivo(StorageBarrelThreadInterface storageBarrel){
        try{
            storageBarrel.VerificaSeNaoTemErro();
            return true;
        } catch(RemoteException re) {
            System.out.println("Exception StorageBarrel: inativo");
            //System.out.println("" + re);
            return false;
        }
    }
    public ArrayList<String> top10pesquisas() throws RemoteException{
        // Ordena o HashMap por valores em ordem decrescente
        List<Map.Entry<String, Integer>> chavesOrdenadas = topPesquisas.entrySet()
                .stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .toList();

        // Extrai as top 10 chaves para um ArrayList<String>
        return chavesOrdenadas.stream()
                .limit(10)  // Limita para as 10 primeiras entradas ou menos, se houver menos de 10
                .map(entry -> entry.getKey() + " - " + entry.getValue())
                .collect(Collectors.toCollection(ArrayList::new));
    }
    // =========================================================
    public static void main(String[] args) throws RemoteException {
        try {
            GatewayInterface gateway = new Gateway();
            Registry r = LocateRegistry.createRegistry(8000);
            r.rebind("Gateway", gateway);
        } catch (RemoteException re) {
            System.out.println("Exception in Gateway" + re);
        }
    }
}
