
package shopapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import shopapi.dto.CreateSupplierRequest;
import shopapi.dto.SupplierResponse;
import shopapi.dto.AddressRequest;
import shopapi.service.SupplierService;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/suppliers")
@Tag(name = "Suppliers", description = "Управление поставщиками")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    @Operation(
            summary = "Получить всех поставщиков",
            description = "Возвращает список всех поставщиков"
    )
    @ApiResponse(responseCode = "200", description = "Список поставщиков получен")
    public List<SupplierResponse> findAll() throws SQLException {
        return supplierService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить поставщика по ID",
            description = "Возвращает данные конкретного поставщика"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Поставщик найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный UUID"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден")
    })
    public SupplierResponse findById(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id
    ) throws SQLException {
        return supplierService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Добавить поставщика",
            description = "Создаёт поставщика с указанием существующего адреса"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Поставщик создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные")
    })
    public SupplierResponse create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные нового поставщика",
                    required = true
            )
            @Valid @org.springframework.web.bind.annotation.RequestBody
            CreateSupplierRequest request
    ) throws SQLException {
        return supplierService.create(request);
    }

    @PatchMapping("/{id}/address")
    @Operation(
            summary = "Изменить адрес поставщика",
            description = "Устанавливает новый ID существующего адреса"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Адрес поставщика изменён"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден")
    })
    public SupplierResponse updateAddress(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Новый адрес поставщика",
                    required = true
            )
            @Valid
            @org.springframework.web.bind.annotation.RequestBody
            AddressRequest request
    ) throws SQLException {
        return supplierService.updateAddress(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Удалить поставщика",
            description = "Удаляет поставщика по UUID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Поставщик удалён"),
            @ApiResponse(responseCode = "400", description = "Некорректный UUID"),
            @ApiResponse(responseCode = "404", description = "Поставщик не найден")
    })
    public void deleteById(
            @Parameter(description = "UUID поставщика", required = true)
            @PathVariable UUID id
    ) throws SQLException {
        supplierService.deleteById(id);
    }
}
