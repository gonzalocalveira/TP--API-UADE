package com.example.GestionDeCine.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.GestionDeCine.model.Pelicula;

/** DAO de Pelicula: el CRUD basico (save, findById, findAll, delete...) lo hereda de JpaRepository. */
@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Integer> {

    /** Cartelera: peliculas que tienen al menos una funcion desde la fecha indicada en adelante. */
    @Query("""
            select p from Pelicula p
            where exists (select f.id from Funcion f where f.pelicula = p and f.fechaFuncion >= :desde)
            order by p.nombre
            """)
    List<Pelicula> findConFuncionesDesde(LocalDate desde);
}
