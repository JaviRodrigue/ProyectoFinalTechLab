package com.techlab.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techlab.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByActivoTrue();

    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    List<Producto> findByStockLessThanEqualAndActivoTrue(Integer limite);

    List<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId);
}
