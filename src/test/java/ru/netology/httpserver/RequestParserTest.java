package ru.netology.httpserver;

import org.junit.jupiter.api.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RequestParserTest {
    @Test
    void parsesPathAndQueryParametersSeparately() throws Exception {
        String rawRequest = "GET /messages?last=10&tag=java&tag=http HTTP/1.1\r\n"
                + "Host: localhost\r\n\r\n";

        Request request = new RequestParser().parse(new BufferedInputStream(
                new ByteArrayInputStream(rawRequest.getBytes(StandardCharsets.UTF_8))));

        assertEquals("/messages", request.getPath());
        assertEquals("10", request.getQueryParam("last").orElseThrow());
        assertEquals(3, request.getQueryParams().size());
    }
}
