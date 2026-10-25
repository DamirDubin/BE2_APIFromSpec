package shopapi.dao;

import shopapi.model.Client;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class ClientDao {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/shopapi";
    private static final String USER = "postgres";
    private static final String PASSWORD = "2345";

    public List<Client> findAll(Integer limit, Integer offset)
            throws SQLException {

        StringBuilder sql = new StringBuilder("""
            SELECT id, client_name, client_surname,
                   birthday, gender, registration_date, address_id
            FROM client
            ORDER BY client_surname, client_name, id
            """);

        if (limit != null) {
            sql.append(" LIMIT ?");
        }

        if (offset != null) {
            sql.append(" OFFSET ?");
        }

        List<Client> clients = new ArrayList<>();

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql.toString())
        ) {
            int parameterIndex = 1;

            if (limit != null) {
                statement.setInt(parameterIndex++, limit);
            }

            if (offset != null) {
                statement.setInt(parameterIndex, offset);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Client client = new Client(
                            resultSet.getObject("id", java.util.UUID.class),
                            resultSet.getString("client_name"),
                            resultSet.getString("client_surname"),
                            resultSet.getObject(
                                    "birthday", java.time.LocalDate.class
                            ),
                            resultSet.getString("gender"),
                            resultSet.getObject(
                                    "registration_date",
                                    java.time.OffsetDateTime.class
                            ),
                            resultSet.getObject(
                                    "address_id", java.util.UUID.class
                            )
                    );

                    clients.add(client);
                }
            }
        }

        return clients;
    }

    public Client create(
            String name,
            String surname,
            java.time.LocalDate birthday,
            String gender
    ) throws SQLException {

        String sql = """
        INSERT INTO client (
            client_name,
            client_surname,
            birthday,
            gender
        )
        VALUES (?, ?, ?, ?)
        RETURNING id, registration_date, address_id
        """;

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setString(1, name);
            statement.setString(2, surname);
            statement.setObject(3, birthday);
            statement.setString(4, gender);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();

                return new Client(
                        resultSet.getObject("id", java.util.UUID.class),
                        name,
                        surname,
                        birthday,
                        gender,
                        resultSet.getObject(
                                "registration_date",
                                java.time.OffsetDateTime.class
                        ),
                        resultSet.getObject(
                                "address_id",
                                java.util.UUID.class
                        )
                );
            }
        }
    }

    public List<Client> findByNameAndSurname(
            String name,
            String surname
    ) throws SQLException {

        String sql = """
            SELECT id, client_name, client_surname,
                   birthday, gender, registration_date, address_id
            FROM client
            WHERE client_name = ?
              AND client_surname = ?
            ORDER BY id
            """;

        List<Client> clients = new ArrayList<>();

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setString(1, name);
            statement.setString(2, surname);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Client client = new Client(
                            resultSet.getObject("id", java.util.UUID.class),
                            resultSet.getString("client_name"),
                            resultSet.getString("client_surname"),
                            resultSet.getObject(
                                    "birthday", java.time.LocalDate.class
                            ),
                            resultSet.getString("gender"),
                            resultSet.getObject(
                                    "registration_date",
                                    java.time.OffsetDateTime.class
                            ),
                            resultSet.getObject(
                                    "address_id", java.util.UUID.class
                            )
                    );

                    clients.add(client);
                }
            }
        }

        return clients;
    }

    public boolean deleteById(java.util.UUID id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, id);

            int rowsDeleted = statement.executeUpdate();

            return rowsDeleted > 0;
        }
    }

    public boolean updateAddressId(
            UUID clientId,
            UUID addressId
    ) throws SQLException {

        String sql = """
            UPDATE client
            SET address_id = ?
            WHERE id = ?
            """;

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setObject(1, addressId);
            statement.setObject(2, clientId);

            return statement.executeUpdate() > 0;
        }
    }
}