package ec.uce.agrovision.identidad.infraestructura;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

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

@SpringBootTest(properties = "CLERK_SECRET_KEY=para-pruebas")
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

    private void token(String perfil) {
        var jwt = Jwt.withTokenValue("sesion").subject("user_1").header("alg", "RS256");
        if (perfil != null) {
            jwt.claim("perfil", perfil);
        }
        when(decoder.decode("sesion")).thenReturn(jwt.build());
    }
}
