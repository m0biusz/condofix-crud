package br.edu.unoesc.condofix.api;

import br.edu.unoesc.condofix.service.BadRequestException;
import br.edu.unoesc.condofix.service.ConflictException;
import br.edu.unoesc.condofix.service.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    ProblemDetail badRequest(BadRequestException e) {
        return problem(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    ProblemDetail conflict(ConflictException e) {
        return problem(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(PropertyReferenceException.class)
    ProblemDetail invalidSort(PropertyReferenceException e) {
        return problem(HttpStatus.BAD_REQUEST,
            "Campo de ordenação inválido: " + e.getPropertyName() + ". Exemplo: sort=id,asc");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integrity(DataIntegrityViolationException ignored) {
        return problem(HttpStatus.CONFLICT, "Registro duplicado ou vinculado a outros dados");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail malformed(HttpMessageNotReadableException ignored) {
        return problem(HttpStatus.BAD_REQUEST, "JSON inválido ou valor de enum não reconhecido");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException e) {
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Campos inválidos");
        detail.setProperty("campos", e.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .distinct().toList());
        return detail;
    }

    private ProblemDetail problem(HttpStatus status, String message) {
        ProblemDetail result = ProblemDetail.forStatusAndDetail(status, message);
        result.setTitle(status.getReasonPhrase());
        return result;
    }
}
