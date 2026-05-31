package ru.mephi.sf.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.mephi.sf.exception.TelegramSendingException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Slf4j
@Service
public class TelegramNotificationService {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.chat.id}")
    private String chatId;

    private String telegramApiUrl;

    private HttpClient httpClient;

    @PostConstruct
    public void init() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.telegramApiUrl = "https://api.telegram.org/bot" + botToken + "/sendMessage";
    }

    public void sendCode(String destination, String code) {
        // 1. Формируем текст сообщения с кодом подтверждения
        String message = String.format("%s, your confirmation code is: %s", destination, code);

        // 2. Собираем URL для запроса к Telegram Bot API
        String url = String.format("%s?chat_id=%s&text=%s",
                telegramApiUrl,
                chatId,
                urlEncode(message));

        // 3. Передаём готовый URL в метод отправки запроса
        sendTelegramRequest(url);
    }

    private void sendTelegramRequest(String url) {
        // 1. Создаём GET-запрос к Telegram API
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            // 2. Отправляем запрос и получаем ответ в виде строки
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            // 3. Проверяем HTTP-статус ответа
            int statusCode = response.statusCode();
            if (statusCode != 200) {
                log.error("Telegram API error. Status code: {}", statusCode);
                throw new TelegramSendingException("Telegram API error. Status code: " + statusCode);
            } else {
                log.info("Telegram message sent successfully");
            }
        } catch (InterruptedException e) {
            // 4. Если поток был прерван, логируем ошибку и восстанавливаем флаг прерывания
            log.error("Error sending Telegram message: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
            throw new TelegramSendingException("Error sending Telegram message", e);
        } catch (IOException e) {
            // 5. Если произошла ошибка ввода-вывода, логируем её
            log.error("Error sending Telegram message: {}", e.getMessage(), e);
            throw new TelegramSendingException("Error sending Telegram message", e);
        }
    }

    private static String urlEncode(String value) {
        // Кодируем текст сообщения, чтобы его можно было безопасно передать в URL
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
