package com.example.googol.frontend;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.googol.backend.BarrelInfo;

@Controller
public class GreetingController {

    @GetMapping("/")
    public String client(){
        return "googol";
    }

    @PostMapping("/add-url")
    public String addUrl(Model model) {
        // Código para lidar com "Adicionar url"
        model.addAttribute("url", new Mensagens());
        return "add-url";
    }

    @PostMapping("/add-url-result")
    public String addUrlResultado(@ModelAttribute Mensagens url) {
        System.out.println("\n" + url.url + "\n");
        Client client = new Client();
        try{
            client.adiciona_url(url.url);
        }catch (RemoteException re) {
            System.err.println("Exception in Client: " + re.getMessage());
            re.printStackTrace();
        }
        return "add-url-result";
    }

    @PostMapping("/search-site")
    public String searchSite(Model model) {
        // Código para lidar com "Pesquisar site"
        model.addAttribute("palavras", new Mensagens());
        return "search-site";
    }

    private static final int PAGE_SIZE = 10; // Número de resultados por página

    @GetMapping("/search-site-result")
    public String searchSiteResultado(@ModelAttribute Mensagens palavras,
                                  @RequestParam(name = "page", defaultValue = "0") int page,
                                  Model model) {
    Client client = new Client();
    System.out.println(palavras.url);
    try {
        List<String> resultList = client.pesquisa_site(palavras.url);
        model.addAttribute("lista_urls", resultList);
    } catch (RemoteException re) {
        System.err.println("Exception in Client: " + re.getMessage());
        re.printStackTrace();
    }
    return "search-site-result";
    }


    @PostMapping("/associated-links")
    public String associatedLinks(Model model) {
        // Código para lidar com "Saber links associados"
        model.addAttribute("url", new Mensagens());
        return "associated-links";
    }

    @PostMapping("/associated-links-result")
    public String associatedLinksResultados(@ModelAttribute Mensagens url, Model model) {
        Client client = new Client();
        try {
            url.lista = client.linksAssociadosUrl(url.url);
        } catch (RemoteException re) {
            System.err.println("Exception in Client: " + re.getMessage());
            re.printStackTrace();
        }
        model.addAttribute("lista_urls", url.lista);
        return "associated-links-result";
    }

    @PostMapping("/admin-page")
    public String adminPage(Model model) {
        // Código para lidar com "Pagina de administracao"
        model.addAttribute("nome", "Pagina de adeministração");
        return "admin-page";
    }

    @PostMapping("/common-searches")
    public String commonSearches(Model model) {
        // Código para lidar com "10 pesquisas mais comuns"
        Client client = new Client();
        Mensagens mensagen = new Mensagens();
        try{
            mensagen.lista = client.top10pesquisas();
        }catch (RemoteException re) {
            System.err.println("Exception in Client: " + re.getMessage());
            re.printStackTrace();
        }
        model.addAttribute("lista_top_10", mensagen.lista);
        return "common-searches"; 
    }

    @PostMapping("/active-barrels")
    public String activeBarrels(Model model) {
        // Código para lidar com "Lista de Barrels ativos"
        Client client = new Client();
        Mensagens mensagen = new Mensagens();
        try{
            mensagen.lista_barrels = client.barrelsAtivos();
            System.out.println(mensagen.lista);
        }catch (RemoteException re) {
            System.err.println("Exception in Client: " + re.getMessage());
            re.printStackTrace();
        }
        model.addAttribute("lista_barrels", mensagen.lista_barrels);
        return "active-barrels"; 
    }

    @PostMapping("/average-response-time")
    public String averageResponseTime() {
        // Código para lidar com "Tempo médio de resposta a pesquisas"
        return "average-response-time";
    }

    public static class Mensagens {
        private String url;
        private ArrayList<String> lista;
        private ArrayList<BarrelInfo> lista_barrels;

        public String getUrl() {
            return url;
        }
        public ArrayList<BarrelInfo> getLista_barrels() {
            return lista_barrels;
        }


        public void setUrl(String url) {
            this.url = url;
        }
    }

}