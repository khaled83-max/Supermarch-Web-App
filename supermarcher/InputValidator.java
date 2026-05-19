public class InputValidator {

    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;

        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
    }

    private static final int MIN_USERNAME_LENGTH = 2;
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MAX_PASSWORD_LENGTH = 100;

    public static ValidationResult validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return new ValidationResult(false, "Le nom d'utilisateur ne peut pas être vide.");
        }
        String trimmed = username.trim();
        if (trimmed.length() < MIN_USERNAME_LENGTH) {
            return new ValidationResult(false,
                "Le nom d'utilisateur doit contenir au moins " + MIN_USERNAME_LENGTH + " caractères.");
        }
        if (trimmed.length() > MAX_USERNAME_LENGTH) {
            return new ValidationResult(false,
                "Le nom d'utilisateur ne peut pas dépasser " + MAX_USERNAME_LENGTH + " caractères.");
        }
        if (!trimmed.matches("[a-zA-Z0-9_\\-]+")) {
            return new ValidationResult(false,
                "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, tirets et underscores.");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return new ValidationResult(false, "Le mot de passe ne peut pas être vide.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return new ValidationResult(false,
                "Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caractères.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return new ValidationResult(false,
                "Le mot de passe ne peut pas dépasser " + MAX_PASSWORD_LENGTH + " caractères.");
        }
        return new ValidationResult(true, null);
    }

    public static ValidationResult validateMenuChoice(int choice, int min, int max) {
        if (choice < min || choice > max) {
            return new ValidationResult(false,
                "Choix invalide. Veuillez choisir entre " + min + " et " + max + ".");
        }
        return new ValidationResult(true, null);
    }
}
