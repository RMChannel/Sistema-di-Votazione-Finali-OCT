package com.oct.votazionev3.Model;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@Component
public class Log {
    private File file;
    private FileWriter fw;

    @PostConstruct
    private void init() throws IOException {
        if(file==null || !file.exists()) {
            file = new File("log.txt");
        }
        fw = new FileWriter(file, true);
        System.out.println("Logger inizializzato. File di log in: " + file.getAbsolutePath());
    }

    @PreDestroy
    private void destroy() {
        try {
            fw.close();
        } catch (IOException e) {
            System.err.println("Errore durante la chiusura del file");
        }
    }

    public synchronized void addLog(String log) {
        try {
            System.out.println(log);
            fw.write(log + "\n");
            fw.flush();
        } catch (IOException e) {
            System.err.println("Errore durante la scrittura del log");
        }
    }
}
