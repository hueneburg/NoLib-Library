package com.github.hueneburg.noliblib.server.request;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Request {
    public static Request from(StringBuilder b) throws IllegalRequestException, NoLengthException {
        return Request.from(b.toString());
    }
    
    public static Request from(String s) throws IllegalRequestException, NoLengthException {
        return RequestParser.fromString(s);
    }

    static Builder builder() {
        return new Builder();
    }

    private final Method method;
    private final String path;
    private final Map<String, String> headers;
    private final String body;
    private final Map<String, String> queryParams;

    private Request(Method method, String path, Map<String, String> headers, String body, Map<String, String> queryParams) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.body = body;
        this.queryParams = queryParams;
    }

    @Override
    public String toString() {
        final var sb = new StringBuilder();
        sb.append("Request(method=");
        sb.append(method.name());
        sb.append(", path=");
        sb.append(path);
        sb.append(", headers={");
        sb.append(String.join(", ", headers.entrySet().stream().map(e -> {
            sb.append(e.getKey());
            sb.append('=');
            sb.append(e.getValue());
            return sb.toString();
        }).collect(Collectors.toList())));
        sb.append("}, body=");
        sb.append(body);
        sb.append(", queryParams={");
        sb.append(String.join(", ", queryParams.entrySet().stream().map(e -> {
            sb.append(e.getKey());
            sb.append('=');
            sb.append(e.getValue());
            return sb.toString();
        }).collect(Collectors.toList())));
        return sb.append("})").toString();
    }

    static class Builder {
        Method method;
        String path;
        Map<String, String> headers = new HashMap<>();;
        String body;
        Map<String, String> queryParams = new HashMap<>();

        public Builder addHeader(final String name, final String value) {
            final var n = name.trim().toLowerCase();
            final var va = value.trim();
            headers.compute(n, (_, v) -> (v == null) ? va : v + ',' + va);
            return this;
        }

        public String getHeader(final String name) {
            if (name == null) {
                return null;
            }
            return headers.get(name.toLowerCase().trim());
        }

        public Builder clearHeaders() {
            headers.clear();
            return this;
        }

        public Builder method(final Method method) {
            this.method = method;
            return this;
        }

        public Method getMethod() {
            return method;
        }

        public Builder path(final String path) {
            this.path = path;
            return this;
        }

        public String getPath() {
            return path;
        }

        public Builder body(final String body) {
            this.body = body;
            return this;
        }

        public String getBody() {
            return body;
        }

        public Builder addQueryParam(String name, String value) {
            final var n = name.trim().toLowerCase();
            final var va = value.trim();
            queryParams.compute(n, (_, v) -> (v == null) ? va : v + ',' + va);
            return this;
        }

        public Request build() {
            return new Request(
                method,
                path,
                headers,
                body,
                queryParams
            );
        }
    }
}
