package ru.mephi.sf.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.mephi.sf.exception.FileSavingException;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;

@Slf4j
@Service
public class FileNotificationService {

    private static final String OTP_FILE_PATH = "otp_codes.txt";

    public void saveCode(String destination, String code) {
        StringBuilder content = new StringBuilder();
        content.append("========================================\n");
        content.append("OTP Code Generated\n");
        content.append("========================================\n");
        content.append("Timestamp: ").append(OffsetDateTime.now()).append("\n");
        content.append("Destination: ").append(destination).append("\n");
        content.append("Code: ").append(code).append("\n");
        content.append("========================================\n\n");

        try {
            Path path = Paths.get(OTP_FILE_PATH);
            if (!Files.exists(path)) {
                Files.createFile(path);
            }

            try (FileWriter writer = new FileWriter(OTP_FILE_PATH, true)) {
                writer.write(content.toString());
            }

            log.info("OTP code saved successfully to {}", OTP_FILE_PATH);
        } catch (IOException e) {
            log.error("Failed to save OTP code to file", e);
            throw new FileSavingException("Failed to save OTP code to file", e);
        }
    }
}
