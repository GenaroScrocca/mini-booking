package com.integrador.minibooking.repository;

import com.integrador.minibooking.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    Optional<Categoria> findFirstByTituloIgnoreCaseOrderById(String titulo);
}
