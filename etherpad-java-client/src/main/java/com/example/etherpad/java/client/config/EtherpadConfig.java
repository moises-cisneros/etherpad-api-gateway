package com.example.etherpad.java.client.config;

import net.gjerull.etherpad.client.EPLiteClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Configuration
public class EtherpadConfig {

    @Value("${etherpad.api.url:http://localhost:9001}")
    private String etherpadUrl;

    @Bean
    public EPLiteClient etherpadClient() {
        // Intentar cargar API key desde archivo
        String apiKey = loadApiKey();
        
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("No se pudo cargar la API key de Etherpad");
        }
        
        System.out.println("✓ Conectando a Etherpad en: " + etherpadUrl);
        System.out.println("✓ API Key cargada: " + apiKey.substring(0, 20) + "...");
        
        return new EPLiteClient(etherpadUrl, apiKey);
    }
    
    private String loadApiKey() {
        // Buscar en múltiples ubicaciones
        String[] paths = {"apikey.txt", "../apikey.txt", "src/main/resources/apikey.txt"};
        
        for (String path : paths) {
            try {
                String key = Files.readAllLines(Paths.get(path)).get(0).trim();
                if (!key.isEmpty()) {
                    System.out.println("✓ API Key cargada desde: " + path);
                    return key;
                }
            } catch (IOException e) {
                // Continuar buscando
            }
        }
        
        // Si no encuentra, usar variable de entorno
        String envKey = System.getenv("ETHERAD_API_KEY");
        if (envKey != null && !envKey.isEmpty()) {
            System.out.println("✓ API Key cargada desde variable de entorno");
            return envKey;
        }
        
        throw new RuntimeException("No se encontró archivo apikey.txt ni variable de entorno ETHERAD_API_KEY");
    }
}