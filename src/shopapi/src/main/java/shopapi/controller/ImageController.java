
package shopapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import shopapi.service.ImageService;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/images")
@Validated
@Tag(name = "Images", description = "Управление изображениями товаров")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    public record CreateImageRequest(
            @NotNull(message = "Массив байтов изображения обязателен")
            byte[] image,

            @NotNull(message = "ID товара обязателен")
            UUID productId
    ) {}

    public record UpdateImageRequest(
            @NotNull(message = "Новое изображение обязательно")
            byte[] image
    ) {}

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Добавить изображение и связать его с товаром",
            description = "Принимает массив байтов изображения в Base64 "
                    + "и ID существующего товара. Возвращает ID созданного изображения."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Изображение успешно создано",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(
                                    name = "Успешное создание",
                                    value = "{\"id\":\"88047946-8421-4b50-bcc7-07da301428fe\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Пустое изображение, отсутствует обязательное поле "
                            + "или некорректный формат данных"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар не найден"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Map<String, UUID>> create(
            @jakarta.validation.Valid @RequestBody CreateImageRequest request
    ) throws SQLException {

        if (request.image() == null || request.image().length == 0) {
            throw new IllegalArgumentException(
                    "Изображение не должно быть пустым"
            );
        }

        UUID imageId = imageService.create(
                request.image(),
                request.productId()
        );

        var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(imageId)
                .toUri();

        return ResponseEntity.created(location)
                .body(Map.of("id", imageId));
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Изменить изображение по ID",
            description = "Заменяет байты существующего изображения новыми."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение успешно обновлено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Изображение пустое или ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @jakarta.validation.Valid @RequestBody UpdateImageRequest request
    ) throws SQLException {

        if (request.image() == null || request.image().length == 0) {
            throw new IllegalArgumentException(
                    "Новое изображение не должно быть пустым"
            );
        }

        imageService.update(id, request.image());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить изображение по ID",
            description = "Удаляет изображение и отвязывает его от товара."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Изображение успешно удалено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id)
            throws SQLException {

        imageService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
    )
    @Operation(
            summary = "Скачать изображение по ID",
            description = "Возвращает байты изображения как application/octet-stream "
                    + "и устанавливает Content-Disposition: attachment для скачивания."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение успешно получено",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(
                                    type = "string",
                                    format = "binary"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Изображение не найдено"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<byte[]> getById(@PathVariable UUID id)
            throws SQLException {

        return imageResponse(
                imageService.findById(id),
                "image-" + id + ".bin"
        );
    }

    @GetMapping(
            value = "/product/{productId}",
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
    )
    @Operation(
            summary = "Скачать изображение товара по ID товара",
            description = "Возвращает бинарные данные изображения, связанного с товаром."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Изображение товара успешно получено",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(
                                    type = "string",
                                    format = "binary"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID товара имеет некорректный формат"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар или его изображение не найдены"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            )
    })
    public ResponseEntity<byte[]> getByProductId(
            @PathVariable UUID productId
    ) throws SQLException {

        return imageResponse(
                imageService.findByProductId(productId),
                "product-" + productId + "-image.bin"
        );
    }

    private ResponseEntity<byte[]> imageResponse(
            byte[] image,
            String filename
    ) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\""
                )
                .body(image);
    }
}
