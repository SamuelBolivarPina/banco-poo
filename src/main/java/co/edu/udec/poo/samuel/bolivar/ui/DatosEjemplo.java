package co.edu.udec.poo.samuel.bolivar.ui;

import co.edu.udec.poo.samuel.bolivar.domain.model.AmbitoNormativa;
import co.edu.udec.poo.samuel.bolivar.domain.model.Auditoria;
import co.edu.udec.poo.samuel.bolivar.domain.model.Banco;
import co.edu.udec.poo.samuel.bolivar.domain.model.Cliente;
import co.edu.udec.poo.samuel.bolivar.domain.model.Cuenta;
import co.edu.udec.poo.samuel.bolivar.domain.model.Empleado;
import co.edu.udec.poo.samuel.bolivar.domain.model.Normativa;
import co.edu.udec.poo.samuel.bolivar.domain.model.OrigenPolitica;
import co.edu.udec.poo.samuel.bolivar.domain.model.Organizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.Permiso;
import co.edu.udec.poo.samuel.bolivar.domain.model.PersonaFisica;
import co.edu.udec.poo.samuel.bolivar.domain.model.Representante;
import co.edu.udec.poo.samuel.bolivar.domain.model.Rol;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sexo;
import co.edu.udec.poo.samuel.bolivar.domain.model.SolicitudApertura;
import co.edu.udec.poo.samuel.bolivar.domain.model.Sucursal;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAmortizacion;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoAuditoria;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoCuenta;
import co.edu.udec.poo.samuel.bolivar.domain.model.TipoOrganizacion;

import java.time.LocalDate;

/**
 * Carga un conjunto de datos de ejemplo para probar la aplicación sin escribir todo a mano.
 */
final class DatosEjemplo {

    private DatosEjemplo() {
    }

