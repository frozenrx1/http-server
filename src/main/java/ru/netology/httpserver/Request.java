package ru.netology.httpserver;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUpload;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.RequestContext;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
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
    private final List<Part> parts;

    Request(String method, String requestTarget, Map<String, String> headers, byte[] body) throws FileUploadException {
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
        this.parts = isMultipart()
                ? parseParts()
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

    public List<Part> getParts() {
        return parts;
    }

    public Optional<Part> getPart(String name) {
        return parts.stream()
                .filter(part -> part.getName().equals(name))
                .findFirst();
    }

    private boolean isFormUrlEncoded() {
        return getMediaType()
                .filter("application/x-www-form-urlencoded"::equalsIgnoreCase)
                .isPresent();
    }

    private boolean isMultipart() {
        return getMediaType()
                .filter("multipart/form-data"::equalsIgnoreCase)
                .isPresent();
    }

    private Optional<String> getMediaType() {
        return getHeader("content-type")
                .map(value -> value.split(";", 2)[0].trim());
    }

    private List<Part> parseParts() throws FileUploadException {
        FileUpload fileUpload = new FileUpload(new DiskFileItemFactory());
        RequestContext requestContext = new RequestContext() {
            @Override
            public String getCharacterEncoding() {
                return StandardCharsets.UTF_8.name();
            }

            @Override
            public String getContentType() {
                return getHeader("content-type").orElse("");
            }

            @Override
            public int getContentLength() {
                return body.length;
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new ByteArrayInputStream(body);
            }
        };

        List<Part> parsedParts = new java.util.ArrayList<>();
        for (FileItem item : fileUpload.parseRequest(requestContext)) {
            parsedParts.add(new Part(
                    item.getFieldName(),
                    item.getName(),
                    item.getContentType(),
                    !item.isFormField(),
                    item.get()
            ));
        }
        return List.copyOf(parsedParts);
    }
}
