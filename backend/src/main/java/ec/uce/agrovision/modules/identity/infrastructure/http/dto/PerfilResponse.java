package ec.uce.agrovision.modules.identity.infrastructure.http.dto;
public sealed interface PerfilResponse {
    record Agricultor(String nombre, String telefono, String canton, String tipo) implements PerfilResponse {}
    record Comerciante(String nombre, String telefono, String canton, String ruc) implements PerfilResponse {}
    record Tecnico(String nombre, String telefono, String canton) implements PerfilResponse {}
}
