package conexion;

import jakarta.persistence.*;
import java.util.Map;

public final class JpaUtil {

    private static EntityManagerFactory factoria;

    private JpaUtil() {}

    public static synchronized EntityManager abrir() {

        if (factoria == null || !factoria.isOpen()) {

            String password = System.getenv("LIBRERIA_DB_PASSWORD");

            if (password == null || password.isBlank()) {
                throw new IllegalStateException(
                        "Falta la contraseña de la base de datos");
            }

            Map<String, Object> propiedades = Map.of(
                    "jakarta.persistence.jdbc.password", password
            );

            factoria = Persistence.createEntityManagerFactory(
                    "libreriaPU", propiedades
            );
        }

        return factoria.createEntityManager();
    }

    public static synchronized void cerrar() {

        if (factoria != null && factoria.isOpen()) {
            factoria.close();
        }

        factoria = null;
    }
}