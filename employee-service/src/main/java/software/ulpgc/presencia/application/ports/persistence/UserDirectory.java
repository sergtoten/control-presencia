package software.ulpgc.presencia.application.ports.persistence;

import software.ulpgc.presencia.application.model.User;

import java.util.Optional;

public interface UserDirectory {
    Optional<User> findBy(String personId);
}
