package com.daj.backend.infra.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.daj.backend.infra.security.SecurityUser;
import com.daj.backend.infra.security.JwtService;
import com.daj.backend.infra.security.AuthResponse;
import com.daj.backend.infra.dto.userdto.PasswordChangeRequest;
import com.daj.backend.domain.ports.passwordports.in.PasswordChange;
import org.springframework.security.access.prepost.PreAuthorize;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.*;
import com.daj.backend.infra.converters.ImageMapper;
import com.daj.backend.infra.converters.UserMapper;
import com.daj.backend.infra.dto.userdto.UserRequest;
import com.daj.backend.infra.dto.userdto.UserResponse;
import com.daj.backend.infra.dto.userdto.UserUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@Tag(name = "Gestión de usuarios - API", description = "Operaciones para la administración y gestión de perfiles de usuario")
@RestController
@RequestMapping("v1/users")
public class UserController {

    private final UserGet userGet;
    private final UserMapper userMapper;
    private final UserGetAll userGetAll;
    private final UserCreate userCreate;
    private final UserUpdate userUpdate;
    private final UserGetAllByArticle userGetAllByArticle;
    private final ImageMapper imageMapper;
    private final PasswordChange passwordChange;
    private final JwtService jwtService;

    @Operation(summary = "Listar todos los usuarios", description = "Devuelve el listado completo de usuarios registrados en la plataforma. Solo para administradores.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<List<UserResponse>> getAllUser(@AuthenticationPrincipal SecurityUser me) {
        List<User> users = userGetAll.get();
        if (users.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(users.stream().map(user -> publicData(user, me)).toList());
    }

    @Operation(summary = "Registrar un nuevo usuario", description = "Crea una nueva cuenta de usuario en el sistema con los datos básicos proporcionados.")
    @PostMapping()
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMapper.toResponse(userCreate.apply(userMapper.toModel(userRequest))));
    }

    @Operation(summary = "Actualizar perfil y foto", description = "Permite actualizar información del perfil (nombre, email, etc.) y subir una nueva foto. Recibe datos en formato 'multipart/form-data'.")
    @PreAuthorize("#id == principal.user.id")
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @ModelAttribute UserUpdateRequest userUpdateRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(userMapper.toResponse(userUpdate.apply(
                id,
                userMapper.toModel(userUpdateRequest),
                imageMapper.toDomain(userUpdateRequest.getImageFile())
        )));
    }

    @Operation(summary = "Obtener usuario por ID", description = "Busca y recupera la información detallada de un usuario específico mediante su identificador único.")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id, @AuthenticationPrincipal SecurityUser me) {
        return ResponseEntity.ok(publicData(userGet.apply(id), me));
    }

    @Operation(summary = "Cambiar la contraseña", description = "Pide la actual. Cierra las demás sesiones y devuelve un token nuevo para seguir en esta.")
    @PreAuthorize("#id == principal.user.id")
    @PutMapping("/{id}/password")
    public ResponseEntity<AuthResponse> changePassword(@PathVariable Long id, @Valid @RequestBody PasswordChangeRequest request) {
        passwordChange.apply(id, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(new AuthResponse(jwtService.generateToken(new SecurityUser(userGet.apply(id)))));
    }

    @Operation(summary = "Usuarios interesados en un artículo", description = "Obtiene la lista de todos los usuarios que han realizado al menos una puja en un artículo específico.")
    @GetMapping("/articles/{id}")
    public ResponseEntity<List<UserResponse>> getUsersByArticleId(@PathVariable Long id, @AuthenticationPrincipal SecurityUser me) {
        List<User> users = userGetAllByArticle.apply(id);
        return ResponseEntity.ok(users.stream()
                .map(user -> publicData(user, me))
                .toList());
    }

    /** El email de los demas es privado. */
    private UserResponse publicData(User user, SecurityUser me) {
        UserResponse response = userMapper.toResponse(user);
        if (me == null || !me.getUser().getId().equals(user.getId())) {
            response.setEmail(null);
        }
        return response;
    }
}