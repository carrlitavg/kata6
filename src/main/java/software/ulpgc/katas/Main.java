package software.ulpgc.katas;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.RandomPersonStore;
import software.ulpgc.katas.infrastructure.adapters.SqlitePersonStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class Main {
    static void main() {
        try (PersonStore source = new RandomPersonStore(1);
             PersonStore target = new SqlitePersonStore(new File("people.db"))) {
            target.add(source.loadAll());
            for (Person person : target.loadAll()) {
                System.out.println(person);
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar con SQLite: " + e.getMessage());
        } catch (IOException | RuntimeException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
