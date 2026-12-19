package dao.orm;

import modelo.orm.LibroEntidad;
import conexion.JpaUtil;
import jakarta.persistence.*;
import java.util.List;

public class LibroDAOOrm {

    public List<LibroEntidad> listar() {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.createQuery(
                    "SELECT l FROM LibroEntidad l ORDER BY l.id",
                    LibroEntidad.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public LibroEntidad buscar(int id) {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.find(LibroEntidad.class, id);

        } finally {
            em.close();
        }
    }

    public void insertar(LibroEntidad nuevo) {
        TransaccionesORM.ejecutar(em -> {
            em.persist(nuevo);
            return null;
        });
    }

    public boolean actualizar(LibroEntidad actualizado) {
        return TransaccionesORM.ejecutar(em -> {

            LibroEntidad libro = em.find(
                    LibroEntidad.class, actualizado.getId());

            if (libro == null) {
                return false;
            }

            libro.setTitulo(actualizado.getTitulo());
            libro.setAutor(actualizado.getAutor());
            libro.setPrecio(actualizado.getPrecio());
            libro.setStock(actualizado.getStock());

            return true;
        });
    }

    public boolean eliminar(int id) {
        return TransaccionesORM.ejecutar(em -> {

            LibroEntidad libro = em.find(LibroEntidad.class, id);

            if (libro == null) {
                return false;
            }

            em.remove(libro);

            return true;
        });
    }

    public List<LibroEntidad> filtrar(int limite) {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.createQuery(
                            "SELECT l FROM LibroEntidad l " +
                                    "WHERE l.stock < :limite ORDER BY l.id",
                            LibroEntidad.class
                    ).setParameter("limite", limite)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public void traspasarStock(int origen, int destino, int cantidad) {

        TransaccionesORM.ejecutar(em -> {

            if (origen == destino) {
                throw new IllegalArgumentException(
                        "Los libros deben ser diferentes");
            }

            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser positiva");
            }

            LibroEntidad libroOrigen = em.find(
                    LibroEntidad.class, origen);

            LibroEntidad libroDestino = em.find(
                    LibroEntidad.class, destino);

            if (libroOrigen == null || libroDestino == null) {
                throw new IllegalArgumentException(
                        "Uno de los libros no existe");
            }

            if (libroOrigen.getStock() < cantidad) {
                throw new IllegalArgumentException(
                        "Stock insuficiente");
            }

            libroOrigen.setStock(libroOrigen.getStock() - cantidad);
            libroDestino.setStock(libroDestino.getStock() + cantidad);

            return null;
        });
    }
}