package com.daj.backend.infra.controllers;

import com.daj.backend.domain.ports.articleports.in.ArticleGetContact;
import com.daj.backend.infra.dto.userdto.ContactResponse;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.infra.dto.articledto.request.ArticleUpdateRequest;
import com.daj.backend.infra.security.SecurityUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.*;
import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.infra.converters.ImageMapper;
import com.daj.backend.infra.dto.articledto.request.ArticleRequest;
import com.daj.backend.infra.dto.articledto.response.ArticleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "Gestión de artículos - API", description = "Operaciones CRUD para la gestión de artículos de la subasta")
@RestController
@RequiredArgsConstructor
@RequestMapping("v1/articles")
public class ArticleController {

    private final ArticleGetAll articleGetAll;
    private final ArticleCreate articleCreate;
    private final ArticleGet articleGet;
    private final ArticleDelete articleDelete;
    private final ArticleUpdate articleUpdate;
    private final ArticlePatch articlePatch;
    private final ArticleMapper articleMapper;
    private final ImageMapper imageMapper;
    private final ArticleGetAllBySeller articleGetAllBySeller;
    private final ArticleGetAllByCategory articleGetAllByCategory;
    private final ArticleSearch articleSearch;
    private final ArticleGetContact articleGetContact;

    @Operation(summary = "Crear un nuevo artículo", description = "Crea un artículo recibiendo datos y una imagen (Multipart File).")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArticleResponse> createArticle(@Valid @ModelAttribute ArticleRequest articleRequest,
                                                         @AuthenticationPrincipal SecurityUser securityUser) {
        // El vendedor es quien ha iniciado sesion, no lo que diga la peticion.
        Article article = articleMapper.toModel(articleRequest);
        article.setSellerId(securityUser.getUser().getId());
        return ResponseEntity.ok(articleMapper.toResponse(
                articleCreate.apply(
                        article,
                        imageMapper.toDomain(articleRequest.getImageFile())
                )
        ));
    }

    @Operation(summary = "Listar artículos por páginas", description = "Con state=ACTIVE, solo las subastas abiertas, primero las que antes acaban. La cabecera X-Total-Count dice cuántos hay en total. Máximo 100 por página.")
    @GetMapping()
    public ResponseEntity<List<ArticleResponse>> getAllArticle(@RequestParam(required = false) ArticleState state,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "24") int size) {
        PageResult<Article> articles = articleGetAll.apply(state, page, size);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(articles.total()))
                .body(articles.items().stream().map(articleMapper::toResponse).toList());
    }

    @Operation(summary = "Contacto al terminar la subasta", description = "El vendedor ve el email del ganador, y el ganador el del vendedor. Nadie más puede verlo.")
    @GetMapping("/{id}/contact")
    public ResponseEntity<ContactResponse> getContact(@PathVariable Long id, @AuthenticationPrincipal SecurityUser user) {
        User contact = articleGetContact.apply(id, user.getUser().getId());
        return ResponseEntity.ok(new ContactResponse(contact.getUsername(), contact.getEmail()));
    }

    @Operation(summary = "Obtener artículo por ID", description = "Busca y devuelve el detalle completo de un artículo específico.")
    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(articleMapper.toResponse(articleGet.apply(id)));
    }

    @Operation(summary = "Eliminar un artículo", description = "Elimina permanentemente un artículo de la base de datos por su ID.")
    @PreAuthorize("@articleOwnership.isSeller(#id, principal)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id){
        return ResponseEntity.status(HttpStatus.OK).body(articleDelete.apply(id));
    }

    @Operation(summary = "Actualizar artículo (Completo)", description = "Actualiza toda la información de un artículo existente. Requiere enviar todos los campos.")
    @PreAuthorize("@articleOwnership.isSeller(#id, principal)")
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(@PathVariable Long id, @Valid @RequestBody ArticleUpdateRequest articleRequest){
        log.info("Llegó la solicitud de actualización para id={} con datos={}", id, articleRequest.toString());
        return ResponseEntity.status(HttpStatus.OK).body(articleMapper.toResponse(articleUpdate.apply(id,articleMapper.toModel(articleRequest))));
    }

    @Operation(summary = "Actualizar artículo (Parcial)", description = "Actualiza solo los campos proporcionados de un artículo existente (Patch).")
    @PreAuthorize("@articleOwnership.isSeller(#id, principal)")
    @PatchMapping("/{id}")
    public ResponseEntity<ArticleResponse> patchArticle(@PathVariable Long id, @RequestBody ArticleUpdateRequest articleRequest){
        return ResponseEntity.status(HttpStatus.OK).body(articleMapper.toResponse(articlePatch.apply(id,articleMapper.toModel(articleRequest))));
    }

    @Operation(summary = "Obtener artículos de un vendedor", description = "Devuelve una lista con todos los artículos publicados por un vendedor específico.")
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ArticleResponse>> getArticlesBySeller(@PathVariable Long sellerId) {
        List<Article> articles = articleGetAllBySeller.apply(sellerId);
        return ResponseEntity.ok(articles.stream()
                .map(articleMapper::toResponse)
                .toList());
    }

    @Operation(summary = "Obtener artículos de una categoría", description = "Devuelve los artículos de una categoría, primero los que cierran antes. No distingue mayúsculas.")
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ArticleResponse>> getArticlesByCategory(@PathVariable ArticleCategory category) {
        return ResponseEntity.ok(articleGetAllByCategory.apply(category).stream()
                .map(articleMapper::toResponse)
                .toList());
    }

    @Operation(summary = "Buscar artículos", description = "Busca un texto en el título o la descripción, sin distinguir mayúsculas.")
    @GetMapping("/search")
    public ResponseEntity<List<ArticleResponse>> searchArticles(@RequestParam(name = "q", defaultValue = "") String text) {
        return ResponseEntity.ok(articleSearch.apply(text).stream()
                .map(articleMapper::toResponse)
                .toList());
    }
}