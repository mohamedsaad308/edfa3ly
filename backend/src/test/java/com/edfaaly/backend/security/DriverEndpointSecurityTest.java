package com.edfaaly.backend.security;

import com.edfaaly.backend.config.SecurityConfig;
import com.edfaaly.backend.controller.DriverController;
import com.edfaaly.backend.model.QrCode;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.service.QrCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DriverController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class, JwtUtil.class})
class DriverEndpointSecurityTest {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwtUtil;

    @MockBean QrCodeService qrCodeService;
    @MockBean CurrentUserProvider currentUserProvider;

    @Test
    void riderTokenIsForbiddenFromDriverRoutes() throws Exception {
        String token = jwtUtil.generateToken(3L, "RIDER");
        mvc.perform(get("/api/driver/qrcode").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void driverTokenCanCallDriverRoutes() throws Exception {
        String token = jwtUtil.generateToken(1L, "DRIVER");
        User driver = new User();
        driver.setId(1L);
        driver.setDriverShortCode("ABC1234");
        QrCode qr = new QrCode();
        qr.setQrValue("qr-value-123");
        when(currentUserProvider.get()).thenReturn(driver);
        when(qrCodeService.getOrCreateActiveCode(any())).thenReturn(qr);
        mvc.perform(get("/api/driver/qrcode").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
