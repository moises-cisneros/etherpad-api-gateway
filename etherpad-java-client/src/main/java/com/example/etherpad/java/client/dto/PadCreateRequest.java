package com.example.etherpad.java.client.dto;

import lombok.Data;

@Data
public class PadCreateRequest {
    private String pad_id;
    private String text;
}