package homework.config;

/**
 * Логин, пароль и подтверждение пароля. Значения читаются из параметров запуска, в коде их нет.
 */
public record RunParameters(String login, String password, String passwordConfirmation) {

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
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не задан -D" + name
                            + ". Запуск: mvn test -Dbrowser=chrome -Dlogin=... -Dpassword=...");
        }
        return value;
    }

    private static String firstPresent(String... names) {
        for (String name : names) {
            String value = System.getProperty(name);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
