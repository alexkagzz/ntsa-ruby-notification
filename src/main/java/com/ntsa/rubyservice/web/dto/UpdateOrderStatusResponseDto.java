package com.ntsa.rubyservice.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateOrderStatusResponseDto {
    
    private String code;
    private String message;
    private boolean success;

    public UpdateOrderStatusResponseDto() {
    }

    public UpdateOrderStatusResponseDto(String code, String message) {
        this.code = code;
        this.message = message;
        this.success = "OK".equalsIgnoreCase(code);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
        this.success = "OK".equalsIgnoreCase(code);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return "UpdateOrderStatusResponseDto{" +
                "code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", success=" + success +
                '}';
    }
}

