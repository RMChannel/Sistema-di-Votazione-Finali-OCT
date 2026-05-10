package com.oct.votazionev3.Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class LogTest {

    @Autowired
    private Log log;

    private static final String LOG_FILE_NAME = "log.txt";

    @Test
    @DisplayName("Log: addLog scrive correttamente nel file")
    void addLogWritesToFile() throws IOException {
        String testMessage = "Test log message " + System.currentTimeMillis();
        log.addLog(testMessage);

        File file = new File(LOG_FILE_NAME);
        assertThat(file).exists();

        boolean found = false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals(testMessage)) {
                    found = true;
                    break;
                }
            }
        }
        assertThat(found).isTrue();
    }
}
