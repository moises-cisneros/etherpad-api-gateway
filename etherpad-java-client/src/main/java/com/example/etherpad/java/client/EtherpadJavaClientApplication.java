package com.example.etherpad.java.client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EtherpadJavaClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(EtherpadJavaClientApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("=== SERVIDOR ETHERPAD SPRING BOOT ===");
        System.out.println("========================================");
        System.out.println("URL: http://localhost:8080");
        System.out.println("\n📋 Endpoints disponibles:");
        System.out.println("  GET    /api/etherpad/health               - Estado");
        System.out.println("  GET    /api/etherpad/pads                 - Listar pads");
        System.out.println("  POST   /api/etherpad/pads                 - Crear pad");
        System.out.println("  GET    /api/etherpad/pads/{id}/content    - Ver contenido");
        System.out.println("  PUT    /api/etherpad/pads/{id}/content    - Actualizar");
        System.out.println("  DELETE /api/etherpad/pads/{id}            - Eliminar");
        System.out.println("  GET    /api/etherpad/pads/{id}/revisions  - Revisiones");
        System.out.println("  GET    /api/etherpad/pads/{id}/readonly   - URL readonly");
        System.out.println("========================================\n");
    }
}