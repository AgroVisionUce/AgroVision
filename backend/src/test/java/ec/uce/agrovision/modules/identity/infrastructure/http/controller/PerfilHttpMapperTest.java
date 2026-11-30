package ec.uce.agrovision.modules.identity.infrastructure.http.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import ec.uce.agrovision.modules.identity.domain.model.Canton;
import ec.uce.agrovision.modules.identity.domain.valueobject.DatosPerfil;
import org.junit.jupiter.api.Test;

class PerfilHttpMapperTest {
    @Test
    void conservaJsonTecnicoSinExponerObjetosDeValor() throws Exception {
        var tecnico = new DatosPerfil.PerfilTecnico("Técnico de prueba", "0991234567", Canton.SAN_PEDRO_DE_HUACA);
        var json = new ObjectMapper();
        var esperado = json.readTree("""
                {"nombre":"Técnico de prueba","telefono":"0991234567","canton":"SAN_PEDRO_DE_HUACA"}
                """ );
        assertEquals(esperado, json.valueToTree(PerfilHttpMapper.desde(tecnico)));
    }
}
