package ec.uce.agrovision.identidad.contract;

import ec.uce.agrovision.shared.domain.Rol;

public record SesionActual(String usuario, String correo, Rol rol, String perfil, String estado) {}
