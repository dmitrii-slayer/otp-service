package ru.mephi.sf.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpConfiguration {
    private Long id;
    private Integer codeLength;
    private Integer expiryMinutes;
    private OffsetDateTime updatedAt;
}
