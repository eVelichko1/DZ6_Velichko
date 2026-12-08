package homework.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Параметры запуска")
class RunParametersTest {

    @Test
    @DisplayName("логин, пароль и подтверждение читаются из system properties")
    void readsLoginAndPasswordFromSystemProperties() {
        withProperties(() -> {
            RunParameters params = RunParameters.fromSystemProperties();
            assertEquals("student@example.com", params.login());
            assertEquals("sample-pass", params.password());
            assertEquals("sample-pass", params.passwordConfirmation());
        });
    }

    @Test
    @DisplayName("подтверждение можно передать под другим именем параметра")
    void acceptsConfirmPasswordAlias() {
        String previousLogin = System.getProperty("login");
        String previousPassword = System.getProperty("password");
        String previousConfirm = System.getProperty("passwordConfirm");
        String previousAlias = System.getProperty("confirmPassword");
        try {
            System.setProperty("login", "student@example.com");
            System.setProperty("password", "sample-pass");
            System.clearProperty("passwordConfirm");
            System.setProperty("confirmPassword", "sample-pass");
            assertEquals("sample-pass", RunParameters.fromSystemProperties().passwordConfirmation());
        } finally {
            restore("login", previousLogin);
            restore("password", previousPassword);
            restore("passwordConfirm", previousConfirm);
            restore("confirmPassword", previousAlias);
        }
    }

    @Test
    @DisplayName("без отдельного подтверждения для сверки берётся пароль")
    void confirmationDefaultsToPassword() {
        String previousLogin = System.getProperty("login");
        String previousPassword = System.getProperty("password");
        String previousConfirm = System.getProperty("passwordConfirm");
        String previousAlias = System.getProperty("confirmPassword");
        String previousLong = System.getProperty("passwordConfirmation");
        try {
            System.setProperty("login", "student@example.com");
            System.setProperty("password", "sample-pass");
            System.clearProperty("passwordConfirm");
            System.clearProperty("confirmPassword");
            System.clearProperty("passwordConfirmation");
            assertEquals("sample-pass", RunParameters.fromSystemProperties().passwordConfirmation());
        } finally {
            restore("login", previousLogin);
            restore("password", previousPassword);
            restore("passwordConfirm", previousConfirm);
            restore("confirmPassword", previousAlias);
            restore("passwordConfirmation", previousLong);
        }
    }

    @Test
    @DisplayName("без логина чтение параметров останавливается")
    void missingLoginFails() {
        String previousLogin = System.getProperty("login");
        try {
            System.clearProperty("login");
            assertThrows(IllegalStateException.class, RunParameters::fromSystemProperties);
        } finally {
            restore("login", previousLogin);
        }
    }

    private static void withProperties(Runnable action) {
        String previousLogin = System.getProperty("login");
        String previousPassword = System.getProperty("password");
        String previousConfirm = System.getProperty("passwordConfirm");
        try {
            System.setProperty("login", "student@example.com");
            System.setProperty("password", "sample-pass");
            System.setProperty("passwordConfirm", "sample-pass");
            action.run();
        } finally {
            restore("login", previousLogin);
            restore("password", previousPassword);
            restore("passwordConfirm", previousConfirm);
        }
    }

    private static void restore(String key, String previous) {
        if (previous == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previous);
        }
    }
}
