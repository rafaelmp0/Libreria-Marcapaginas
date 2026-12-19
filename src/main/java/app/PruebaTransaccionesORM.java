package app;

import conexion.JpaUtil;
import dao.orm.LibroDAOOrm;
import dao.orm.SocioDAOOrm;
import dao.orm.TransaccionesORM;
import modelo.orm.LibroEntidad;
import modelo.orm.SocioEntidad;
import jakarta.persistence.PersistenceException;

public class PruebaTransaccionesORM {

    public static void main(String[] args) {

        LibroDAOOrm libros = new LibroDAOOrm();
        SocioDAOOrm socios = new SocioDAOOrm();

        try {


            System.out.println("--- PRUEBA DE COMMIT ---");

            int stockOrigen = libros.buscar(1).getStock();
            int stockDestino = libros.buscar(2).getStock();

            System.out.println("Stock inicial libro 1: " + stockOrigen);
            System.out.println("Stock inicial libro 2: " + stockDestino);

            libros.traspasarStock(1, 2, 2);

            int nuevoOrigen = libros.buscar(1).getStock();
            int nuevoDestino = libros.buscar(2).getStock();

            System.out.println("Stock final libro 1: " + nuevoOrigen);
            System.out.println("Stock final libro 2: " + nuevoDestino);

            if (nuevoOrigen == stockOrigen - 2
                    && nuevoDestino == stockDestino + 2) {
                System.out.println("Commit correcto");
            } else {
                throw new IllegalStateException("Commit incorrecto");
            }


            System.out.println("\n--- PRUEBA DE ROLLBACK ---");

            int stockAnterior = libros.buscar(1).getStock();

            try {
                TransaccionesORM.ejecutar(em -> {

                    LibroEntidad libro = em.find(LibroEntidad.class, 1);

                    libro.setStock(libro.getStock() + 10);

                    em.flush();

                    throw new RuntimeException("Error provocado");
                });

            } catch (RuntimeException e) {
                if (!"Error provocado".equals(e.getMessage())) {
                    throw e;
                }

                System.out.println("Error provocado correctamente");
            }

            int stockPosterior = libros.buscar(1).getStock();

            System.out.println("Stock anterior: " + stockAnterior);
            System.out.println("Stock posterior: " + stockPosterior);

            if (stockAnterior == stockPosterior) {
                System.out.println("Rollback correcto");
            } else {
                throw new IllegalStateException("Rollback incorrecto");
            }


            System.out.println("\n--- PRUEBA DE STOCK INSUFICIENTE ---");

            int origenAntes = libros.buscar(1).getStock();
            int destinoAntes = libros.buscar(2).getStock();

            try {
                libros.traspasarStock(1, 2, origenAntes + 1);
                throw new IllegalStateException("Se aceptó un stock insuficiente");

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }

            if (libros.buscar(1).getStock() == origenAntes
                    && libros.buscar(2).getStock() == destinoAntes) {
                System.out.println("Stock sin modificaciones");
            } else {
                throw new IllegalStateException("El stock ha cambiado");
            }


            System.out.println("\n--- PRUEBA DE CORREO DUPLICADO ---");

            String email = socios.buscar(1).getEmail();

            try {
                socios.insertar(
                        new SocioEntidad(null, "Socio de prueba", email, true)
                );

                throw new IllegalStateException("Se aceptó un correo duplicado");

            } catch (PersistenceException e) {
                System.out.println("Correo duplicado rechazado correctamente");
            }

        } finally {
            JpaUtil.cerrar();
        }
    }
}