package com.github.hueneburg.noliblib.server.request;

public class NoLengthException extends Exception {
    public NoLengthException() {
        super("No Content-Length header provided, even though it is necessary.");
    }
}
