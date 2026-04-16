package com.github.hueneburg.noliblib.server.request;

import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Set;

class RequestParser {
    final static Set<String> UNIQUE_HEADERS = Set.of("set-cookie");
    final static String CONTENT_LENGTH_HEADER = "content-length";
    final static Set<Method> LENGTH_REQUIRED_METHODS = Set.of(Method.PUT, Method.POST, Method.PATCH);
    final static Set<Method> NO_BODY_METHODS = Set.of(Method.GET, Method.DELETE, Method.HEAD, Method.OPTIONS);
    final static Charset UTF8 = Charset.forName("UTF-8");

    static Request fromString(String s) throws IllegalRequestException, NoLengthException {
        final var builder = Request.builder();
        final var lines = s.split("\r\n");
        if (lines.length <= 0) {
            throw new IllegalRequestException("no data");
        }
        final var splits = lines[0].split(" ");
        builder.method(Method.valueOf(splits[0]));
        final var pathAndQuery = splits[1];
        parsePathAndQuery(builder, pathAndQuery);
        var i = parseHeader(lines, builder);
        System.out.println("header parsed");
        i++;
        final var res = assertLength(i, lines, builder);
        System.out.println("length asserted");
        if (res != null) {
            return res;
        }
        int length;
        try {
            length = Integer.parseInt(builder.getHeader(CONTENT_LENGTH_HEADER));
        } catch (NumberFormatException e) {
            e.printStackTrace();
            throw new NoLengthException();
        }
        builder.body(bodyToString(lines, i, length));
        System.out.println("body built");
        return builder.build();
    }

    private static int parseHeader(String[] lines, Request.Builder builder) {
        var i = 1;
        var line = lines[1];
        while (line != null && line.length() > 0 && lines.length > i) {
            line = lines[i];
            final var parts = line.split(":");
            if (parts.length < 2) {
                continue;
            }
            final var name = parts[0].toLowerCase().trim();
            final var value = String.join(":", Arrays.asList(parts).subList(1, parts.length)).trim();
            if (UNIQUE_HEADERS.contains(name) && builder.getHeader(name) != null) { 
                continue;
            }
            builder.addHeader(name, value);
            i++;
        }
        return i;
    }

    private static String bodyToString(String[] lines, int index, int lengthInBytes) {
        final var bodyBytes = String.join("\n", Arrays.asList(lines).subList(index, lines.length)).getBytes();
        final var length = bodyBytes.length < lengthInBytes ? bodyBytes.length : lengthInBytes;
        final var bs = ByteBuffer.wrap(bodyBytes, 0, length).slice().array();
        return new String(bs);
    }

    private static Request assertLength(int i, String[] lines, Request.Builder builder) throws NoLengthException {
        if (i > lines.length || lines[i] == null || lines[i].length() == 0 || "0".equals(builder.getHeader(CONTENT_LENGTH_HEADER)) || builder.getHeader(CONTENT_LENGTH_HEADER) == null) {
            if (NO_BODY_METHODS.contains(builder.getMethod())) {
                return builder.build();
            }
            if (builder.getHeader(CONTENT_LENGTH_HEADER) == null && LENGTH_REQUIRED_METHODS.contains(builder.getMethod())) {
                throw new NoLengthException();
            }
        }
        return null;
    }

    private static void parsePathAndQuery(Request.Builder builder, String pathAndQuery) {
        final var splits = pathAndQuery.split("\\?|&");
        builder.path = splits[0];
        if (splits.length == 1) {
            return;
        }
        for (final var part : Arrays.asList(splits).subList(1, splits.length)) {
            final var parts = part.split("=");
            final var p0 = URLDecoder.decode(parts[0], UTF8);
            if (parts.length == 1 && part.charAt(0) == '=') {
                builder.addQueryParam("", p0);
            } else if (parts.length == 1) {
                builder.addQueryParam(p0, null);
            } else {
                final var p1 = URLDecoder.decode(parts[1], UTF8);
                builder.addQueryParam(p0, p1);
            }
        }
    }
}
