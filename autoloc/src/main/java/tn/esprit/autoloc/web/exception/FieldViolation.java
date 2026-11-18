package tn.esprit.autoloc.web.exception;

/** Une erreur de validation sur un champ du corps de la requête. */
public record FieldViolation(String field, String message) {
}
