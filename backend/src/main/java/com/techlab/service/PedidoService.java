package com.techlab.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techlab.dto.PedidoRequest;
import com.techlab.dto.PedidoResponse;
import com.techlab.enums.EstadoPedido;
import com.techlab.exception.ResourceNotFoundException;
import com.techlab.exception.StockInsuficienteException;
import com.techlab.model.LineaPedido;
import com.techlab.model.Pedido;
import com.techlab.model.Producto;
import com.techlab.model.Usuario;
import com.techlab.repository.PedidoRepository;
import com.techlab.repository.ProductoRepository;
import com.techlab.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public PedidoResponse crear(PedidoRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", usuarioId));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setLineas(new ArrayList<>());

        double total = 0;

        for (PedidoRequest.LineaPedidoRequest lineaReq : request.getProductos()) {
            Producto producto = productoRepository.findById(lineaReq.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", lineaReq.getProductoId()));

            if (!producto.getActivo()) {
                throw new IllegalArgumentException("El producto '" + producto.getNombre() + "' no está disponible");
            }

            if (lineaReq.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0 para '" + producto.getNombre() + "'");
            }

            if (producto.getStock() < lineaReq.getCantidad()) {
                throw new StockInsuficienteException(
                        producto.getNombre(), producto.getStock(), lineaReq.getCantidad());
            }

            LineaPedido linea = new LineaPedido();
            linea.setPedido(pedido);
            linea.setProducto(producto);
            linea.setCantidad(lineaReq.getCantidad());
            linea.setPrecioUnitario(producto.getPrecio());

            pedido.getLineas().add(linea);
            total += producto.getPrecio() * lineaReq.getCantidad();
        }

        pedido.setTotal(total);
        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse confirmar(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", pedidoId));

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalArgumentException("Solo se pueden confirmar pedidos en estado PENDIENTE");
        }

        for (LineaPedido linea : pedido.getLineas()) {
            Producto producto = linea.getProducto();
            if (producto.getStock() < linea.getCantidad()) {
                throw new StockInsuficienteException(
                        producto.getNombre(), producto.getStock(), linea.getCantidad());
            }
            producto.setStock(producto.getStock() - linea.getCantidad());
        }

        pedido.setEstado(EstadoPedido.CONFIRMADO);
        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    private static final Map<EstadoPedido, Set<EstadoPedido>> TRANSICIONES_VALIDAS = Map.of(
            EstadoPedido.PENDIENTE, Set.of(EstadoPedido.CONFIRMADO, EstadoPedido.CANCELADO),
            EstadoPedido.CONFIRMADO, Set.of(EstadoPedido.ENVIADO, EstadoPedido.CANCELADO),
            EstadoPedido.ENVIADO, Set.of(EstadoPedido.ENTREGADO),
            EstadoPedido.ENTREGADO, Set.of(),
            EstadoPedido.CANCELADO, Set.of()
    );

    @Transactional
    public PedidoResponse actualizarEstado(Long pedidoId, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", pedidoId));

        Set<EstadoPedido> permitidos = TRANSICIONES_VALIDAS.get(pedido.getEstado());
        if (permitidos == null || !permitidos.contains(nuevoEstado)) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el estado de " + pedido.getEstado() + " a " + nuevoEstado);
        }

        if (nuevoEstado == EstadoPedido.CANCELADO && pedido.getEstado() == EstadoPedido.CONFIRMADO) {
            for (LineaPedido linea : pedido.getLineas()) {
                Producto producto = linea.getProducto();
                producto.setStock(producto.getStock() + linea.getCantidad());
            }
        }

        pedido.setEstado(nuevoEstado);
        return PedidoResponse.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", pedidoId));
        return PedidoResponse.fromEntity(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(PedidoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaDesc().stream()
                .map(PedidoResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
