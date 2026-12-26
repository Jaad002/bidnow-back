package com.daj.backend.infra.controllers;

import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.adminports.in.ArticleWithdraw;
import com.daj.backend.domain.ports.adminports.in.UserBlock;
import com.daj.backend.domain.ports.adminports.in.UserSearch;
import com.daj.backend.infra.dto.admindto.AdminUserResponse;
import com.daj.backend.infra.dto.admindto.WithdrawRequest;
import com.daj.backend.infra.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Cada accion queda escrita en el registro, con quien la hizo. */
@Slf4j
@Tag(name = "Administración - API", description = "Solo para administradores")
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserSearch userSearch;
    private final UserBlock userBlock;
    private final ArticleWithdraw articleWithdraw;

    @Operation(summary = "Buscar usuarios", description = "Por nombre o email. El total va en la cabecera X-Total-Count.")
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> searchUsers(@RequestParam(defaultValue = "") String q,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "24") int size) {
        PageResult<User> users = userSearch.apply(q, page, size);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(users.total()))
                .body(users.items().stream().map(AdminUserResponse::from).toList());
    }

    @Operation(summary = "Bloquear a un usuario", description = "Le cierra la sesión, esconde sus artículos y borra sus pujas en las subastas abiertas.")
    @PutMapping("/users/{id}/block")
    public ResponseEntity<Void> blockUser(@PathVariable Long id, @AuthenticationPrincipal SecurityUser admin) {
        userBlock.apply(id, true);
        log.info("Usuario {} bloqueado por el administrador {}", id, admin.getUser().getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Desbloquear a un usuario", description = "Puede volver a entrar y sus artículos se ven otra vez. Las pujas borradas no vuelven.")
    @DeleteMapping("/users/{id}/block")
    public ResponseEntity<Void> unblockUser(@PathVariable Long id, @AuthenticationPrincipal SecurityUser admin) {
        userBlock.apply(id, false);
        log.info("Usuario {} desbloqueado por el administrador {}", id, admin.getUser().getId());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Retirar un anuncio", description = "Lo borra aunque tenga pujas y avisa por correo al vendedor, con el motivo, y a quien iba ganando.")
    @PostMapping("/articles/{id}/withdraw")
    public ResponseEntity<Void> withdrawArticle(@PathVariable Long id, @Valid @RequestBody WithdrawRequest request,
                                                @AuthenticationPrincipal SecurityUser admin) {
        articleWithdraw.apply(id, request.reason().trim());
        log.info("Articulo {} retirado por el administrador {}", id, admin.getUser().getId());
        return ResponseEntity.noContent().build();
    }
}
