package com.daj.backend.infra.entities;

import org.hibernate.annotations.Formula;
import org.hibernate.annotations.DynamicUpdate;

import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.models.ArticleState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "articles")
@DynamicUpdate // guarda solo lo que cambia: editar el titulo no pisa una puja simultanea
public class ArticleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private String image;
    private BigDecimal startingPrice;
    private BigDecimal currentPrice;
    @Enumerated(EnumType.STRING)
    private ArticleCategory category;
    private LocalDateTime publicationDate;
    private LocalDateTime closingDate;
    @Enumerated(EnumType.STRING)
    private ArticleState articleState;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private UserEntity seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private UserEntity winner;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true) //POR DEFECTO ES LAZY
    private List<BidEntity> bids;

    /** La cuenta la base de datos: no hace falta traer todas las pujas. */
    @Formula("(select count(*) from bids b where b.article_id = id)")
    private Integer bidsCount;
}
