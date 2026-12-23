package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.ClockCode;

public record CodeView(String code, String expiresAt) {

    public static CodeView of(ClockCode clockCode) {
        return new CodeView(clockCode.code(), clockCode.expiresAt().toString());
    }
}
