package ru.netology.httpserver;

import org.junit.jupiter.api.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RequestFormTest {
    @Test
    void parsesUrlEncodedFormParameters() throws Exception {
        String body = "name=Ivan+Petrov&tag=java&tag=http";
        String rawRequest = "POST /messages HTTP/1.1\r\n"
                + "Content-Type: application/x-www-form-urlencoded\r\n"
                + "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n\r\n"
                + body;

        Request request = new RequestParser().parse(new BufferedInputStream(
                new ByteArrayInputStream(rawRequest.getBytes(StandardCharsets.UTF_8))));

        assertEquals("Ivan Petrov", request.getPostParam("name").orElseThrow());
        assertEquals(3, request.getPostParams().size());
    }
}
