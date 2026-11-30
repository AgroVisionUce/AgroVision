package ec.uce.agrovision.modules.identity.infrastructure;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.uce.agrovision.modules.identity.application.port.out.ProveedorIdentidadPort;
import ec.uce.agrovision.modules.identity.domain.model.Perfil;
import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.model.TipoAgricultor;
import ec.uce.agrovision.modules.identity.domain.model.EstadoUsuario;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import ec.uce.agrovision.modules.identity.domain.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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
@org.springframework.test.context.ActiveProfiles("identity-memory-test")
@org.springframework.context.annotation.Import(ec.uce.agrovision.modules.identity.support.IdentityMemoryTestConfig.class)
class AccesoPorPerfilTest {
    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decoder;
    @MockitoBean ProveedorIdentidadPort perfiles;
    @Autowired UsuarioRepository usuarios;
    @Autowired ObjectMapper json;

    @ParameterizedTest
    @CsvSource({
            "AGRICULTOR, agricultor, tecnico",
            "COMERCIANTE_MAYORISTA, comerciante, agricultor",
            "TECNICO_AGRICOLA, tecnico, comerciante"
    })
    void habilitaSoloSuRuta(String perfil, String permitido, String prohibido) throws Exception {
        var sujeto = "ruta_" + perfil;
        tokenPara(sujeto, perfil);
        DatosPerfil datos = switch (Perfil.valueOf(perfil)) {
            case AGRICULTOR -> new DatosPerfil.PerfilAgricultor("Cuenta prueba", "0991234567", Canton.TULCAN, TipoAgricultor.INDIVIDUAL);
            case COMERCIANTE_MAYORISTA -> new DatosPerfil.PerfilComerciante("Cuenta prueba", "0991234567", Canton.TULCAN, "1791234567001");
            case TECNICO_AGRICOLA -> new DatosPerfil.PerfilTecnico("Tecnico autorizado", "0991234567", Canton.TULCAN);
        };
        usuarios.modificar(sujeto, u -> u.registrar(datos).cambiarEstado(EstadoUsuario.ACTIVO));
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
    void claimSinAgregadoNoConcedeRolNiFabricaSesion() throws Exception {
        tokenPara("claim_huerfano", "TECNICO_AGRICOLA");
        mvc.perform(get("/api/tecnico/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.perfil").isEmpty()).andExpect(jsonPath("$.rol").isEmpty());
    }

    @Test
    void pendienteYClaimDiscrepanteNoConcedenNegocio() throws Exception {
        tokenPara("pendiente_sin_autoridad", "TECNICO_AGRICOLA");
        usuarios.modificar("pendiente_sin_autoridad", u -> u.registrar(new DatosPerfil.PerfilAgricultor(
                "Pendiente", "0991234567", Canton.TULCAN, TipoAgricultor.INDIVIDUAL)));
        mvc.perform(get("/api/tecnico/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/agricultor/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.perfil").value("AGRICULTOR"));
    }

    @Test
    void suspendidoPuedeLeerPeroNoEscribirNiAccederANegocio() throws Exception {
        var id = "suspendido_05b";
        tokenPara(id, "AGRICULTOR");
        usuarios.modificar(id, u -> u.registrar(new DatosPerfil.PerfilAgricultor(
                "Suspendido", "0991234567", Canton.TULCAN, TipoAgricultor.INDIVIDUAL))
                .cambiarEstado(EstadoUsuario.ACTIVO).cambiarEstado(EstadoUsuario.SUSPENDIDO));
        mvc.perform(get("/api/agricultor/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());
        for (var prefijo : new String[]{"/auth", "/api/auth"}) {
            mvc.perform(get(prefijo + "/me").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("SUSPENDIDO"));
            mvc.perform(get(prefijo + "/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                    .andExpect(status().isOk());
            var cuerpo = """
                    {"perfil":"AGRICULTOR","nombre":"Suspendido","telefono":"0991234567",
                     "canton":"TULCAN","tipo":"INDIVIDUAL"}
                    """;
            mvc.perform(post(prefijo + "/registro").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                    .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isForbidden());
            mvc.perform(put(prefijo + "/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                    .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isForbidden());
        }
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"AGRICULTOR\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(perfiles);
        assertEquals(EstadoUsuario.SUSPENDIDO, usuarios.buscar(id).orElseThrow().estado());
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
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"COMERCIANTE_MAYORISTA\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"TECNICO_AGRICOLA\"}"))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/auth/registro", "/auth/registro"})
    void rechazaAltaTecnicaPublicaSinEscrituras(String ruta) throws Exception {
        var sujeto = "alta_tecnica_" + ruta;
        tokenPara(sujeto, null);
        assertTrue(usuarios.buscar(sujeto).isEmpty());

        mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"perfil":"TECNICO_AGRICOLA","nombre":"Técnico de prueba",
                                 "telefono":"0991234567","canton":"TULCAN"}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(perfiles);
        assertTrue(usuarios.buscar(sujeto).isEmpty());
    }

    @Test
    void rechazaSeleccionTecnicaPublicaSinEscrituras() throws Exception {
        var sujeto = "seleccion_tecnica_publica";
        tokenPara(sujeto, null);
        assertTrue(usuarios.buscar(sujeto).isEmpty());

        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"TECNICO_AGRICOLA\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(perfiles);
        assertTrue(usuarios.buscar(sujeto).isEmpty());
    }

    @Test
    void conservaSesionYAccesoDeTecnicoPreautorizado() throws Exception {
        tokenPara("tecnico_preautorizado", "TECNICO_AGRICOLA");
        usuarios.modificar("tecnico_preautorizado", u -> u.registrar(new DatosPerfil.PerfilTecnico(
                "Tecnico autorizado", "0991234567", Canton.TULCAN)).cambiarEstado(EstadoUsuario.ACTIVO));

        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("TECNICO_AGRICOLA"))
                .andExpect(jsonPath("$.rol").value("VALIDADOR"));
        mvc.perform(get("/api/tecnico/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/agricultor/ping").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(perfiles);
        assertEquals(EstadoUsuario.ACTIVO, usuarios.buscar("tecnico_preautorizado").orElseThrow().estado());
    }

    @ParameterizedTest
    @CsvSource({
            "/api/auth/registro, AGRICULTOR, VENDEDOR",
            "/auth/registro, AGRICULTOR, VENDEDOR",
            "/api/auth/registro, COMERCIANTE_MAYORISTA, COMPRADOR",
            "/auth/registro, COMERCIANTE_MAYORISTA, COMPRADOR"
    })
    void conservaRegistroPublicoEIdempotencia(String ruta, String perfil, String rol) throws Exception {
        var sujeto = "registro_publico_" + ruta + "_" + perfil;
        tokenPara(sujeto, null);
        when(perfiles.buscar(sujeto)).thenReturn(Optional.empty(), Optional.of(Perfil.valueOf(perfil)));
        var cuerpo = """
                {"perfil":"%s","nombre":"Cuenta de prueba","telefono":"0991234567",
                 "canton":"TULCAN","tipo":"INDIVIDUAL","ruc":"1791234567001"}
                """.formatted(perfil);

        for (int intento = 0; intento < 2; intento++) {
            mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                            .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.perfil").value(perfil))
                    .andExpect(jsonPath("$.rol").value(rol));
        }
        verify(perfiles, times(1)).guardar(sujeto, Perfil.valueOf(perfil));

        var incompatible = perfil.equals("AGRICULTOR") ? "COMERCIANTE_MAYORISTA" : "AGRICULTOR";
        mvc.perform(post(ruta).header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo.replace(perfil, incompatible)))
                .andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"AGRICULTOR", "COMERCIANTE_MAYORISTA"})
    void conservaSeleccionPublicaEIdempotencia(String perfil) throws Exception {
        var sujeto = "seleccion_publica_" + perfil;
        tokenPara(sujeto, null);
        when(perfiles.buscar(sujeto)).thenReturn(Optional.empty(), Optional.of(Perfil.valueOf(perfil)));

        for (int intento = 0; intento < 2; intento++) {
            mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                            .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":\"" + perfil + "\"}"))
                    .andExpect(status().isNoContent());
        }
        verify(perfiles, times(1)).guardar(sujeto, Perfil.valueOf(perfil));
    }

    @Test
    void rechazaPerfilNumerico() throws Exception {
        token(null);
        mvc.perform(put("/api/identidad/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"perfil\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(perfiles);
    }

    @ParameterizedTest
    @CsvSource({
            "/api/auth, AGRICULTOR, TULCAN",
            "/auth, AGRICULTOR, MONTUFAR",
            "/api/auth, AGRICULTOR, BOLIVAR",
            "/auth, AGRICULTOR, ESPEJO",
            "/api/auth, AGRICULTOR, MIRA",
            "/auth, AGRICULTOR, SAN_PEDRO_DE_HUACA",
            "/api/auth, COMERCIANTE_MAYORISTA, SAN_PEDRO_DE_HUACA",
            "/auth, COMERCIANTE_MAYORISTA, TULCAN"
    })
    void conservaJsonDeSesionYPerfilAlRegistrarConsultarYActualizar(String prefijo, String perfil, String canton) throws Exception {
        var sujeto = "contrato_" + prefijo + "_" + perfil + "_" + canton;
        tokenPara(sujeto, null);
        when(perfiles.buscar(sujeto)).thenReturn(Optional.empty());
        var cuerpo = """
                {"perfil":"%s","nombre":"Cuenta contrato","telefono":"+593991234567",
                 "canton":"%s","tipo":"COOPERATIVA","ruc":"1791234567001"}
                """.formatted(perfil, canton);
        var rol = perfil.equals("AGRICULTOR") ? "VENDEDOR" : "COMPRADOR";
        var sesionEsperada = json.readTree("""
                {"usuario":"%s","correo":null,"rol":"%s","perfil":"%s","estado":"ACTIVO"}
                """.formatted(sujeto, rol, perfil));
        var respuesta = mvc.perform(post(prefijo + "/registro").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(sesionEsperada, json.readTree(respuesta.getContentAsByteArray()));
        var sesion = mvc.perform(get(prefijo + "/me").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(sesionEsperada, json.readTree(sesion.getContentAsByteArray()));

        var detalle = json.readTree(cuerpo);
        ((com.fasterxml.jackson.databind.node.ObjectNode) detalle).remove("perfil");
        ((com.fasterxml.jackson.databind.node.ObjectNode) detalle).remove(perfil.equals("AGRICULTOR") ? "ruc" : "tipo");
        var consulta = mvc.perform(get(prefijo + "/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(detalle, json.readTree(consulta.getContentAsByteArray()));

        mvc.perform(put(prefijo + "/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo.replace("Cuenta contrato", "Cuenta actualizada")))
                .andExpect(status().isOk());
        ((com.fasterxml.jackson.databind.node.ObjectNode) detalle).put("nombre", "Cuenta actualizada");
        var actualizado = mvc.perform(get(prefijo + "/perfil").header(HttpHeaders.AUTHORIZATION, "Bearer sesion"))
                .andExpect(status().isOk()).andReturn().getResponse();
        assertEquals(detalle, json.readTree(actualizado.getContentAsByteArray()));
        verify(perfiles, times(1)).guardar(sujeto, Perfil.valueOf(perfil));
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
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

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
        tokenPara("user_1", perfil);
    }

    private void tokenPara(String sujeto, String perfil) {
        var jwt = Jwt.withTokenValue("sesion").subject(sujeto).header("alg", "RS256");
        if (perfil != null) {
            jwt.claim("perfil", perfil);
        }
        when(decoder.decode("sesion")).thenReturn(jwt.build());
    }
}
