package com.BarberTime.BarberTime.controller;

import com.BarberTime.BarberTime.dto.ClienteDTO;
import com.BarberTime.BarberTime.services.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteDTO.Response> crear(@RequestBody ClienteDTO.Request request) {
        // HttpStatus.CREATED (201) es el estándar para creaciones exitosas
        return new ResponseEntity<>(clienteService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO.Response>> obtenerTodos() {
        return ResponseEntity.ok(clienteService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO.Response> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.obtenerPorId(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ClienteDTO.Response>> buscarPorApellido(@RequestParam String apellido) {
        return ResponseEntity.ok(clienteService.buscarPorApellido(apellido));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO.Response> actualizar(
            @PathVariable Long id,
            @RequestBody ClienteDTO.Request request) {
        return ResponseEntity.ok(clienteService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        // HttpStatus.NO_CONTENT (204) es el estándar para borrados exitosos sin cuerpo de respuesta
        return ResponseEntity.noContent().build();
    }
}