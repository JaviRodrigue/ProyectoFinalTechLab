package com.techlab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.techlab.exception.ResourceNotFoundException;
import com.techlab.model.Categoria;
import com.techlab.repository.CategoriaRepository;
import com.techlab.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria crear(String nombre) {
        if (categoriaRepository.existsByNombre(nombre)) {
            throw new IllegalArgumentException("La categoría '" + nombre + "' ya existe");
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    public Categoria obtenerPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
    }

    public void eliminar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria", id));
        if (!productoRepository.findByCategoriaIdAndActivoTrue(id).isEmpty()) {
            throw new IllegalArgumentException("No se puede eliminar una categoría con productos asociados");
        }
        categoriaRepository.delete(categoria);
    }
}
