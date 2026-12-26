package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticleCreateUseCase;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleCreateUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ImageRepository imageRepository;

    @InjectMocks
    private ArticleCreateUseCase articleCreateUseCase;

    @Test
    @DisplayName("Debe guardar la imagen, actualizar la URL en el artículo y guardar el artículo")
    void shouldCreateArticleWithImage_WhenEverythingIsOk() {

        Article inputArticle = Article.builder()
                .title("Portátil Gaming")
                .description("Usado poco")
                .sellerId(10L)
                .build();


        InputStream fakeStream = new ByteArrayInputStream(new byte[0]);
        ImageData fakeImage = ImageData.builder()
                .name("foto.jpg")
                .contentTipe("image/jpeg")
                .content(fakeStream)
                .build();


        String fakeUrl = "http://localhost:8080/images/foto.jpg";

        when(imageRepository.save(fakeImage)).thenReturn(fakeUrl);

        when(articleRepository.create(any(Article.class))).thenAnswer(invocation -> {
            Article a = invocation.getArgument(0);
            a.setId(1L);
            return a;
        });

        Article result = articleCreateUseCase.apply(inputArticle, fakeImage);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(fakeUrl, result.getImage());


        verify(imageRepository).save(fakeImage);
        verify(articleRepository).create(inputArticle);
    }


    @Test
    @DisplayName("Si falla al guardar la imagen, NO debe guardar el artículo")
    void shouldThrowException_WhenImageSaveFails() {

        Article inputArticle = Article.builder().title("Móvil").build();
        ImageData fakeImage = new ImageData("error.png", "image/png", null);
        when(imageRepository.save(fakeImage)).thenThrow(new RuntimeException("Error de disco"));
        assertThrows(RuntimeException.class, () -> {
            articleCreateUseCase.apply(inputArticle, fakeImage);
        });
        verify(articleRepository, never()).create(any());
    }
}