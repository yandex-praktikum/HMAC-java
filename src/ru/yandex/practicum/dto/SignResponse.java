package ru.yandex.practicum.dto;

public class SignResponse {

    private String signature;

    public SignResponse() {
    }

    public SignResponse(String signature) {
        this.signature = signature;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
