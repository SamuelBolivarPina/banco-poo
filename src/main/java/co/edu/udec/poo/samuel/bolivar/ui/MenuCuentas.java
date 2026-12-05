package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Cliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Cuenta;
import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.EstadoSolicitud;
import co.edu.udec.poo.samuel.bolivar.domain.model.SolicitudApertura;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAmortizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoCuenta;

import java.util.List;

/** Apertura de cuentas (solicitudes) y operaciones sobre cuentas. */
final class MenuCuentas extends MenuBase {

    MenuCuentas(Contexto ctx) {
        super(ctx);
    }

    @Override
    protected String titulo() {
        return "Solicitudes y cuentas";
    }

    @Override
    protected String[] opciones() {
        return new String[]{
                "Solicitar apertura de cuenta",
                "Listar solicitudes",
                "Procesar solicitud pendiente (verificar y aprobar/rechazar)",
                "Listar cuentas",
                "Ver detalle de una cuenta",
                "Depositar",
                "Retirar",
                "Actualizar saldo medio"
        };
    }

    @Override
    protected void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> solicitar();
            case 2 -> listarSolicitudes();
            case 3 -> procesar();
            case 4 -> Presentacion.listarCuentas(ctx.banco().getCuentas());
            case 5 -> Presentacion.detalleCuenta(elegirCuenta());
            case 6 -> depositar();
            case 7 -> retirar();
            case 8 -> actualizarSaldoMedio();
            default -> throw new IllegalStateException("Opción no válida.");
        }
    }

    private void solicitar() {
        Cliente cliente = Consola.elegir("Cliente", ctx.banco().getClientes(), Cliente::toString);
        TipoCuenta tipo = Consola.leerEnum("Tipo de cuenta", TipoCuenta.class);
        double monto = Consola.leerDecimal("Monto del depósito inicial", 0);
        Sucursal sucursal = Consola.elegir("Sucursal donde se presenta", ctx.banco().getSucursales(), Sucursal::toString);
        Empleado empleado = Consola.elegir("Empleado que atiende", ctx.banco().getEmpleados(), Empleado::toString);
        SolicitudApertura solicitud = cliente.solicitarApertura(tipo, monto, sucursal, empleado);
        Consola.println("Solicitud creada: " + solicitud);
    }

    private void listarSolicitudes() {
        List<SolicitudApertura> solicitudes = ctx.banco().getSolicitudes();
        if (solicitudes.isEmpty()) {
            Consola.println("(no hay solicitudes)");
            return;
        }
        solicitudes.forEach(s -> Consola.println(" - " + s));
    }

    private void procesar() {
        List<SolicitudApertura> pendientes = ctx.banco().getSolicitudes().stream()
                .filter(s -> s.getEstado() == EstadoSolicitud.PENDIENTE).toList();
        SolicitudApertura solicitud = Consola.elegir("Solicitud pendiente", pendientes, SolicitudApertura::toString);

        boolean verificada = solicitud.verificarIdentidad();
        Consola.println("Verificación de identidad: " + (verificada ? "CORRECTA" : "FALLIDA"));

        if (!Consola.confirmar("¿Aprobar la solicitud? (n = rechazarla)")) {
            solicitud.rechazar();
            Consola.println("Solicitud rechazada.");
            return;
        }
        Cuenta cuenta;
        if (solicitud.getTipoCuenta() == TipoCuenta.AHORRO) {
            TipoAmortizacion amortizacion = Consola.elegir("Tipo de amortización",
                    ctx.tiposAmortizacion(), TipoAmortizacion::toString);
            cuenta = solicitud.aprobar(amortizacion);
        } else {
            cuenta = solicitud.aprobar();
        }
        Consola.println("Solicitud aprobada. Cuenta creada con CCC " + cuenta.getCcc());
    }

    private void depositar() {
        Cuenta cuenta = elegirCuenta();
        cuenta.depositar(Consola.leerDecimal("Monto a depositar", 0.01));
        Consola.println("Saldo actual: " + Consola.dinero(cuenta.getSaldoActual())
                + " | saldo medio: " + Consola.dinero(cuenta.getSaldoMedio()));
    }

    private void retirar() {
        Cuenta cuenta = elegirCuenta();
        cuenta.retirar(Consola.leerDecimal("Monto a retirar", 0.01));
        Consola.println("Saldo actual: " + Consola.dinero(cuenta.getSaldoActual())
                + " | saldo medio: " + Consola.dinero(cuenta.getSaldoMedio()));
    }

    private void actualizarSaldoMedio() {
        Cuenta cuenta = elegirCuenta();
        cuenta.actualizarSaldoMedio();
        Consola.println("Saldo medio actualizado: " + Consola.dinero(cuenta.getSaldoMedio()));
    }

    private Cuenta elegirCuenta() {
        return Consola.elegir("Cuenta", ctx.banco().getCuentas(), Presentacion::lineaCuenta);
    }
}
