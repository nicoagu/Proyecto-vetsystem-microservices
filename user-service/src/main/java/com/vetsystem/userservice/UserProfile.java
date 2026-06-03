package com.vetsystem.userservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "auth_user_id", unique = true, nullable = false)
    private Long authUserId;

    @NotBlank
    private String nombres;

    @NotBlank
    private String apellidos;

    @Pattern(regexp = "\\d{8,12}")
    private String telefono;

    private String direccion;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String especialidad; // solo para VETERINARIO

    public enum Role { ADMIN, VETERINARIO, RECEPCIONISTA, CLIENTE }

    public Long getId() { return id; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
}
