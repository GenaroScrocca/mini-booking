package com.integrador.minibooking.repository;

import com.integrador.minibooking.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Integer> {
    Optional<Ciudad> findFirstByNombreIgnoreCaseAndProvinciaIgnoreCaseAndPaisIgnoreCaseOrderById(
            String nombre, String provincia, String pais);
}
