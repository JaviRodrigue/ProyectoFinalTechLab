package com.techlab.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.techlab.model.Pedido;

import lombok.Data;

@Data
public class PedidoResponse {
    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;
    private LocalDateTime fecha;
    private String estado;
    private Double total;
    private List<LineaResponse> lineas;

    @Data
    public static class LineaResponse {
        private Long productoId;
        private String productoNombre;
        private Double precioUnitario;
        private Integer cantidad;
        private Double subtotal;
    }

    public static PedidoResponse fromEntity(Pedido p) {
        PedidoResponse r = new PedidoResponse();
        r.setId(p.getId());
        r.setUsuarioId(p.getUsuario().getId());
        r.setUsuarioNombre(p.getUsuario().getNombre());
        r.setUsuarioEmail(p.getUsuario().getEmail());
        r.setFecha(p.getFecha());
        r.setEstado(p.getEstado().name());
        r.setTotal(p.getTotal());
        r.setLineas(p.getLineas().stream().map(l -> {
            LineaResponse lr = new LineaResponse();
            lr.setProductoId(l.getProducto().getId());
            lr.setProductoNombre(l.getProducto().getNombre());
            lr.setPrecioUnitario(l.getPrecioUnitario());
            lr.setCantidad(l.getCantidad());
            lr.setSubtotal(l.getSubtotal());
            return lr;
        }).collect(Collectors.toList()));
        return r;
    }
}
