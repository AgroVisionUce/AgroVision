package ec.uce.agrovision.identidad.infraestructura;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.Base64;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import ec.uce.agrovision.identidad.aplicacion.puerto.salida.AlmacenPerfiles;
import ec.uce.agrovision.identidad.dominio.Perfil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"CLERK_SECRET_KEY=para-pruebas", "CLERK_WEBHOOK_SECRET=whsec_dGVzdC1zZWNyZXQ="})
@AutoConfigureMockMvc
class AccesoPorPerfilTest {
    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decoder;
    @MockitoBean AlmacenPerfiles perfiles;

    @ParameterizedTest
    @CsvSource({
            "AGRICULTOR, agricultor, tecnico",
            "COMERCIANTE_MAYORISTA, comerciante, agricultor",
            "TECNICO_AGRICOLA, tecnico, comerciante"
    })
    void habilitaSoloSuRuta(String perfil, String permitido, String prohibido) throws Exception {
        token(perfil);
        mvc.perform(get("/api/" + permitido + "/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/" + prohibido + "/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaTokenAusenteOInvalido() throws Exception {
        when(decoder.decode("invalido")).thenThrow(new BadJwtException("Token inválido"));
        mvc.perform(get("/api/agricultor/ping")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/agricultor/ping").header(HttpHeaders.AUTHORIZATION, "Bearer invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void seleccionaPerfilDesdeLaIdentidadDelToken() throws Exception {
        token(null);
        mvc.perform(get("/api/agricultor/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());

        when(perfiles.buscar("user_1")).thenReturn(Optional.empty());
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"AGRICULTOR\"}"))
                .andExpect(status().isNoContent());
        verify(perfiles).guardar("user_1", Perfil.AGRICULTOR);
    }

    @Test
    void respetaSeleccionExistente() throws Exception {
        token("AGRICULTOR");
        when(perfiles.buscar("user_1")).thenReturn(Optional.of(Perfil.AGRICULTOR));
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"AGRICULTOR\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"TECNICO_AGRICOLA\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaPerfilNumerico() throws Exception {
        token(null);
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(perfiles);
    }

    @Test
    void registraCooperativaYResuelveSuRolDesdeElServidor() throws Exception {
        var jwt = Jwt.withTokenValue("cooperativa").subject("user_cooperativa").header("alg", "RS256").build();
        when(decoder.decode("cooperativa")).thenReturn(jwt);
        when(perfiles.buscar("user_cooperativa")).thenReturn(Optional.empty());

        mvc.perform(post("/api/auth/registro").header(HttpHeaders.AUTHORIZATION, "Bearer cooperativa")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"perfil":"AGRICULTOR","nombre":"Cooperativa del Carchi",
                                 "telefono":"0991234567","canton":"TULCAN","tipo":"COOPERATIVA",
                                 "rol":"VALIDADOR"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("VENDEDOR"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        mvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer cooperativa"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("AGRICULTOR"));
        mvc.perform(get("/api/auth/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer cooperativa"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("COOPERATIVA"));
        verify(perfiles).guardar("user_cooperativa", Perfil.AGRICULTOR);
    }

    @Test
    void sincronizaSoloSiLaFirmaDelWebhookEsValida() throws Exception {
        var jwt = Jwt.withTokenValue("webhook").subject("user_webhook").header("alg", "RS256").build();
        when(decoder.decode("webhook")).thenReturn(jwt);
        var cuerpo = """
                {"type":"user.created","data":{"id":"user_webhook","primary_email_address_id":"email_1",
                 "email_addresses":[{"id":"email_1","email_address":"prueba@example.com"}]}}
                """;
        var instante = Long.toString(Instant.now().getEpochSecond());
        var mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("test-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        var firma = Base64.getEncoder().encodeToString(
                mac.doFinal(("msg_prueba." + instante + "." + cuerpo).getBytes(StandardCharsets.UTF_8)));

        mvc.perform(post("/api/webhooks/clerk").header("svix-id", "msg_prueba")
                        .header("svix-timestamp", instante).header("svix-signature", "v1,AA==")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/webhooks/clerk").header("svix-id", "msg_prueba")
                        .header("svix-timestamp", instante).header("svix-signature", "v1," + firma)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer webhook"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.correo").value("prueba@example.com"));
    }

    private void token(String perfil) {
        var jwt = Jwt.withTokenValue("sesion").subject("user_1").header("alg", "RS256");
        if (perfil != null) {
            jwt.claim("perfil", perfil);
        }
        when(decoder.decode("sesion")).thenReturn(jwt.build());
    }
}
