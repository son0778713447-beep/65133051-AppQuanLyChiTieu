package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationUtilsTest {

    @Test
    public void isValidEmail_acceptsCommonAddresses() {
        assertTrue(ValidationUtils.isValidEmail("son@example.com"));
        assertTrue(ValidationUtils.isValidEmail("son.0778+test@gmail.com"));
        assertTrue(ValidationUtils.isValidEmail("  son@example.com  "));
    }

    @Test
    public void isValidEmail_rejectsMalformedAddresses() {
        assertFalse(ValidationUtils.isValidEmail(null));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail("son"));
        assertFalse(ValidationUtils.isValidEmail("son@"));
        assertFalse(ValidationUtils.isValidEmail("son@example"));
        assertFalse(ValidationUtils.isValidEmail("son @example.com"));
    }

    @Test
    public void isValidPassword_requiresSixCharacters() {
        assertFalse(ValidationUtils.isValidPassword(null));
        assertFalse(ValidationUtils.isValidPassword("12345"));
        assertTrue(ValidationUtils.isValidPassword("123456"));
    }

    @Test
    public void isValidCategory_rejectsBlank() {
        assertFalse(ValidationUtils.isValidCategory(null));
        assertFalse(ValidationUtils.isValidCategory("   "));
        assertTrue(ValidationUtils.isValidCategory("Ăn uống"));
    }

    @Test
    public void normalizeNote_trimsAndHandlesNull() {
        assertEquals("", ValidationUtils.normalizeNote(null));
        assertEquals("ăn trưa", ValidationUtils.normalizeNote("  ăn trưa  "));
    }
}
