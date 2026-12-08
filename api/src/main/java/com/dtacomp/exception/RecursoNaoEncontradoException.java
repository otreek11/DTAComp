package com.dtacomp.exception;

/** Recurso inexistente: o GlobalExceptionHandler responde 404. */
public class RecursoNaoEncontradoException extends IllegalArgumentException {

    public RecursoNaoEncontradoException(String message) {
        super(message);
    }

    public RecursoNaoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}
