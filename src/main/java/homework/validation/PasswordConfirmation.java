package homework.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Проверяет, что пароль и его подтверждение совпадают, до отправки формы.
 * Значения пароля в лог не попадают.
 */
public final class PasswordConfirmation {

    private static final Logger log = LoggerFactory.getLogger(PasswordConfirmation.class);

    private PasswordConfirmation() {
    }

    public static void requireMatch(String password, String confirmation) {
        log.info("Проверка совпадения пароля и подтверждения");
        if (password == null || password.isBlank() || confirmation == null || confirmation.isBlank()) {
            log.info("Пароль или подтверждение пустые, форма не отправляется");
            throw new IllegalArgumentException(
                    "Пароль и подтверждение должны быть заданы. Передайте -Dpassword и -DpasswordConfirm.");
        }
        if (!password.equals(confirmation)) {
            log.info("Пароль и подтверждение не совпадают, форма не отправляется");
            throw new IllegalArgumentException("Пароль и подтверждение не совпадают. Форма не отправляется.");
        }
        log.info("Пароль и подтверждение совпадают");
    }
}
