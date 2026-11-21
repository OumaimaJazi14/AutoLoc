package tn.esprit.autoloc.exception;

/** Opération refusée car elle est ambiguë ou la ressource est encore liée à une autre (traduite en 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
