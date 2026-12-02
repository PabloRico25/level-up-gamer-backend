package cl.levelupgamer.backend.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SaldoServiceTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final SaldoService servicio = new SaldoService(usuarios);

    @Test
    void consultaElSaldoDelUsuario() {
        when(usuarios.saldoDe(1L)).thenReturn(Optional.of(50000L));
        assertEquals(50000L, servicio.consultar(1L));
    }

    @Test
    void recargaSumaElMontoYDevuelveElSaldoNuevo() {
        when(usuarios.saldoDe(1L)).thenReturn(Optional.of(50000L), Optional.of(80000L));
        assertEquals(80000L, servicio.recargar(1L, 30000L));
        verify(usuarios).acreditarSaldo(1L, 30000L);
    }

    @Test
    void recargaRechazaMontosFueraDeRango() {
        for (long monto : new long[]{0L, -5L, SaldoService.RECARGA_MAXIMA + 1}) {
            ResponseStatusException error = assertThrows(ResponseStatusException.class,
                    () -> servicio.recargar(1L, monto));
            assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        }
        verify(usuarios, never()).acreditarSaldo(1L, 0L);
    }

    @Test
    void recargaRechazaSiElSaldoSuperaElMaximo() {
        when(usuarios.saldoDe(1L)).thenReturn(Optional.of(SaldoService.RECARGA_MAXIMA));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> servicio.recargar(1L, 1L));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void cobrarDescuentaCuandoElSaldoAlcanza() {
        when(usuarios.descontarSaldo(1L, 40000L)).thenReturn(1);
        servicio.cobrar(1L, 40000L);
        verify(usuarios).descontarSaldo(1L, 40000L);
    }

    @Test
    void cobrarSinSaldoSuficienteResponde402() {
        when(usuarios.descontarSaldo(1L, 90000L)).thenReturn(0);
        when(usuarios.saldoDe(1L)).thenReturn(Optional.of(50000L));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> servicio.cobrar(1L, 90000L));
        assertEquals(HttpStatus.PAYMENT_REQUIRED, error.getStatusCode());
    }
}
