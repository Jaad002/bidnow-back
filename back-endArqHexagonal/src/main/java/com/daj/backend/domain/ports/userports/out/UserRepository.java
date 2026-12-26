package com.daj.backend.domain.ports.userports.out;

import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> getUser(Long id);
    List<User> getAll();
    User create(User user);
    Void delete(Long id);
    User patch(Long id,User user);
    void updatePassword(Long id, String passwordHash);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Optional<User> findByEmail(String email);

    /** Busca en el nombre y el email. Con el texto vacio, salen todos. */
    PageResult<User> findPage(String text, int page, int size);

    void setBlocked(Long id, boolean blocked);

    /** @return false si no hay ninguna cuenta con ese correo */
    boolean makeAdmin(String email);
    List<User> getAllByArticleId(Long articleId);
}
