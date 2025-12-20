package ru.yandex.practicum.dto;

public class VerifyResponse {

    private boolean ok;

    public VerifyResponse() {
    }

    public VerifyResponse(boolean ok) {
        this.ok = ok;
    }

    public boolean isOk() {
        return ok;
    }

    public void setOk(boolean ok) {
        this.ok = ok;
    }
}
