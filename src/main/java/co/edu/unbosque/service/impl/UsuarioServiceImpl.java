package co.edu.unbosque.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

import co.edu.unbosque.utils.GenericServiceImpl;
import co.edu.unbosque.entity.Usuario;
import co.edu.unbosque.service.api.UsuarioServiceAPI;
import co.edu.unbosque.repository.UsuarioRepository;

@Service
public class UsuarioServiceImpl extends GenericServiceImpl<Usuario, Long> implements UsuarioServiceAPI {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public CrudRepository<Usuario, Long> getDao() {
        return usuarioRepository;
    }

    public Usuario validateCredentials(String correoUsuario, String claveUsuario) {
        List<Usuario> resultList = new ArrayList<>();
        usuarioRepository.findAll().forEach(resultList::add);

        Usuario usuario = resultList.stream()
                .filter(u -> correoUsuario.equals(u.getCorreoUsuario()))
                .findFirst()
                .orElse(null);

        if (usuario != null) {
            String hashedInput = hashSha1(claveUsuario);
            if (hashedInput.equals(usuario.getClaveUsrio())) {
                return usuario;
            }
        }
        return null;
    }

    public Usuario register(Usuario modeloUsuario) {
        modeloUsuario.setClaveUsrio(hashSha1(modeloUsuario.getClaveUsrio()));
        modeloUsuario.setFchaUltmaClave(new Date());
        modeloUsuario.setIdTipoUsuario(1L);
        modeloUsuario.setLoginUsrio("Usuario");
        return usuarioRepository.save(modeloUsuario);
    }

    public String hashSha1(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not available", e);
        }
    }

    @Override
    public Usuario update(Usuario usuario) {
        Usuario existente = usuarioRepository.findById(usuario.getId()).orElse(null);
        if (existente != null) {
            // Actualizar solo los campos permitidos
        	existente.setIntentos(usuario.getIntentos());
            existente.setLoginUsrio(usuario.getLoginUsrio());
            existente.setCorreoUsuario(usuario.getCorreoUsuario());
            existente.setIdTipoUsuario(usuario.getIdTipoUsuario());
            existente.setEstado(usuario.getEstado());
            
            // No actualizar campos sensibles aquí
            // La contraseña se actualiza en changePassword
            // Los intentos se manejan en validateCredentials
            return usuarioRepository.save(existente);
        }
        return null;
    }

    @Override
    public void changePassword(Long id, String nuevaContrasena) {
        List<Usuario> usuarios = new ArrayList<>();
        usuarioRepository.findAll().forEach(usuarios::add);

        Usuario existente = usuarios.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (existente != null) {
            existente.setClaveUsrio(hashSha1(nuevaContrasena));
            existente.setFchaUltmaClave(new Date());
            usuarioRepository.save(existente);
        }
    }

    // 🔍 Nuevo método: Buscar usuario por correo electrónico
    public Usuario findByCorreoUsuario(String correo) {
        List<Usuario> usuarios = new ArrayList<>();
        usuarioRepository.findAll().forEach(usuarios::add);

        return usuarios.stream()
                .filter(u -> u.getCorreoUsuario().equalsIgnoreCase(correo))
                .findFirst()
                .orElse(null);
    }
}
