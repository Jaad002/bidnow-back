package com.daj.backend.infra.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.daj.backend.infra.dto.biddto.MyBidResponse;
import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.domain.ports.bidports.in.BidGetMine;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.in.*;
import com.daj.backend.infra.converters.BidMapper;
import com.daj.backend.infra.dto.biddto.BidRequest;
import com.daj.backend.infra.dto.biddto.BidResponse;
import com.daj.backend.infra.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Tag(name = "Gestión de pujas - API", description = "Operaciones para la gestión y realización de pujas en las subastas")
@RestController
@RequestMapping("v1/bid")
public class BidController {

    private final BidGet bidGet;
    private final BidGetAll bidGetAll;
    private final BidCreate bidCreate;
    private final BidGetAllByUser bidGetAllByUser;
    private final BidGetAllByArticle bidGetAllByArticle;
    private final BidMapper bidMapper;
    private final BidGetMine bidGetMine;
    private final ArticleMapper articleMapper;

    @Operation(summary = "Obtener puja por ID", description = "Recupera los detalles completos de una puja específica buscando por su identificador único.")
    @PostAuthorize("hasRole('ADMIN') or returnObject.body.usuarioId == principal.user.id")
    @GetMapping("/{id}")
    public ResponseEntity<BidResponse> getBitById(@PathVariable Long id){
        return ResponseEntity.status(HttpStatus.OK).body(bidMapper.toResponse(bidGet.apply(id)));
    }

    @Operation(summary = "Mis pujas", description = "Los artículos en los que ha pujado quien ha iniciado sesión, con su puja más alta.")
    @GetMapping("/mine")
    public ResponseEntity<List<MyBidResponse>> getMyBids(@AuthenticationPrincipal SecurityUser user) {
        return ResponseEntity.ok(bidGetMine.apply(user.getUser().getId()).stream()
                .map(mine -> new MyBidResponse(articleMapper.toResponse(mine.article()), mine.amount(), mine.bidDate()))
                .toList());
    }

    @Operation(summary = "Listar todas las pujas", description = "Devuelve el historial completo de todas las pujas realizadas en la plataforma, sin filtros. Solo para administradores.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<List<BidResponse>> getAllBid(){
        return ResponseEntity.status(HttpStatus.OK).body(bidGetAll.get().stream().map(bidMapper::toResponse).toList());
    }

    @Operation(summary = "Realizar una nueva puja", description = "Registra una nueva puja para un artículo. Se valida que el monto supere la puja actual y que el usuario no sea el vendedor.")
    @PostMapping()
    public ResponseEntity<BidResponse> createBid(@Valid @RequestBody BidRequest bidRequest, Authentication authentication){
        SecurityUser user = (SecurityUser) authentication.getPrincipal();
        Long userId = user.getUser().getId();
        bidRequest.setUsuarioId(userId);
        return ResponseEntity.ok()
                .body(bidMapper.toResponse(bidCreate.apply(bidMapper.toModel(bidRequest))));
    }

    @Operation(summary = "Historial de pujas de un usuario", description = "Obtiene la lista de todas las pujas que ha realizado un usuario específico.")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.user.id")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BidResponse>> getBidsByUser(@PathVariable Long userId) {
        List<Bid> bids = bidGetAllByUser.apply(userId);
        return ResponseEntity.ok(bids.stream()
                .map(bidMapper::toResponse)
                .toList());
    }

    @Operation(summary = "Historial de pujas de un artículo", description = "Devuelve todas las pujas asociadas a un artículo específico, útil para ver la competencia y el historial de precios.")
    @GetMapping("/article/{articleId}")
    public ResponseEntity<List<BidResponse>> getBidsByArticle(@PathVariable Long articleId) {
        List<Bid> bids = bidGetAllByArticle.apply(articleId);
        return ResponseEntity.ok(bids.stream()
                .map(bidMapper::toResponse)
                .toList());
    }
}