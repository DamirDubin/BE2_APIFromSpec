
package shopapi.service;

import org.springframework.stereotype.Service;

import shopapi.dao.AddressDao;
import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import shopapi.dao.ClientDao;
import shopapi.model.Client;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientDao clientDao;
    private final AddressDao addressDao;

    public ClientService(ClientDao clientDao, AddressDao addressDao) {
        this.clientDao = clientDao;
        this.addressDao = addressDao;
    }

    public List<Client> getAllClients(Integer limit, Integer offset)
            throws SQLException {
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException(
                    "Параметр limit должен быть больше нуля"
            );
        }

        if (offset != null && offset < 0) {
            throw new IllegalArgumentException(
                    "Параметр offset не может быть отрицательным"
            );
        }

        return clientDao.findAll(limit, offset);
    }

    public List<Client> searchClients(String name, String surname)
            throws SQLException {
        return clientDao.findByNameAndSurname(name, surname);
    }

    public Client createClient(
            String name,
            String surname,
            java.time.LocalDate birthday,
            String gender
    ) throws SQLException {
        return clientDao.create(name, surname, birthday, gender);
    }

    public boolean deleteClient(UUID id) throws SQLException {
        return clientDao.deleteById(id);
    }

    public Address updateClientAddress(UUID clientId, AddressRequest request)
            throws SQLException {
        return addressDao.createAndAssignToClient(clientId, request);
    }
}
