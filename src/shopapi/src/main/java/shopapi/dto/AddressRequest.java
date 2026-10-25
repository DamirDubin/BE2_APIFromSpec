package shopapi.dto;

public record AddressRequest(
        String country,
        String city,
        String street
) {
}