package software.ulpgc.katas;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.RandomPersonStore;

import java.io.IOException;

public class Main {
    static void main() {
        try (PersonStore source = new RandomPersonStore(1)) {
            for (Person person : source.loadAll()) {
                System.out.println(person);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
