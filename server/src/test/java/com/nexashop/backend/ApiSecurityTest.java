package com.nexashop.backend;

import com.nexashop.backend.security.JwtUtils;
import com.nexashop.backend.service.EmailService;
import com.nexashop.backend.service.RefreshTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityTest {

    @Autowired MockMvc mvc;
    @Autowired JwtUtils jwt;
    @Autowired RefreshTokenService refreshTokens;
    @MockitoBean EmailService email;
    @MockitoBean StringRedisTemplate redis;

    private String bearer(String role) {
        return "Bearer " + jwt.generateToken("someone@example.com", role);
    }

    @Test
    void onlyAdminsReachAdminEndpoints() throws Exception {
        for (String path : new String[] {"/api/v1/admin/sellers", "/api/admin/sellers"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).header("Authorization", bearer("ROLE_CUSTOMER"))).andExpect(status().isForbidden());
            mvc.perform(get(path).header("Authorization", bearer("ROLE_ADMIN"))).andExpect(status().isOk());
        }
        mvc.perform(post("/api/categories").header("Authorization", bearer("ROLE_SELLER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Books\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void refreshKeepsTheRoleOfTheLogin() throws Exception {
        String token = refreshTokens.createRefreshToken("buyer@example.com", "ROLE_CUSTOMER").getToken();
        String body = mvc.perform(post("/api/auth/refresh-token").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + token + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String access = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
        assertEquals("ROLE_CUSTOMER", jwt.extractRole(access));
    }

    @Test
    void publicPagesWorkOnBothPrefixes() throws Exception {
        for (String path : new String[] {"/api/products", "/api/v1/products", "/api/categories", "/api/v1/categories"}) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void sellerOrdersAreForSellers() throws Exception {
        mvc.perform(get("/api/v1/orders/seller").header("Authorization", bearer("ROLE_CUSTOMER")))
                .andExpect(status().isForbidden());
        // the role check passes; the request then fails because this test seller has no account
        mvc.perform(get("/api/v1/orders/seller").header("Authorization", bearer("ROLE_SELLER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void writesOpenApiDocument() throws Exception {
        String json = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Files.writeString(Path.of("swagger", "openapi.json"), json);
    }
}
