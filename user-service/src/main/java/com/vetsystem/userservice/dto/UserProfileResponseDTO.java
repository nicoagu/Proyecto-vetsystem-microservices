package com.vetsystem.userservice.dto;

import com.vetsystem.userservice.UserProfile;

public record UserProfileResponseDTO(
    Long id,
    Long authUserId,
    String nombres,
    String apellidos,
    String telefono,
    String direccion,
    UserProfile.Role role,
    String especialidad,
    String nombreCompleto
) {
    public static UserProfileResponseDTO from(UserProfile p) {
        return new UserProfileResponseDTO(p.getId(), p.getAuthUserId(),
            p.getNombres(), p.getApellidos(), p.getTelefono(),
            p.getDireccion(), p.getRole(), p.getEspecialidad(),
            p.getNombres() + " " + p.getApellidos());
    }
}
