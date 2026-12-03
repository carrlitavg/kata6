package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlitePersonStore implements PersonStore {
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS people (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                birthday INTEGER NOT NULL
            )
            """;
    private static final String SELECT_ALL = "SELECT id, name, birthday FROM people";
    private static final String SELECT_BY_ID = "SELECT id, name, birthday FROM people WHERE id = ?";
    private static final String UPSERT = """
            INSERT INTO people (id, name, birthday)
            VALUES (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                name = excluded.name,
                birthday = excluded.birthday
            """;

    private final Connection connection;

    public SqlitePersonStore(File file) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
        createTable();
    }

    private void createTable() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        }
    }

    @Override
    public Optional<Person> load(int id) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setInt(1, id);
            try (ResultSet cursor = statement.executeQuery()) {
                return cursor.next() ? Optional.of(personFrom(cursor)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo leer la persona " + id + " de SQLite", e);
        }
    }

    @Override
    public List<Person> loadAll() {
        try (Statement statement = connection.createStatement();
             ResultSet cursor = statement.executeQuery(SELECT_ALL)) {
            List<Person> people = new ArrayList<>();
            while (cursor.next()) {
                people.add(personFrom(cursor));
            }
            return people;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron leer las personas de SQLite", e);
        }
    }

    @Override
    public void add(Person person) {
        add(List.of(person));
    }

    @Override
    public void add(List<Person> people) {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            for (Person person : people) {
                bind(statement, person);
                statement.addBatch();
            }
            statement.executeBatch();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron guardar las personas en SQLite", e);
        }
    }

    private void bind(PreparedStatement statement, Person person) throws SQLException {
        statement.setInt(1, person.id());
        statement.setString(2, person.name());
        statement.setLong(3, person.birthday().getEpochSecond());
    }

    private Person personFrom(ResultSet cursor) throws SQLException {
        return new Person(
                cursor.getInt("id"),
                cursor.getString("name"),
                Instant.ofEpochSecond(cursor.getLong("birthday"))
        );
    }

    @Override
    public void close() throws IOException {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new IOException("No se pudo cerrar la conexión con SQLite", e);
        }
    }
}
