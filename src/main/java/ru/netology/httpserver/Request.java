package ru.netology.httpserver;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, String> headers;
    private final byte[] body;
    private final List<NameValuePair> queryParams;
    private final List<NameValuePair> postParams;

    Request(String method, String requestTarget, Map<String, String> headers, byte[] body) {
        this.method = method;
        int queryStart = requestTarget.indexOf('?');
        this.path = queryStart == -1 ? requestTarget : requestTarget.substring(0, queryStart);
        this.headers = Map.copyOf(headers);
        this.body = body.clone();
        this.queryParams = queryStart == -1
                ? List.of()
                : List.copyOf(URLEncodedUtils.parse(requestTarget.substring(queryStart + 1), StandardCharsets.UTF_8));
        this.postParams = isFormUrlEncoded()
                ? List.copyOf(URLEncodedUtils.parse(new String(this.body, StandardCharsets.UTF_8), StandardCharsets.UTF_8))
                : List.of();
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Optional<String> getHeader(String name) {
        return Optional.ofNullable(headers.get(name.toLowerCase(Locale.ROOT)));
    }

    public InputStream getBody() {
        return new ByteArrayInputStream(body);
    }

    public List<NameValuePair> getQueryParams() {
        return queryParams;
    }

    public Optional<String> getQueryParam(String name) {
        return queryParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .findFirst();
    }

    public List<NameValuePair> getPostParams() {
        return postParams;
    }

    public Optional<String> getPostParam(String name) {
        return postParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .findFirst();
    }

    private boolean isFormUrlEncoded() {
        return getHeader("content-type")
                .map(value -> value.split(";", 2)[0].trim())
                .filter("application/x-www-form-urlencoded"::equalsIgnoreCase)
                .isPresent();
    }
}
