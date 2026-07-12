package ru.netology.httpserver;

import org.junit.jupiter.api.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestMultipartTest {
    @Test
    void parsesFormFieldsAndFiles() throws Exception {
        String boundary = "----NetologyBoundary";
        String body = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"description\"\r\n\r\n"
                + "Homework\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"note.txt\"\r\n"
                + "Content-Type: text/plain\r\n\r\n"
                + "File content\r\n"
                + "--" + boundary + "--\r\n";
        String rawRequest = "POST /messages HTTP/1.1\r\n"
                + "Content-Type: multipart/form-data; boundary=" + boundary + "\r\n"
                + "Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length + "\r\n\r\n"
                + body;

        Request request = new RequestParser().parse(new BufferedInputStream(
                new ByteArrayInputStream(rawRequest.getBytes(StandardCharsets.UTF_8))));

        Part description = request.getPart("description").orElseThrow();
        Part file = request.getPart("file").orElseThrow();
        assertFalse(description.isFile());
        assertEquals("Homework", description.getString());
        assertTrue(file.isFile());
        assertEquals("note.txt", file.getFileName());
        assertEquals("File content", file.getString());
    }
}
