
package shopapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record CreateClientRequest(
        @NotBlank(message = "Имя не должно быть пустым")
        String name,

        @NotBlank(message = "Фамилия не должна быть пустой")
        String surname,

        @NotNull(message = "Дата рождения обязательна")
        @PastOrPresent(message = "Дата рождения не может быть в будущем")
        LocalDate birthday,

        @NotBlank(message = "Поле gender не должно быть пустым")
        String gender
) {}
