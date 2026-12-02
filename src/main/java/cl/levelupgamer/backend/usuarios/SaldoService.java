package cl.levelupgamer.backend.usuarios;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// Saldo simulado del usuario (pago académico: no hay pasarela de pago real)
@Service
@RequiredArgsConstructor
public class SaldoService {

    public static final long RECARGA_MAXIMA = 10_000_000L;

    private final UsuarioRepository usuarios;

    @Transactional(readOnly = true)
    public long consultar(Long usuarioId) {
        return usuarios.saldoDe(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    @Transactional
    public long recargar(Long usuarioId, long monto) {
        if (monto < 1 || monto > RECARGA_MAXIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El monto debe estar entre 1 y " + RECARGA_MAXIMA + " pesos");
        }
        long saldoActual = consultar(usuarioId);
        if (saldoActual + monto > RECARGA_MAXIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El saldo no puede superar " + RECARGA_MAXIMA + " pesos");
        }
        usuarios.acreditarSaldo(usuarioId, monto);
        return consultar(usuarioId);
    }

    // Debe ejecutarse dentro de la transacción de la compra: si falta saldo, se revierte todo
    @Transactional(propagation = Propagation.MANDATORY)
    public void cobrar(Long usuarioId, long monto) {
        if (monto <= 0) {
            return;
        }
        if (usuarios.descontarSaldo(usuarioId, monto) == 0) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED,
                    "Saldo insuficiente: el total es $" + monto + " y tu saldo es $" + consultar(usuarioId));
        }
    }
}
