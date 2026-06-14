package com.chattermind.client;

import com.google.cloud.texttospeech.v1.*;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class GoogleCloudTTSClient {

    private static final Map<String, String> VOICE_MAP = Map.of(
            "tr", "tr-TR-Standard-B",
            "de", "de-DE-Standard-B",
            "en", "en-US-Standard-D"
    );

    public byte[] textToSpeech(String text, String lang) {
        String languageCode;
        String voiceName;

        if (lang != null && (lang.startsWith("tr") || lang.equals("tr"))) {
            languageCode = "tr-TR";
            voiceName = VOICE_MAP.get("tr");
        } else if (lang != null && (lang.startsWith("de") || lang.equals("de"))) {
            languageCode = "de-DE";
            voiceName = VOICE_MAP.get("de");
        } else {
            languageCode = "en-US";
            voiceName = VOICE_MAP.get("en");
        }

        try (TextToSpeechClient ttsClient = TextToSpeechClient.create()) {
            SynthesisInput input = SynthesisInput.newBuilder()
                    .setText(text)
                    .build();

            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode(languageCode)
                    .setName(voiceName)
                    .setSsmlGender(SsmlVoiceGender.MALE)
                    .build();

            AudioConfig audioConfig = AudioConfig.newBuilder()
                    .setAudioEncoding(AudioEncoding.MP3)
                    .build();

            SynthesizeSpeechResponse response = ttsClient.synthesizeSpeech(input, voice, audioConfig);
            return response.getAudioContent().toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Google Cloud TTS error: " + e.getMessage(), e);
        }
    }
}
