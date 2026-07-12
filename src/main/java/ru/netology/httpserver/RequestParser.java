package ru.netology.httpserver;

import org.apache.commons.fileupload.FileUploadException;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

class RequestParser {
    private static final int HEADER_LIMIT = 4_096;
    private static final byte[] HEADER_DELIMITER = {'\r', '\n', '\r', '\n'};

    Request parse(BufferedInputStream inputStream) throws IOException, BadRequestException {
        byte[] headerBytes = readHeaders(inputStream);
        if (headerBytes == null) {
            throw new BadRequestException("Request headers are too large or malformed");
        }

        String headerBlock = new String(headerBytes, StandardCharsets.ISO_8859_1);

        String[] lines = headerBlock.split("\\r\\n");
        if (lines.length == 0) {
            throw new BadRequestException("Request line is missing");
        }

        String[] requestLine = lines[0].split(" ");
        if (requestLine.length != 3 || !requestLine[1].startsWith("/")) {
            throw new BadRequestException("Request line is malformed");
        }

        Map<String, String> headers = parseHeaders(Arrays.copyOfRange(lines, 1, lines.length));
        byte[] body = inputStream.readNBytes(contentLength(headers));
        try {
            return new Request(requestLine[0], requestLine[1], headers, body);
        } catch (FileUploadException e) {
            throw new BadRequestException("Multipart body is malformed");
        }
    }

    private byte[] readHeaders(BufferedInputStream inputStream) throws IOException {
        ByteArrayOutputStream headers = new ByteArrayOutputStream();
        while (headers.size() < HEADER_LIMIT) {
            int nextByte = inputStream.read();
            if (nextByte == -1) {
                return null;
            }
            headers.write(nextByte);
            byte[] bytes = headers.toByteArray();
            if (endsWith(bytes, HEADER_DELIMITER)) {
                return Arrays.copyOf(bytes, bytes.length - HEADER_DELIMITER.length);
            }
        }
        return null;
    }

    private Map<String, String> parseHeaders(String[] headerLines) throws BadRequestException {
        Map<String, String> headers = new LinkedHashMap<>();
        for (String line : headerLines) {
            int separator = line.indexOf(':');
            if (separator <= 0) {
                throw new BadRequestException("Header is malformed");
            }
            String name = line.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(separator + 1).trim();
            headers.putIfAbsent(name, value);
        }
        return headers;
    }

    private int contentLength(Map<String, String> headers) throws BadRequestException {
        String value = headers.get("content-length");
        if (value == null) {
            return 0;
        }
        try {
            int length = Integer.parseInt(value);
            if (length < 0) {
                throw new BadRequestException("Content-Length must not be negative");
            }
            return length;
        } catch (NumberFormatException e) {
            throw new BadRequestException("Content-Length is malformed");
        }
    }

    private boolean endsWith(byte[] source, byte[] target) {
        if (source.length < target.length) {
            return false;
        }
        for (int i = 0; i < target.length; i++) {
            if (source[source.length - target.length + i] != target[i]) {
                return false;
            }
        }
        return true;
    }
}
