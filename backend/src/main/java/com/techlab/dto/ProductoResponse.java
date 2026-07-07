package com.techlab.dto;

import com.techlab.model.Producto;

import lombok.Data;

@Data
public class ProductoResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private Double precio;
    private Integer stock;
    private String imagenUrl;
    private String categoria;
    private Boolean activo;

    public static ProductoResponse fromEntity(Producto p) {
        ProductoResponse r = new ProductoResponse();
        r.setId(p.getId());
        r.setNombre(p.getNombre());
        r.setDescripcion(p.getDescripcion());
        r.setPrecio(p.getPrecio());
        r.setStock(p.getStock());
        r.setImagenUrl(p.getImagenUrl());
        r.setCategoria(p.getCategoria() != null ? p.getCategoria().getNombre() : null);
        r.setActivo(p.getActivo());
        return r;
    }
}
