package shopapi.dto;

import java.time.LocalDate;

public record CreateClientRequest(
        String name,
        String surname,
        LocalDate birthday,
        String gender
) {
}