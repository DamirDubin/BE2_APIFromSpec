package shopapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import shopapi.dao.AddressDao;
import shopapi.dao.ClientDao;
import shopapi.dto.AddressRequest;
import shopapi.dto.CreateClientRequest;
import shopapi.model.Client;
import shopapi.model.Address;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientDao clientDao;
    private final AddressDao addressDao;

    public ClientController(
            ClientDao clientDao,
            AddressDao addressDao
    ) {
        this.clientDao = clientDao;
        this.addressDao = addressDao;
    }

    @GetMapping
    public List<Client> getAllClients(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer offset
    ) throws SQLException {

        if (limit != null && limit <= 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "limit должен быть больше 0"
            );
        }

        if (offset != null && offset < 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "offset не может быть отрицательным"
            );
        }

        return clientDao.findAll(limit, offset);
    }

    @PostMapping
    public ResponseEntity<Client> createClient(
            @Valid @RequestBody CreateClientRequest request
    ) throws SQLException {
        Client client = clientDao.create(
                request.name(),
                request.surname(),
                request.birthday(),
                request.gender()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(client);
    }

    @GetMapping("/search")
    public List<Client> findClients(
            @RequestParam String name,
            @RequestParam String surname
    ) throws SQLException {

        return clientDao.findByNameAndSurname(name, surname);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable UUID id)
            throws SQLException {

        boolean deleted = clientDao.deleteById(id);

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Клиент с ID " + id + " не найден"
            );
        }

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<Address> updateClientAddress(
            @PathVariable UUID id,
            @Valid @RequestBody AddressRequest request
    ) throws SQLException {

//        // Сначала проверяем, существует ли клиент.
//        if (clientDao.findAll(null, null).stream()
//                .noneMatch(client -> client.getId().equals(id))) {
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND,
//                    "Клиент не найден"
//            );
//        }
//
//        Address address = addressDao.createAndAssignToClient(request);
//
//        // Связываем его с клиентом.
//        clientDao.updateAddressId(id, address.id());
//
//        return ResponseEntity.ok(address);
        try {
            Address address =
                    addressDao.createAndAssignToClient(id, request);

            return ResponseEntity.ok(address);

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