package shopapi.dao;

import org.springframework.stereotype.Repository;
import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Repository
public class AddressDao {

    private final DataSource dataSource;

    public AddressDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Address createAndAssignToClient(
            UUID clientId,
            AddressRequest request
    ) throws SQLException {

        String insertSql = """
                INSERT INTO address (country, city, street)
                VALUES (?, ?, ?)
                RETURNING id, country, city, street
                """;

        String updateSql = """
                UPDATE client
                SET address_id = ?
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Address address;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql)) {

                    statement.setString(1, request.country());
                    statement.setString(2, request.city());
                    statement.setString(3, request.street());

                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Не удалось создать адрес");
                        }

                        address = new Address(
                                resultSet.getObject("id", UUID.class),
                                resultSet.getString("country"),
                                resultSet.getString("city"),
                                resultSet.getString("street")
                        );
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setObject(1, address.id());
                    statement.setObject(2, clientId);

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated == 0) {
                        throw new SQLException(
                                "Клиент не найден: " + clientId);
                    }
                }

                connection.commit();
                return address;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }
}
