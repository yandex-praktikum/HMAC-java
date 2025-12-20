package ru.yandex.practicum.dto;

public class VerifyRequest {

    private String msg;
    private String signature;

    public VerifyRequest() {
    }

    public VerifyRequest(String msg, String signature) {
        this.msg = msg;
        this.signature = signature;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
