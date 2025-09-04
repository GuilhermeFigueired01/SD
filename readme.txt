# SD_projeto

Motor de pesquisa de páginas Web no âmbito da disciplina Sistema Distribuídos.

Trabalho realizado por:
- André Pinto
- Guilherme Figueiredo

---

## Instalação da biblioteca jsoup no IntelliJ IDEA

Para poder executar o programa é necessário implementar a biblioteca jsoup disponibilizada pelo ficheiro jsoup-1.17.2.jar, este ficheiro deverá ficar na pasta SD_projeto tal como o demonstrado. Para implementar a biblioteca deve aceder às dependencias e colocar o ficheiro jar.

## Compilar os ficheiros java

Para compilar os ficheiros java do backend presentes na pasta backend deve abrir um terminal na pasta backend e executar a linha de código:
- javac -cp ".;jsoup-1.17.2.jar" *.java
Para compilar os ficheiros java do frontend com recurso ao springboot presentes na pasta frontend deve abrir um terminal na pasta Googol e executar a linha de código:


Nota: o ficheiro jsoup-1.17.2.jar deverá estar dentro da pasta do backend.

## Executar os ficheiros java

Na execução dos ficheiros deve correr cada classe com um terminal diferente aberto na pasta src. A linha de código no terminal que deve colocar para cada classe e thread é o seguinte:
- Downloader          - java -cp ".;jsoup-1.17.2.jar" .\Downloader.java "nome do downloader"
- Gateway             - java Gateway.java
- StorageBarrelThread - java StorageBarrelThread.java "Nome do StorageBarrel"
- URLqueue            - java URLqueue.java

Nota: O caminho presente no Downloader é o caminho do ficheiro jsoup-1.17.2.jar que deve ser implementado entre as aspas e os dois pontos, onde se situa o cardinal -cp "#;." Downloader
## Executar o springboot

- ./mvnw spring-boot:run
Nota: A pasta .mvn\wrapper com o ficheiro maven-wrapper.jar deverá estar dentro da pasta, verifique isso antes de usar o springboot

## Ordem de execução das classes

Tendo em conta a arquitetura do programa existe uma ordem especifica para correr as classes e threads:
1º URLqueue, 2º Gateway, 3º ( Downloader, StorageBarrelThread), 4º Spring Boot


Nota: Qualquer outra classe e ficheiro não referido anteriormente não deve ser executado.