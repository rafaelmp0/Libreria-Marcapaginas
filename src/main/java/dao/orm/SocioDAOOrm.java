package dao.orm;

import modelo.orm.SocioEntidad;
import conexion.JpaUtil;
import jakarta.persistence.*;
import java.util.List;

public class SocioDAOOrm {

    public List<SocioEntidad> listar() {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.createQuery(
                    "SELECT s FROM SocioEntidad s ORDER BY s.id",
                    SocioEntidad.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public SocioEntidad buscar(int id) {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.find(SocioEntidad.class, id);

        } finally {
            em.close();
        }
    }

    public void insertar(SocioEntidad nuevo) {
        TransaccionesORM.ejecutar(em -> {
            em.persist(nuevo);
            return null;
        });
    }

    public boolean actualizar(SocioEntidad actualizado) {
        return TransaccionesORM.ejecutar(em -> {

            SocioEntidad socio = em.find(
                    SocioEntidad.class, actualizado.getId());

            if (socio == null) {
                return false;
            }

            socio.setNombre(actualizado.getNombre());
            socio.setEmail(actualizado.getEmail());
            socio.setActivo(actualizado.isActivo());

            return true;
        });
    }

    public boolean eliminar(int id) {
        return TransaccionesORM.ejecutar(em -> {

            SocioEntidad socio = em.find(SocioEntidad.class, id);

            if (socio == null) {
                return false;
            }

            em.remove(socio);

            return true;
        });
    }

    public List<SocioEntidad> filtrar(String texto) {
        EntityManager em = JpaUtil.abrir();

        try {
            return em.createQuery(
                            "SELECT s FROM SocioEntidad s " +
                                    "WHERE LOWER(s.nombre) LIKE LOWER(:texto) ORDER BY s.id",
                            SocioEntidad.class
                    ).setParameter("texto", "%" + texto + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }
}