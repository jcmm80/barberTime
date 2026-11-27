package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.UsuarioDTO;
import com.BarberTime.BarberTime.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*") // Permite peticiones desde cualquier frontend
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Endpoint de Login
    // Ejemplo: POST /api/usuarios/login?login=admin&password=123
    @PostMapping("/login")
    public ResponseEntity<UsuarioDTO.Response> login(
            @RequestParam String login,
            @RequestParam String password) {

        UsuarioDTO.Response response = usuarioService.login(login, password);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PostMapping("/login-rapido")
    public ResponseEntity<UsuarioDTO.Response> loginRapido(@RequestParam String email) {
        return ResponseEntity.ok(usuarioService.loginRapido(email));
    }

}