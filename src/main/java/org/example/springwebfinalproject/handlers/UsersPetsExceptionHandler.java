package org.example.springwebfinalproject.handlers;

import org.example.springwebfinalproject.Exceptions.PetNotFoundException;
import org.example.springwebfinalproject.Exceptions.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;


@ControllerAdvice
public class UsersPetsExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(UsersPetsExceptionHandler.class);

    @ExceptionHandler
    public ResponseEntity<ServerMessageError> handlerException(Exception ex) {
        log.error(ex.getMessage(), ex);

        var serverErrorDTO = new ServerMessageError(
                "Server Error",
                "Unexpected server error",
                LocalDateTime.now()
        );
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(serverErrorDTO);

    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ServerMessageError> handlerNotFoundException(UserNotFoundException ex) {
        log.error(ex.getMessage(), ex);
        var serverErrorDTO = new ServerMessageError(
                ex.getTitle(),
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(serverErrorDTO);
    }
    @ExceptionHandler(PetNotFoundException.class)
    public ResponseEntity<ServerMessageError> handlerNotFoundException(PetNotFoundException ex) {
        log.error(ex.getMessage(), ex);
        var serverErrorDTO = new ServerMessageError(
                ex.getTitle(),
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(serverErrorDTO);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ServerMessageError> handlerValidationException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);

        String detailedMessage = e.getBindingResult()
                .getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        var serverErrorDTO = new ServerMessageError(
                "Validation failed",
                detailedMessage,
                LocalDateTime.now());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(serverErrorDTO);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ServerMessageError> handleBadRequest(Exception ex) {
        log.error(ex.getMessage(), ex);
        ServerMessageError error = new ServerMessageError(
                "Invalid request format",
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
