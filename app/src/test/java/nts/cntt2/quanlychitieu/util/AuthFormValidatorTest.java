package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AuthFormValidatorTest {

    @Test
    public void validateLogin_acceptsValidCredentials() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateLogin("son@example.com", "123456");

        assertTrue(result.isValid());
        assertNull(result.emailError);
        assertNull(result.passwordError);
    }

    @Test
    public void validateLogin_requiresEmail() {
        AuthFormValidator.Result result = AuthFormValidator.validateLogin("   ", "123456");

        assertFalse(result.isValid());
        assertEquals(AuthFormValidator.FieldError.REQUIRED, result.emailError);
    }

    @Test
    public void validateLogin_rejectsMalformedEmail() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateLogin("son@example", "123456");

        assertEquals(AuthFormValidator.FieldError.INVALID_EMAIL, result.emailError);
    }

    @Test
    public void validateLogin_requiresPassword() {
        AuthFormValidator.Result result = AuthFormValidator.validateLogin("son@example.com", "");

        assertEquals(AuthFormValidator.FieldError.REQUIRED, result.passwordError);
    }

    @Test
    public void validateRegister_acceptsValidInput() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateRegister("son@example.com", "123456", "123456");

        assertTrue(result.isValid());
    }

    @Test
    public void validateRegister_rejectsShortPassword() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateRegister("son@example.com", "12345", "12345");

        assertEquals(AuthFormValidator.FieldError.PASSWORD_TOO_SHORT, result.passwordError);
    }

    @Test
    public void validateRegister_requiresConfirmation() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateRegister("son@example.com", "123456", "");

        assertEquals(AuthFormValidator.FieldError.REQUIRED, result.confirmPasswordError);
    }

    @Test
    public void validateRegister_rejectsMismatch() {
        AuthFormValidator.Result result =
                AuthFormValidator.validateRegister("son@example.com", "123456", "654321");

        assertEquals(
                AuthFormValidator.FieldError.PASSWORD_MISMATCH,
                result.confirmPasswordError
        );
    }

    @Test
    public void validateReset_requiresValidEmail() {
        assertEquals(
                AuthFormValidator.FieldError.REQUIRED,
                AuthFormValidator.validateReset(" ").emailError
        );
        assertEquals(
                AuthFormValidator.FieldError.INVALID_EMAIL,
                AuthFormValidator.validateReset("son").emailError
        );
        assertTrue(AuthFormValidator.validateReset("son@example.com").isValid());
    }
}
