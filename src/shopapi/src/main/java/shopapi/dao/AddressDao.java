package shopapi.dao;

import org.springframework.stereotype.Repository;
import shopapi.dto.AddressRequest;
import shopapi.model.Address;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Repository
public class AddressDao {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/shopapi";
    private static final String USER = "postgres";
    private static final String PASSWORD = "2345";

    public Address create(AddressRequest request) throws SQLException {
        String sql = """
                INSERT INTO address (country, city, street)
                VALUES (?, ?, ?)
                RETURNING id, country, city, street
                """;

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setString(1, request.country());
            statement.setString(2, request.city());
            statement.setString(3, request.street());

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();

                return new Address(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("country"),
                        resultSet.getString("city"),
                        resultSet.getString("street")
                );
            }
        }
    }
}