-- дефолтная конфигурация
INSERT INTO otp_configuration (code_length, expiry_minutes)
VALUES (6, 5) 
ON CONFLICT DO NOTHING;