    static void cargar(Contexto ctx) {
        Banco banco = ctx.banco();
        if (banco.buscarSucursal("S001").isPresent()) {
            throw new IllegalStateException("Los datos de ejemplo ya fueron cargados.");
        }

        // Seguridad
        Permiso consultarCuentas = new Permiso("cuentas", "consultar");
        Permiso aprobarCuentas = new Permiso("cuentas", "aprobar");
        Permiso consultarClientes = new Permiso("clientes", "consultar");
        ctx.agregarPermiso(consultarCuentas);
        ctx.agregarPermiso(aprobarCuentas);
        ctx.agregarPermiso(consultarClientes);
        Rol cajero = new Rol("Cajero");
        cajero.agregarPermiso(consultarCuentas);
        cajero.agregarPermiso(consultarClientes);
        Rol director = new Rol("Director");
        director.agregarPermiso(consultarCuentas);
        director.agregarPermiso(aprobarCuentas);
        director.agregarPermiso(consultarClientes);
        ctx.agregarRol(cajero);
        ctx.agregarRol(director);

        // Políticas de amortización
        TipoAmortizacion interna = new TipoAmortizacion("AM-01", "Interna estándar", 3.5,
                OrigenPolitica.INTERNA, LocalDate.of(2020, 1, 1), null);
        TipoAmortizacion gubernamental = new TipoAmortizacion("AM-02", "Fomento al ahorro", 2.0,
                OrigenPolitica.GUBERNAMENTAL, LocalDate.of(2021, 1, 1), LocalDate.of(2030, 12, 31));
        ctx.agregarTipoAmortizacion(interna);
        ctx.agregarTipoAmortizacion(gubernamental);

        // Sucursales
        Sucursal centro = banco.crearSucursal("S001", "Centro", "Calle del Reloj 10", "130001", "Cartagena");
        Sucursal bocagrande = banco.crearSucursal("S002", "Bocagrande", "Av. San Martín 5-20", "130001", "Cartagena");
        Sucursal norte = banco.crearSucursal("S003", "Norte", "Cra. 51B 80-15", "080001", "Barranquilla");

        // Empleados
        Empleado ana = new Empleado("E-1001", "Ana Pérez", LocalDate.of(1985, 4, 12), Sexo.FEMENINO);
        Empleado carlos = new Empleado("E-1002", "Carlos Gómez", LocalDate.of(1979, 9, 30), Sexo.MASCULINO);
        Empleado lucia = new Empleado("E-1003", "Lucía Torres", LocalDate.of(1992, 1, 5), Sexo.FEMENINO);
        Empleado mario = new Empleado("E-1004", "Mario Díaz", LocalDate.of(1990, 7, 21), Sexo.MASCULINO);
        banco.contratarEmpleado(ana);
        banco.contratarEmpleado(carlos);
        banco.contratarEmpleado(lucia);
        banco.contratarEmpleado(mario);
        ana.asignarASucursal(centro);
        mario.asignarASucursal(centro);
        carlos.asignarASucursal(bocagrande);
        centro.asignarDirector(ana);
        bocagrande.asignarDirector(carlos);
        // Lucía queda sin sucursal; la sucursal Norte queda sin director (se puede asignar desde el menú).

        ana.crearUsuario("aperez", "1234").agregarRol(director);
        mario.crearUsuario("mdiaz", "abcd").agregarRol(cajero);

        // Clientes
        PersonaFisica pAna = persona("P-001", "Ana Pérez", "Barrio Manga 12", LocalDate.of(1985, 4, 12), Sexo.FEMENINO);
        PersonaFisica pPedro = persona("P-002", "Pedro Ruiz", "Calle 30 #4-18", LocalDate.of(1975, 11, 2), Sexo.MASCULINO);
        PersonaFisica pCarlos = persona("P-003", "Carlos Gómez", "Crespo Av. 2", LocalDate.of(1979, 9, 30), Sexo.MASCULINO);
        PersonaFisica pLaura = persona("P-004", "Laura Vega", "Getsemaní 7-3", LocalDate.of(2000, 3, 18), Sexo.FEMENINO);
        for (PersonaFisica p : new PersonaFisica[]{pAna, pPedro, pCarlos, pLaura}) {
            banco.registrarCliente(p);
        }
        ana.vincularPersonaFisica(pAna);
        carlos.vincularPersonaFisica(pCarlos);

        Organizacion constructora = organizacion("O-001", "Constructora Caribe S.A.", "Zona Industrial 1",
                TipoOrganizacion.EMPRESA, 800, new Representante("R-100", "Julián Mora", true));
        Organizacion alcaldia = organizacion("O-002", "Alcaldía Distrital", "Plaza de la Aduana",
                TipoOrganizacion.INSTITUCION_PUBLICA, 300, new Representante("R-200", "Marta Silva", true));
        alcaldia.agregarRepresentante(new Representante("R-201", "Hugo Peña", false));
        Organizacion comercial = organizacion("O-003", "Comercial Sol", "Av. Pedro de Heredia 45",
                TipoOrganizacion.EMPRESA, 520, new Representante("R-300", "Rosa León", true));
        banco.registrarCliente(constructora);
        banco.registrarCliente(alcaldia);
        banco.registrarCliente(comercial);

        // Cuentas (solicitud -> aprobación)
        Cuenta ahorroAna = abrir(pAna, TipoCuenta.AHORRO, 1_500_000, centro, mario, LocalDate.of(2021, 3, 15), interna);
        abrir(pAna, TipoCuenta.CORRIENTE, 400_000, centro, mario, LocalDate.of(2022, 6, 1), null);
        Cuenta corrientePedro = abrir(pPedro, TipoCuenta.CORRIENTE, 250_000, centro, ana, LocalDate.of(2023, 2, 10), null);
        abrir(pPedro, TipoCuenta.AHORRO, 80_000, centro, ana, LocalDate.of(2024, 5, 20), gubernamental);
        abrir(pCarlos, TipoCuenta.AHORRO, 600_000, bocagrande, carlos, LocalDate.of(2020, 11, 5), interna);
        abrir(pCarlos, TipoCuenta.CORRIENTE, 300_000, bocagrande, carlos, LocalDate.of(2023, 8, 8), null);
        abrir(pLaura, TipoCuenta.CORRIENTE, 120_000, bocagrande, carlos, LocalDate.of(2025, 1, 12), null);
        Cuenta corrienteConstructora = abrir(constructora, TipoCuenta.CORRIENTE, 25_000_000, centro, ana,
                LocalDate.of(2019, 9, 1), null);
        abrir(constructora, TipoCuenta.AHORRO, 10_000_000, centro, ana, LocalDate.of(2022, 1, 10), interna);
        abrir(alcaldia, TipoCuenta.CORRIENTE, 5_000_000, bocagrande, carlos, LocalDate.of(2021, 7, 7), null);
        abrir(alcaldia, TipoCuenta.AHORRO, 2_000_000, bocagrande, carlos, LocalDate.of(2023, 3, 3), gubernamental);
        abrir(comercial, TipoCuenta.CORRIENTE, 900_000, bocagrande, carlos, LocalDate.of(2024, 10, 10), null);

        // Movimientos para que el saldo medio difiera del saldo actual
        ahorroAna.retirar(300_000);
        corrientePedro.depositar(100_000);
        corrienteConstructora.retirar(5_000_000);

        // Normativas y auditorías
        Normativa apertura = new Normativa("N-01", "Reglamento de apertura de cuentas", AmbitoNormativa.APERTURA_CUENTAS);
        Normativa datos = new Normativa("N-02", "Protección de datos personales", AmbitoNormativa.DATOS_PERSONALES);
        Normativa blanqueo = new Normativa("N-03", "Prevención de blanqueo de capitales", AmbitoNormativa.BLANQUEO_CAPITALES);
        ctx.agregarNormativa(apertura);
        ctx.agregarNormativa(datos);
        ctx.agregarNormativa(blanqueo);
        Auditoria interna1 = banco.registrarAuditoria(LocalDate.of(2025, 6, 15), TipoAuditoria.INTERNA,
                "Equipo de control interno", "Sin hallazgos relevantes en apertura de cuentas");
        interna1.agregarNormativa(apertura);
        Auditoria externa1 = banco.registrarAuditoria(LocalDate.of(2025, 11, 20), TipoAuditoria.EXTERNA,
                "Auditores Asociados S.A.", "Se recomienda reforzar el control de datos personales");
        externa1.agregarNormativa(datos);
        externa1.agregarNormativa(blanqueo);
    }

    private static PersonaFisica persona(String codigo, String nombre, String direccion, LocalDate nacimiento, Sexo sexo) {
        return new PersonaFisica(codigo, nombre, direccion, nacimiento, sexo);
    }

    private static Organizacion organizacion(String codigo, String nombre, String direccion,
                                             TipoOrganizacion tipo, int empleados, Representante principal) {
        Organizacion org = new Organizacion(codigo, nombre, direccion, tipo, empleados);
        org.agregarRepresentante(principal);
        return org;
    }

    private static Cuenta abrir(Cliente cliente, TipoCuenta tipo, double monto, Sucursal sucursal,
                                Empleado empleado, LocalDate fecha, TipoAmortizacion amortizacion) {
        SolicitudApertura solicitud = cliente.solicitarApertura(tipo, monto, sucursal, empleado, fecha);
        return solicitud.aprobar(amortizacion, fecha);
    }
}
