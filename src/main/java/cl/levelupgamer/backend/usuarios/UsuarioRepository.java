package cl.levelupgamer.backend.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);
    boolean existsByRunAndIdNot(String run, Long id);
    boolean existsByCorreoAndIdNot(String correo, Long id);

    @Query("select u.saldo from Usuario u where u.id = :id")
    Optional<Long> saldoDe(@Param("id") Long id);

    // Descuento atómico: solo se aplica si el saldo alcanza (devuelve 0 filas si no)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Usuario u set u.saldo = u.saldo - :monto where u.id = :id and u.saldo >= :monto")
    int descontarSaldo(@Param("id") Long id, @Param("monto") long monto);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Usuario u set u.saldo = u.saldo + :monto where u.id = :id")
    int acreditarSaldo(@Param("id") Long id, @Param("monto") long monto);

}
