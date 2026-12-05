package homework.tests;

import homework.validation.PasswordConfirmation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Совпадение пароля и подтверждения")
class PasswordConfirmationTest {

    @Test
    @DisplayName("совпадающие значения проходят проверку")
    void matchingValuesPass() {
        assertDoesNotThrow(() -> PasswordConfirmation.requireMatch("left-side", "left-side"));
    }

    @Test
    @DisplayName("разные значения останавливают отправку")
    void differentValuesFail() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordConfirmation.requireMatch("left-side", "right-side"));
    }

    @Test
    @DisplayName("пустое значение не считается паролем")
    void blankValueFails() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordConfirmation.requireMatch("   ", "   "));
        assertThrows(IllegalArgumentException.class,
                () -> PasswordConfirmation.requireMatch(null, "left-side"));
    }
}
