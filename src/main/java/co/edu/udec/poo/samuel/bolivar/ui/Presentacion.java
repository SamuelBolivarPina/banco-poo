package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.Cliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Cuenta;
import co.edu.udec.poo.samuel.bolivar.domain.model.CuentaAhorro;
import co.edu.udec.poo.samuel.bolivar.domain.model.CuentaCorriente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.InformeSucursal;
import co.edu.udec.poo.samuel.bolivar.domain.model.Organizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.PersonaFisica;
import co.edu.udec.poo.samuel.bolivar.domain.model.Representante;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;

import java.util.List;

/**
 * Formato de texto para mostrar objetos del modelo en la consola.
 */
final class Presentacion {

    private Presentacion() {
    }

    static String lineaCuenta(Cuenta c) {
        return String.format("%s | %-9s | cliente %s | saldo %s | medio %s | abierta %s",
                c.getCcc(), c.getTipo(), c.getCliente().getCodigoIdentificacion(),
                Consola.dinero(c.getSaldoActual()), Consola.dinero(c.getSaldoMedio()),
                Consola.fecha(c.getFechaApertura()));
    }

    static void listarCuentas(List<? extends Cuenta> cuentas) {
        if (cuentas.isEmpty()) {
            Consola.println("(sin resultados)");
            return;
        }
        cuentas.forEach(c -> Consola.println(" - " + lineaCuenta(c)));
        Consola.println("Total: " + cuentas.size());
    }

    static void detalleCuenta(Cuenta c) {
        Consola.println("CCC:             " + c.getCcc());
        Consola.println("Tipo:            " + c.getTipo());
        Consola.println("Titular:         " + c.getCliente());
        Consola.println("Sucursal:        " + c.getSucursal());
        Consola.println("Fecha apertura:  " + Consola.fecha(c.getFechaApertura())
                + " (antigüedad: " + c.calcularAntiguedad() + " días)");
        Consola.println("Saldo actual:    " + Consola.dinero(c.getSaldoActual()));
        Consola.println("Saldo medio:     " + Consola.dinero(c.getSaldoMedio()));
        if (c instanceof CuentaCorriente) {
            Consola.println("Depósito mínimo: " + Consola.dinero(((CuentaCorriente) c).getDepositoMinimo()));
        } else if (c instanceof CuentaAhorro) {
            CuentaAhorro a = (CuentaAhorro) c;
            Consola.println("Amortización:    " + a.getTipoAmortizacion());
            Consola.println("Saldo mín. beneficios: " + Consola.dinero(a.getSaldoMinimoInicial())
                    + " -> beneficios " + (a.tieneBeneficios() ? "ACTIVOS" : "inactivos"));
            Consola.println("Intereses (sobre saldo medio): " + Consola.dinero(a.calcularIntereses()));
        }
    }

    static void detalleCliente(Cliente c) {
        Consola.println("Código:    " + c.getCodigoIdentificacion());
        Consola.println("Nombre:    " + c.getNombre());
        Consola.println("Dirección: " + c.getDireccion());
        Consola.println("Tipo:      " + c.getTipoCliente());
        if (c instanceof PersonaFisica) {
            PersonaFisica p = (PersonaFisica) c;
            Consola.println("Nacimiento: " + p.getFechaNacimiento() + " (" + p.getEdad() + " años)");
            Consola.println("Sexo:      " + p.getSexo());
            Consola.println("Empleado del banco: "
                    + (p.esEmpleadoDelBanco() ? p.getEmpleado().toString() : "no"));
        } else if (c instanceof Organizacion) {
            Organizacion o = (Organizacion) c;
            Consola.println("Tipo de organización: " + o.getTipo());
            Consola.println("Cantidad de empleados: " + o.getCantidadEmpleados());
            Consola.println("Representantes:");
            for (Representante r : o.getRepresentantes()) {
                Consola.println("  - " + r);
            }
        }
        Consola.println("Cuentas (" + c.getCuentas().size() + "):");
        c.getCuentas().forEach(cu -> Consola.println("  - " + lineaCuenta(cu)));
    }

    static void detalleSucursal(Sucursal s) {
        Consola.println("Número:        " + s.getIdSucursal());
        Consola.println("Nombre:        " + s.getNombre());
        Consola.println("Dirección:     " + s.getDireccion());
        Consola.println("Código postal: " + s.getCodigoPostal());
        Consola.println("Ciudad:        " + s.getCiudad());
        Consola.println("Director:      " + (s.getDirector() == null ? "(sin asignar)" : s.getDirector()));
        Consola.println("Empleados:     " + s.getEmpleados().size());
        s.getEmpleados().forEach(e -> Consola.println("  - " + e));
        Consola.println("Cuentas:       " + s.getCuentas().size());
        Consola.println("Solicitudes:   " + s.getSolicitudes().size());
    }

    static void detalleEmpleado(Empleado e) {
        Consola.println("DNI:        " + e.getDni());
        Consola.println("Nombre:     " + e.getNombre());
        Consola.println("Nacimiento: " + e.getFechaNacimiento() + " | Sexo: " + e.getSexo());
        Consola.println("Sucursal:   " + (e.getSucursal() == null ? "(sin sucursal)" : e.getSucursal()));
        Consola.println("Director de: " + (e.esDirector() ? e.getSucursalQueDirige() : "no"));
        Consola.println("Cliente (persona física): "
                + (e.getPersonaFisica() == null ? "no" : e.getPersonaFisica()));
        Consola.println("Usuario:    " + (e.getUsuario() == null ? "no" : e.getUsuario()));
    }

    static void detalleInforme(InformeSucursal i) {
        Consola.println("Sucursal:            " + i.getSucursal());
        Consola.println("Periodo:             " + i.getPeriodoInicio() + " a " + i.getPeriodoFin());
        Consola.println("Cuentas abiertas:    " + i.getCuentasAbiertas());
        Consola.println("Saldo medio:         " + Consola.dinero(i.getSaldoMedio()));
        Consola.println("Beneficios generados: " + Consola.dinero(i.getBeneficiosGenerados()));
    }
}
