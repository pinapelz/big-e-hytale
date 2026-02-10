package com.pinapelz.exaroton;

public final class PortalMessages {
    private PortalMessages() {
    }

    public static String forStatus(ExarotonServerStatus status) {
        return switch (status) {
            case OFFLINE -> "The server rests quietly, waiting to awaken.";
            case STARTING, LOADING, RESTARTING, PREPARING, PENDING -> "The server stirs and powers up. Please hold.";
            case STOPPING, SAVING -> "The server winds down, securing all its work.";
            case ONLINE -> "The server hums steadily, ready for action.";
            case CRASHED -> "Server crashed unexpectedly. Contact an administrator.";
            case UNKNOWN -> "Server status unclear. Summon an administrator.";
        };
    }
}

