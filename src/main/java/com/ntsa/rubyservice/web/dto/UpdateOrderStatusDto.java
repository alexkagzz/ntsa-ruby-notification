package com.ntsa.rubyservice.web.dto;

public class UpdateOrderStatusDto {
    private String orderId;
    private String status;
    private String csn;
    private String cbn;
    private String message;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCsn() {
        return csn;
    }

    public void setCsn(String csn) {
        this.csn = csn;
    }

    public String getCbn() {
        return cbn;
    }

    public void setCbn(String cbn) {
        this.cbn = cbn;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "UpdateOrderStatusDto{" +
                "orderId='" + orderId + '\'' +
                ", status='" + status + '\'' +
                ", csn='" + csn + '\'' +
                ", cbn='" + cbn + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}

