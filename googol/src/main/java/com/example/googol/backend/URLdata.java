package com.example.googol.backend;

import java.io.Serializable;

public class URLdata implements Serializable {

        private String titulo;
        private String URL;
        private String texto;

        public URLdata(String  URL, String titulo, String texto) {
            this.titulo = titulo;
            this.URL = URL;
            this.texto = texto;
        }

        public String getTitulo() {
            return titulo;
        }

        public void setTitulo(String titulo) {
            this.titulo = titulo;
        }

        public String getURL() {
            return URL;
        }

        public void setURL(String URL) {
            this.URL = URL;
        }

        public String getTexto() {
            return texto;
        }

        public void setTexto(String texto) {
            this.texto = texto;
        }
}





