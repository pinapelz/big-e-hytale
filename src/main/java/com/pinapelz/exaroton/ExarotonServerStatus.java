package com.pinapelz.exaroton;

/**
 * Server status codes per API.TXT:
 * 0 = OFFLINE; 1 = ONLINE; 2 = STARTING; 3 = STOPPING; 4 = RESTARTING;
 * 5 = SAVING; 6 = LOADING; 7 = CRASHED; 8 = PENDING; 10 = PREPARING;
 */
public enum ExarotonServerStatus {
    OFFLINE(0),
    ONLINE(1),
    STARTING(2),
    STOPPING(3),
    RESTARTING(4),
    SAVING(5),
    LOADING(6),
    CRASHED(7),
    PENDING(8),
    PREPARING(10),
    UNKNOWN(-1);

    public final int code;

    ExarotonServerStatus(int code) {
        this.code = code;
    }

    public static ExarotonServerStatus fromCode(Integer code) {
        if (code == null) return UNKNOWN;
        for (ExarotonServerStatus s : values()) {
            if (s.code == code) return s;
        }
        return UNKNOWN;
    }
}
