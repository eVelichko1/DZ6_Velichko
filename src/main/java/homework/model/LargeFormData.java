package homework.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Данные большой формы. Логин и пароль приходят снаружи, остальные поля — сценарий проверки.
 */
public record LargeFormData(
        String firstName,
        String lastName,
        String email,
        String password,
        String nickname,
        String birthday,
        int age,
        String country,
        List<String> languages,
        String bio,
        String contact,
        List<String> interests,
        int experience,
        String color,
        boolean acceptTerms
) {

    public static LargeFormData forAccount(String email, String password) {
        return new LargeFormData(
                "Maria",
                "Sokolova",
                email,
                password,
                "masha",
                "1996-03-21",
                29,
                "de",
                List.of("English", "German"),
                "Automation engineer. Page Object homework.",
                "phone",
                List.of("testing", "automation"),
                7,
                "#3366ff",
                true);
    }

    /**
     * Значения, которые страница результата должна показать после отправки.
     * Пароль на странице заменяется маской из звёздочек той же длины.
     */
    public Map<String, String> expectedSubmittedValues() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("first_name", firstName);
        expected.put("last_name", lastName);
        expected.put("email", email);
        expected.put("password", "*".repeat(password.length()));
        expected.put("nickname", nickname);
        expected.put("birthday", birthday);
        expected.put("age", Integer.toString(age));
        expected.put("country", country);
        expected.put("languages", String.join(", ", languages));
        expected.put("bio", bio);
        expected.put("contact", contact);
        expected.put("interests", String.join(", ", interests));
        expected.put("experience", Integer.toString(experience));
        expected.put("color", color);
        expected.put("terms", acceptTerms ? "accepted" : "");
        expected.put("form_id", "large-form");
        return expected;
    }
}
