package cl.levelupgamer.backend.usuarios;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/saldo")
@RequiredArgsConstructor
@Tag(name = "Saldo", description = "Saldo simulado del usuario autenticado para pagar sus compras")
public class SaldoController {

    private final SaldoService saldoService;
    private final UsuarioRepository usuarioRepository;

    public record SaldoResponse(long saldo) {}

    public record RecargaRequest(@NotNull Long monto) {}

    @Operation(summary = "Consultar el saldo",
            security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saldo entregado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo clientes y administradores compran")
    })
    @GetMapping
    public SaldoResponse consultar(@AuthenticationPrincipal Jwt jwt) {
        return new SaldoResponse(saldoService.consultar(idDe(jwt)));
    }

    @Operation(summary = "Agregar saldo",
            description = "Suma un monto entero en pesos (1 a 10.000.000) al saldo simulado",
            security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saldo actualizado"),
            @ApiResponse(responseCode = "400", description = "Monto fuera de rango"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo clientes y administradores compran")
    })
    @PostMapping("/recarga")
    public SaldoResponse recargar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecargaRequest solicitud) {
        return new SaldoResponse(saldoService.recargar(idDe(jwt), solicitud.monto()));
    }

    private Long idDe(Jwt jwt) {
        return usuarioRepository.findByCorreo(jwt.getSubject())
                .map(Usuario::getId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }
}
