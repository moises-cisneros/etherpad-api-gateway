package com.example.etherpad.java.client.service;

import net.gjerull.etherpad.client.EPLiteClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EtherpadService {

    @Autowired
    private EPLiteClient etherpadClient;

    public List<String> listAllPads() {
        Map<String, Object> result = etherpadClient.listAllPads();
        return (List<String>) result.get("padIDs");
    }

    public void createPad(String padId, String text) {
        etherpadClient.createPad(padId);
        if (text != null && !text.isEmpty()) {
            etherpadClient.setText(padId, text);
        }
    }

    public String getPadContent(String padId) {
        Map<String, Object> result = etherpadClient.getText(padId);
        return (String) result.get("text");
    }

    public void setPadContent(String padId, String text) {
        etherpadClient.setText(padId, text);
    }

    public void deletePad(String padId) {
        etherpadClient.deletePad(padId);
    }

    public Long getRevisionsCount(String padId) {
        Map<String, Object> result = etherpadClient.getRevisionsCount(padId);
        return (Long) result.get("revisions");
    }

    public String getReadOnlyId(String padId) {
        Map<String, Object> result = etherpadClient.getReadOnlyID(padId);
        return (String) result.get("readOnlyID");
    }
}