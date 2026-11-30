package nts.cntt2.quanlychitieu.util;

/**
 * Kiểm tra dữ liệu form đăng nhập/đăng ký/quên mật khẩu.
 * Trả về mã lỗi theo từng trường để Activity ánh xạ sang chuỗi trong strings.xml.
 */
public final class AuthFormValidator {

    public enum FieldError {
        REQUIRED,
        INVALID_EMAIL,
        PASSWORD_TOO_SHORT,
        PASSWORD_MISMATCH
    }

    public static final class Result {
        public final String email;
        public final FieldError emailError;
        public final FieldError passwordError;
        public final FieldError confirmPasswordError;

        private Result(
                String email,
                FieldError emailError,
                FieldError passwordError,
                FieldError confirmPasswordError
        ) {
            this.email = email;
            this.emailError = emailError;
            this.passwordError = passwordError;
            this.confirmPasswordError = confirmPasswordError;
        }

        public boolean isValid() {
            return emailError == null
                    && passwordError == null
                    && confirmPasswordError == null;
        }
    }

    private AuthFormValidator() {
    }

    public static Result validateLogin(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        FieldError emailError = validateEmail(normalizedEmail);
        FieldError passwordError = isEmpty(password) ? FieldError.REQUIRED : null;

        return new Result(normalizedEmail, emailError, passwordError, null);
    }

    public static Result validateRegister(String email, String password, String confirmPassword) {
        String normalizedEmail = normalizeEmail(email);
        FieldError emailError = validateEmail(normalizedEmail);
        FieldError passwordError;
        if (isEmpty(password)) {
            passwordError = FieldError.REQUIRED;
        } else if (!ValidationUtils.isValidPassword(password)) {
            passwordError = FieldError.PASSWORD_TOO_SHORT;
        } else {
            passwordError = null;
        }

        FieldError confirmError;
        if (isEmpty(confirmPassword)) {
            confirmError = FieldError.REQUIRED;
        } else if (!confirmPassword.equals(password)) {
            confirmError = FieldError.PASSWORD_MISMATCH;
        } else {
            confirmError = null;
        }

        return new Result(normalizedEmail, emailError, passwordError, confirmError);
    }

    public static Result validateReset(String email) {
        String normalizedEmail = normalizeEmail(email);
        return new Result(normalizedEmail, validateEmail(normalizedEmail), null, null);
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim();
    }

    private static FieldError validateEmail(String email) {
        if (email.isEmpty()) {
            return FieldError.REQUIRED;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return FieldError.INVALID_EMAIL;
        }
        return null;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
