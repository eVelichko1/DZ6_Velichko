package homework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Логин и пароль не записаны в Java-коде. Сначала читаются параметры запуска,
 * затем файл {@code credentials.properties} на classpath: его подхватывает
 * и Maven, и кнопка Run в IDE.
 * Системные свойства: {@code login}, {@code password}, {@code passwordConfirm}
 * (также {@code confirmPassword} и {@code passwordConfirmation}).
 * Переменные окружения: {@code LOGIN}, {@code PASSWORD}, {@code PASSWORD_CONFIRM}.
 */
public record RunParameters(String login, String password, String passwordConfirmation) {

    private static final Logger log = LoggerFactory.getLogger(RunParameters.class);
    private static final String FILE = "credentials.properties";
    private static final Properties FILE_VALUES = loadFile();

    public static RunParameters fromSystemProperties() {
        String login = required("login", "LOGIN");
        String password = required("password", "PASSWORD");
        String confirmation = firstPresent(
                new String[] {"passwordConfirm", "confirmPassword", "passwordConfirmation"},
                new String[] {"PASSWORD_CONFIRM"});
        if (confirmation == null) {
            confirmation = password;
        }
        return new RunParameters(login, password, confirmation);
    }

    private static String required(String property, String environment) {
        String value = resolve(property, environment);
        if (value == null) {
            throw new IllegalStateException(
                    "Не задан параметр " + property
                            + ". Укажите его при запуске или в src/test/resources/" + FILE
                            + ". Запуск: mvn test -Dbrowser=chrome -Dlogin=... -Dpassword=...");
        }
        return value;
    }

    private static String resolve(String property, String environment) {
        String value = nonBlank(System.getProperty(property));
        if (value != null) {
            log.info("Параметр {} передан при запуске", property);
            return value;
        }
        if (environment != null) {
            value = nonBlank(System.getenv(environment));
            if (value != null) {
                log.info("Параметр {} передан переменной окружения {}", property, environment);
                return value;
            }
        }
        value = nonBlank(FILE_VALUES.getProperty(property));
        if (value != null) {
            log.info("Параметр {} прочитан из {}", property, FILE);
        }
        return value;
    }

    private static String firstPresent(String[] properties, String[] environments) {
        for (String property : properties) {
            String value = nonBlank(System.getProperty(property));
            if (value != null) {
                log.info("Параметр {} передан при запуске", property);
                return value;
            }
        }
        for (String environment : environments) {
            String value = nonBlank(System.getenv(environment));
            if (value != null) {
                log.info("Подтверждение пароля передано переменной окружения {}", environment);
                return value;
            }
        }
        for (String property : properties) {
            String value = nonBlank(FILE_VALUES.getProperty(property));
            if (value != null) {
                log.info("Параметр {} прочитан из {}", property, FILE);
                return value;
            }
        }
        return null;
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        InputStream input = RunParameters.class.getClassLoader().getResourceAsStream(FILE);
        if (input == null) {
            return properties;
        }
        try (InputStream stream = input;
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать " + FILE, exception);
        }
        return properties;
    }

    private static String nonBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
