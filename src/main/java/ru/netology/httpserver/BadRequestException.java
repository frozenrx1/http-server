package ru.netology.httpserver;

class BadRequestException extends Exception {
    BadRequestException(String message) {
        super(message);
    }
}
