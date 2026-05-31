package ru.mephi.sf.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jsmpp.bean.*;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import ru.mephi.sf.exception.SmsSendingException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Slf4j
@Service
public class SmsNotificationService {

    @Value("${smpp.host}")
    private String host;

    @Value("${smpp.port}")
    private int port;

    @Value("${smpp.system_id}")
    private String systemId;

    @Value("${smpp.password}")
    private String password;

    @Value("${smpp.system_type}")
    private String systemType;

    @Value("${smpp.source_addr}")
    private String sourceAddress;

    @PostConstruct
    private void loadConfig() {
        try {
            Properties properties = new Properties();
            properties.load(new ClassPathResource("sms.properties").getInputStream());

            host = properties.getProperty("smpp.host");
            port = Integer.parseInt(properties.getProperty("smpp.port"));
            systemId = properties.getProperty("smpp.system_id");
            password = properties.getProperty("smpp.password");
            systemType = properties.getProperty("smpp.system_type");
            sourceAddress = properties.getProperty("smpp.source_addr");

        } catch (IOException e) {
            throw new SmsSendingException("Failed to load SMPP configuration", e);
        }
    }

    public void sendCode(String destination, String code) {
        SMPPSession session = new SMPPSession();

        try {
            BindParameter bindParameter = new BindParameter(
                    BindType.BIND_TX,
                    systemId,
                    password,
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress
            );

            session.connectAndBind(host, port, bindParameter);

            session.submitShortMessage(
                    systemType,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddress,
                    TypeOfNumber.UNKNOWN,
                    NumberingPlanIndicator.UNKNOWN,
                    destination,
                    new ESMClass(),
                    (byte) 0,
                    (byte) 1,
                    null,
                    null,
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
                    (byte) 0,
                    new GeneralDataCoding(Alphabet.ALPHA_DEFAULT),
                    (byte) 0,
                    ("Your code: " + code).getBytes(StandardCharsets.UTF_8)
            );

            log.info("SMS sent successfully to {}", destination);
        } catch (Exception e) {
            log.error("Failed to send SMS to {}", destination, e);
            throw new SmsSendingException("Failed to send SMS to " + destination, e);
        } finally {
            session.unbindAndClose();
        }
    }
}
