package com.daj.backend.infra.repositories.adapters;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import com.daj.backend.domain.models.Role;
import com.daj.backend.domain.models.PageResult;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import com.daj.backend.infra.converters.UserMapper;
import com.daj.backend.infra.entities.UserEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.UserJPArepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class UserJPArepositoryAdapter implements UserRepository {

    private final UserJPArepository userJPArepository;
    private final UserMapper userMapper;

    @Override
    public Optional<User> getUser(Long id) {
        return userJPArepository.findById(id).map(userMapper::toModel);
    }

    @Override
    public List<User> getAll() {
        return userJPArepository.findAll().stream()
                .map(userMapper::toModel)
                .toList();
    }

    @Override
    public User create(User user) {
        UserEntity userEntity = userMapper.toEntity(user);
        userJPArepository.save(userEntity);
        return userMapper.toModel(userEntity);
    }

    @Override
    public Void delete(Long id) {
        return null;
    }


    @Override
    public User patch(Long id,User user) {
        UserEntity entity = userJPArepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        userMapper.updateEntityFromModel(entity,user);
        UserEntity saved = userJPArepository.save(entity);
        return userMapper.toModel(saved);

    }

    @Override
    @Transactional
    public void updatePassword(Long id, String passwordHash) {
        UserEntity entity = userJPArepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        entity.setPassword(passwordHash);
        entity.setPasswordChangedAt(LocalDateTime.now());
        userJPArepository.save(entity);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJPArepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJPArepository.existsByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJPArepository.findByEmail(email).map(userMapper::toModel);
    }

    @Override
    public PageResult<User> findPage(String text, int page, int size) {
        Page<UserEntity> found = userJPArepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                text, text, PageRequest.of(page, size, Sort.by("id").descending()));
        return new PageResult<>(found.stream().map(userMapper::toModel).toList(), found.getTotalElements());
    }

    @Override
    @Transactional
    public void setBlocked(Long id, boolean blocked) {
        userJPArepository.findById(id).orElseThrow(() -> new UserNotFoundException(id)).setBlocked(blocked);
    }

    @Override
    @Transactional
    public boolean makeAdmin(String email) {
        Optional<UserEntity> user = userJPArepository.findByEmail(email);
        user.ifPresent(entity -> entity.setRole(Role.ADMIN));
        return user.isPresent();
    }

    @Override
    public List<User> getAllByArticleId(Long articleId) {
        List<UserEntity> userEntities = userJPArepository.findUsersByArticleId(articleId);
        return userEntities.stream()
                .map(userMapper::toModel)
                .toList();
    }
}
