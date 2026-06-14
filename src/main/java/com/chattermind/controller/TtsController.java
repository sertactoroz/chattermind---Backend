package com.chattermind.controller;

import com.chattermind.client.GoogleCloudTTSClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tts")
public class TtsController {

    private final GoogleCloudTTSClient ttsClient;

    public TtsController(GoogleCloudTTSClient ttsClient) {
        this.ttsClient = ttsClient;
    }

    @PostMapping(produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> synthesize(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        String lang = request.getOrDefault("lang", "en");

        byte[] audio = ttsClient.textToSpeech(text, lang);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "audio/mpeg")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=tts.mp3")
                .body(audio);
    }
}
