package shopapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import shopapi.dto.AddressRequest;
import shopapi.dto.AddressResponse;
import shopapi.dto.CreateClientRequest;
import shopapi.dto.ClientResponse;

import shopapi.mapper.AddressMapper;
import shopapi.mapper.ClientMapper;
import shopapi.model.Client;
import shopapi.model.Address;
import shopapi.service.ClientService;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/clients")
public class ClientController {

    private final ClientService clientService;
    private final ClientMapper clientMapper;
    private final AddressMapper addressMapper;

    public ClientController(
            ClientService clientService,
            ClientMapper clientMapper,
            AddressMapper addressMapper
    ) {
        this.clientService = clientService;
        this.clientMapper = clientMapper;
        this.addressMapper = addressMapper;
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer offset
    ) throws SQLException {

        List<Client> clients = clientService.getAllClients(limit, offset);

        List<ClientResponse> response = clients.stream()
                .map(clientMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ClientResponse> createClient(
            @Valid @RequestBody CreateClientRequest request
    ) throws SQLException {
        Client client = clientService.createClient(
                request.name(),
                request.surname(),
                request.birthday(),
                request.gender()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientMapper.toResponse(client));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClientResponse>> findClients(
            @RequestParam String name,
            @RequestParam String surname
    ) throws SQLException {
        List<Client> clients =
                clientService.searchClients(name, surname);

        List<ClientResponse> response = clients.stream()
                .map(clientMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable UUID id)
            throws SQLException {

        boolean deleted = clientService.deleteClient(id);

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Клиент с ID " + id + " не найден"
            );
        }

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<AddressResponse> updateClientAddress(
            @PathVariable UUID id,
            @Valid @RequestBody AddressRequest request
    ) throws SQLException {
        try {
            Address address =
                    clientService.updateClientAddress(id, request);

            return ResponseEntity.ok(addressMapper.toResponse(address));

        } catch (SQLException exception) {
            if (exception.getMessage() != null
                    && exception.getMessage().startsWith(
                    "Клиент не найден:")) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент не найден"
                );
            }

            throw exception;
        }
    }
}