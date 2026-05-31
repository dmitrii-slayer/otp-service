package ru.mephi.sf.rest.dto;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class ErrorResponse {

    private OffsetDateTime timestamp;
    private String message;
}
