package homework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Логин и пароль приходят только параметрами запуска и в репозитории не хранятся.
 * Системные свойства: {@code login}, {@code password}, {@code passwordConfirm}
 * (также {@code confirmPassword} и {@code passwordConfirmation}).
 */
public record RunParameters(String login, String password, String passwordConfirmation) {

    private static final Logger log = LoggerFactory.getLogger(RunParameters.class);

    public static RunParameters fromSystemProperties() {
        String login = required("login");
        String password = required("password");
        String confirmation = firstPresent("passwordConfirm", "confirmPassword", "passwordConfirmation");
        if (confirmation == null) {
            confirmation = password;
        }
        return new RunParameters(login, password, confirmation);
    }

    private static String required(String name) {
        String value = nonBlank(System.getProperty(name));
        if (value == null) {
            throw new IllegalStateException(
                    "Не задан -D" + name
                            + ". Запуск: mvn test -Dbrowser=chrome -Dlogin=... -Dpassword=...");
        }
        log.info("Параметр {} передан при запуске", name);
        return value;
    }

    private static String firstPresent(String... names) {
        for (String name : names) {
            String value = nonBlank(System.getProperty(name));
            if (value != null) {
                log.info("Параметр {} передан при запуске", name);
                return value;
            }
        }
        return null;
    }

    private static String nonBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
