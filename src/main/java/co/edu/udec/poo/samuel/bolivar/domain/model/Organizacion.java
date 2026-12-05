package co.edu.udec.poo.samuel.bolivar.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente organización (empresa, institución pública, etc.). Tiene 1..* representantes.
 */
public class Organizacion extends Cliente {

    private final TipoOrganizacion tipo;
    private int cantidadEmpleados;
    private final List<Representante> representantes = new ArrayList<>();

    public Organizacion(String codigoIdentificacion, String nombre, String direccion,
                        TipoOrganizacion tipo, int cantidadEmpleados) {
        super(codigoIdentificacion, nombre, direccion);
        this.tipo = Validar.noNulo(tipo, "tipo de organización");
        if (cantidadEmpleados < 0) {
            throw new IllegalArgumentException("La cantidad de empleados no puede ser negativa.");
        }
        this.cantidadEmpleados = cantidadEmpleados;
    }

    /** Agrega un representante. Solo puede haber un representante principal. */
    public void agregarRepresentante(Representante representante) {
        Validar.noNulo(representante, "representante");
        if (representante.isEsPrincipal() && getRepresentantePrincipal() != null
                && getRepresentantePrincipal().isEsPrincipal()) {
            throw new IllegalArgumentException("La organización ya tiene un representante principal.");
        }
        representantes.add(representante);
    }

    /** Devuelve el representante principal (o el primero si ninguno está marcado). */
    public Representante getRepresentantePrincipal() {
        for (Representante r : representantes) {
            if (r.isEsPrincipal()) {
                return r;
            }
        }
        return representantes.isEmpty() ? null : representantes.get(0);
    }

    @Override
    public boolean validarDatos() {
        return super.validarDatos()
                && tipo != null
                && cantidadEmpleados >= 0
                && !representantes.isEmpty();
    }

    @Override
    public TipoCliente getTipoCliente() {
        return TipoCliente.ORGANIZACION;
    }

    public boolean esEmpresa() {
        return tipo == TipoOrganizacion.EMPRESA;
    }

    public TipoOrganizacion getTipo() {
        return tipo;
    }

    public int getCantidadEmpleados() {
        return cantidadEmpleados;
    }

    public void setCantidadEmpleados(int cantidadEmpleados) {
        if (cantidadEmpleados < 0) {
            throw new IllegalArgumentException("La cantidad de empleados no puede ser negativa.");
        }
        this.cantidadEmpleados = cantidadEmpleados;
    }

    public List<Representante> getRepresentantes() {
        return Collections.unmodifiableList(representantes);
    }
}
