package com.example.etherpad.java.client.controller;

import com.example.etherpad.java.client.dto.ApiResponse;
import com.example.etherpad.java.client.dto.PadCreateRequest;
import com.example.etherpad.java.client.dto.PadUpdateRequest;
import com.example.etherpad.java.client.service.EtherpadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/etherpad")
@CrossOrigin(origins = "*") // Permitir CORS
public class EtherpadController {

    @Autowired
    private EtherpadService etherpadService;

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "running");
        status.put("service", "Etherpad Java Client");
        return ResponseEntity.ok(ApiResponse.success("Servidor funcionando", status));
    }

    @GetMapping("/pads")
    public ResponseEntity<ApiResponse<List<String>>> listAllPads() {
        try {
            List<String> pads = etherpadService.listAllPads();
            return ResponseEntity.ok(ApiResponse.success("Pads obtenidos exitosamente", pads));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al obtener pads: " + e.getMessage()));
        }
    }

    @PostMapping("/pads")
    public ResponseEntity<ApiResponse<Map<String, String>>> createPad(@RequestBody PadCreateRequest request) {
        try {
            etherpadService.createPad(request.getPad_id(), request.getText());
            Map<String, String> data = new HashMap<>();
            data.put("pad_id", request.getPad_id());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Pad creado exitosamente", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error al crear pad: " + e.getMessage()));
        }
    }

    @GetMapping("/pads/{padId}/content")
    public ResponseEntity<ApiResponse<Map<String, String>>> getPadContent(@PathVariable String padId) {
        try {
            String content = etherpadService.getPadContent(padId);
            Map<String, String> data = new HashMap<>();
            data.put("pad_id", padId);
            data.put("content", content);
            return ResponseEntity.ok(ApiResponse.success("Contenido obtenido", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Pad no encontrado: " + padId));
        }
    }

    @PutMapping("/pads/{padId}/content")
    public ResponseEntity<ApiResponse<Void>> updatePadContent(@PathVariable String padId, 
                                                               @RequestBody PadUpdateRequest request) {
        try {
            etherpadService.setPadContent(padId, request.getText());
            return ResponseEntity.ok(ApiResponse.success("Pad actualizado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error al actualizar pad: " + e.getMessage()));
        }
    }

    @DeleteMapping("/pads/{padId}")
    public ResponseEntity<ApiResponse<Void>> deletePad(@PathVariable String padId) {
        try {
            etherpadService.deletePad(padId);
            return ResponseEntity.ok(ApiResponse.success("Pad eliminado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Pad no encontrado: " + padId));
        }
    }

    @GetMapping("/pads/{padId}/revisions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRevisions(@PathVariable String padId) {
        try {
            Long revisions = etherpadService.getRevisionsCount(padId);
            Map<String, Object> data = new HashMap<>();
            data.put("pad_id", padId);
            data.put("revisions", revisions);
            return ResponseEntity.ok(ApiResponse.success("Revisiones obtenidas", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Pad no encontrado: " + padId));
        }
    }

    @GetMapping("/pads/{padId}/readonly")
    public ResponseEntity<ApiResponse<Map<String, String>>> getReadOnlyUrl(@PathVariable String padId) {
        try {
            String readOnlyId = etherpadService.getReadOnlyId(padId);
            Map<String, String> data = new HashMap<>();
            data.put("pad_id", padId);
            data.put("readonly_id", readOnlyId);
            data.put("readonly_url", "http://localhost:9001/p/" + readOnlyId);
            return ResponseEntity.ok(ApiResponse.success("URL readonly obtenida", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Pad no encontrado: " + padId));
        }
    }
}