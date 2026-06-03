package com.vetsystem.userservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserProfileService {

    private static final Logger log = LoggerFactory.getLogger(UserProfileService.class);
    private final UserProfileRepository repo;

    public UserProfileService(UserProfileRepository repo) { this.repo = repo; }

    public UserProfile create(UserProfile profile) {
        log.info("Creando perfil para authUserId: {} | rol: {}", profile.getAuthUserId(), profile.getRole());
        if (repo.existsByAuthUserId(profile.getAuthUserId())) {
            log.warn("Perfil ya existe para authUserId: {}", profile.getAuthUserId());
            throw new RuntimeException("Ya existe perfil para ese usuario");
        }
        UserProfile saved = repo.save(profile);
        log.info("Perfil creado — id: {} | nombre: {} {}", saved.getId(), saved.getNombres(), saved.getApellidos());
        return saved;
    }

    public UserProfile getById(Long id) {
        log.debug("Buscando perfil id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Perfil no encontrado — id: {}", id);
                    return new RuntimeException("Perfil no encontrado: " + id);
                });
    }

    public UserProfile getByAuthUserId(Long authUserId) {
        log.debug("Buscando perfil por authUserId: {}", authUserId);
        return repo.findByAuthUserId(authUserId)
                .orElseThrow(() -> {
                    log.warn("Perfil no encontrado para authUserId: {}", authUserId);
                    return new RuntimeException("Perfil no encontrado para authUserId: " + authUserId);
                });
    }

    public List<UserProfile> getByRole(UserProfile.Role role) {
        log.debug("Listando perfiles por rol: {}", role);
        return repo.findByRole(role);
    }

    public List<UserProfile> getAll() {
        log.debug("Listando todos los perfiles");
        return repo.findAll();
    }

    public UserProfile update(Long id, UserProfile updated) {
        log.info("Actualizando perfil id: {}", id);
        UserProfile existing = getById(id);
        existing.setNombres(updated.getNombres());
        existing.setApellidos(updated.getApellidos());
        existing.setTelefono(updated.getTelefono());
        existing.setDireccion(updated.getDireccion());
        existing.setEspecialidad(updated.getEspecialidad());
        UserProfile saved = repo.save(existing);
        log.info("Perfil actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Eliminando perfil id: {}", id);
        if (!repo.existsById(id)) {
            log.warn("Intento de eliminar perfil inexistente — id: {}", id);
            throw new RuntimeException("Perfil no encontrado: " + id);
        }
        repo.deleteById(id);
        log.info("Perfil eliminado — id: {}", id);
    }
}
