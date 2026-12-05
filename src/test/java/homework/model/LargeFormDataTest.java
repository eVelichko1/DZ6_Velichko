package homework.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Ожидаемые значения формы")
class LargeFormDataTest {

    @Test
    @DisplayName("маска пароля на странице результата совпадает с длиной пароля")
    void passwordMaskHasTheSameLength() {
        LargeFormData data = LargeFormData.forAccount("student@example.com", "abcd");
        assertEquals("abcd".length(), data.expectedSubmittedValues().get("password").length());
        assertEquals("****", data.expectedSubmittedValues().get("password"));
        assertEquals("student@example.com", data.expectedSubmittedValues().get("email"));
        assertEquals("English, German", data.expectedSubmittedValues().get("languages"));
        assertEquals("testing, automation", data.expectedSubmittedValues().get("interests"));
    }
}
