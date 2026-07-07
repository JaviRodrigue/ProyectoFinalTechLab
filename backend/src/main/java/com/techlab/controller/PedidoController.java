package com.techlab.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techlab.dto.EstadoRequest;
import com.techlab.dto.PedidoRequest;
import com.techlab.dto.PedidoResponse;
import com.techlab.enums.EstadoPedido;
import com.techlab.model.Usuario;
import com.techlab.service.PedidoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request,
                                                 @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crear(request, usuario.getId()));
    }

    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResponse>> misPedidos(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(pedidoService.listarPorUsuario(usuario.getId()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPorId(@PathVariable Long id,
                                                        @AuthenticationPrincipal Usuario usuario) {
        PedidoResponse pedido = pedidoService.obtenerPorId(id);
        if (!usuario.getRole().name().equals("ADMIN") && !pedido.getUsuarioId().equals(usuario.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("No tienes permiso para ver este pedido");
        }
        return ResponseEntity.ok(pedido);
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(@PathVariable Long id,
                                                     @AuthenticationPrincipal Usuario usuario) {
        PedidoResponse pedido = pedidoService.obtenerPorId(id);
        if (!pedido.getUsuarioId().equals(usuario.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("No puedes confirmar un pedido que no te pertenece");
        }
        return ResponseEntity.ok(pedidoService.confirmar(id));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoResponse> actualizarEstado(@PathVariable Long id,
                                                            @Valid @RequestBody EstadoRequest request) {
        EstadoPedido nuevoEstado = EstadoPedido.valueOf(request.getEstado().toUpperCase());
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, nuevoEstado));
    }
}
