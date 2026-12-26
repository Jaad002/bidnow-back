package com.daj.backend.infratests.controllertest;

import com.daj.backend.domain.ports.passwordports.in.PasswordChange;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.*;
import com.daj.backend.infra.controllers.UserController;
import com.daj.backend.infra.converters.ImageMapper;
import com.daj.backend.infra.converters.UserMapper;
import com.daj.backend.infra.dto.userdto.UserRequest;
import com.daj.backend.infra.dto.userdto.UserResponse;
import com.daj.backend.infra.dto.userdto.UserUpdateRequest;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(UserController.class)
class UserControllerTest extends AbstractControllerTest{

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean private UserGet userGet;
    @MockitoBean private UserMapper userMapper;
    @MockitoBean private UserGetAll userGetAll;
    @MockitoBean private UserCreate userCreate;
    @MockitoBean private UserUpdate userUpdate;
    @MockitoBean private ImageMapper imageMapper;
    @MockitoBean private UserGetAllByArticle userGetAllByArticle;
    @MockitoBean private PasswordChange passwordChange;

    @Test
    @DisplayName("GET /v1/users - Debería retornar 200 OK y la lista de usuarios")
    void getAllUser_ShouldReturn200_WhenUsersExist() throws Exception {
        User userSimulado = User.builder().id(1L).username("juan_test").build();
        UserResponse userResponse = UserResponse.builder().id(1L).username("juan_test").build();

        when(userGetAll.get()).thenReturn(List.of(userSimulado));
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);

        mockMvc.perform(get("/v1/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].username").value("juan_test"));
    }

    @Test
    @DisplayName("GET /v1/users - Debería retornar 204 No Content cuando la lista está vacía")
    void getAllUser_ShouldReturn204_WhenListIsEmpty() throws Exception {
        when(userGetAll.get()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/v1/users"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /v1/users - Debería crear usuario y retornar 201 Created")
    void createUser_ShouldReturn201_WhenValid() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("nuevo_user");
        request.setEmail("email@test.com");
        request.setPassword("Pass123!");

        User userModel = User.builder().username("nuevo_user").build();
        User userGuardado = User.builder().id(10L).username("nuevo_user").build();
        UserResponse response = UserResponse.builder().id(10L).username("nuevo_user").build();

        when(userMapper.toModel(any(UserRequest.class))).thenReturn(userModel);
        when(userCreate.apply(any(User.class))).thenReturn(userGuardado);
        when(userMapper.toResponse(any(User.class))).thenReturn(response);

        mockMvc.perform(post("/v1/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.username").value("nuevo_user"));
    }

    @Test
    @DisplayName("PATCH /v1/users/{id} - Debería actualizar usuario con imagen (Multipart)")
    void updateUser_ShouldReturn200_WhenMultipartIsValid() throws Exception {
        Long userId = 5L;
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "avatar.png", "image/png", "bytes".getBytes()
        );

        User userActualizado = User.builder().id(userId).username("updated").build();
        UserResponse response = UserResponse.builder().id(userId).username("updated").build();

        ImageData imageDataMock = ImageData.builder()
                .name("avatar.png")
                .contentTipe("image/png")
                .build();

        when(imageMapper.toDomain(any(MultipartFile.class))).thenReturn(imageDataMock);
        when(userMapper.toModel(any(UserUpdateRequest.class))).thenReturn(new User());
        when(userUpdate.apply(eq(userId), any(User.class), eq(imageDataMock))).thenReturn(userActualizado);
        when(userMapper.toResponse(any(User.class))).thenReturn(response);

        mockMvc.perform(multipart("/v1/users/{id}", userId)
                        .file(file)
                        .param("username", "updated")
                        .with(csrf())
                        .with(req -> { req.setMethod("PATCH"); return req; }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.username").value("updated"));
    }
}