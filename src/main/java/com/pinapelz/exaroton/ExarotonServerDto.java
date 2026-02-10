package com.pinapelz.exaroton;

import java.util.Objects;

/** Minimal subset of the server payload we use. */
public class ExarotonServerDto {
    public String id;
    public String name;
    public String address;
    public Integer status;
    public Integer port;

    public boolean isOnline() {
        return ExarotonServerStatus.fromCode(status) == ExarotonServerStatus.ONLINE;
    }

    @Override
    public String toString() {
        return "ExarotonServerDto{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", status=" + status +
                ", port=" + port +
                '}';
    }
}
