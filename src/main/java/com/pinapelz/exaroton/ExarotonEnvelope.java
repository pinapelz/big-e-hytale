package com.pinapelz.exaroton;

/**
 * Generic response envelope per API.TXT:
 * {"success": true/false, "error": string|null, "data": ...}
 */
public class ExarotonEnvelope<T> {
    public boolean success;
    public String error;
    public T data;
}
