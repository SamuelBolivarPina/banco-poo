# Banco - Ejercicio POO (punto 2)

Proyecto Maven en Java 17 que implementa el caso del banco a partir del diagrama de clases
(`banco_diagrama_clases2.drawio`). Interfaz de consola (CLI), datos en memoria.

## Estructura

```
src/main/java/co/edu/udec/poo/samuel/bolivar/
├── Main.java                  <- clase principal (método main)
├── domain/model/              <- clases del análisis y sus relaciones
└── ui/                        <- menús de consola
```

## Cómo ejecutarlo

Con Maven:

```
mvn compile exec:java
```

O empaquetando el jar:

```
mvn package
java -jar target/banco-1.0-SNAPSHOT.jar
```

También se puede abrir la carpeta en NetBeans, IntelliJ IDEA, Eclipse o VS Code
(importar como proyecto Maven) y ejecutar `Main`.

Para probar rápido: menú **9. Cargar datos de ejemplo** y luego **8. Consultas y reportes**.

## Relaciones del modelo

| Relación | Implementación |
|---|---|
| Herencia | `Cliente` (abstracta) -> `PersonaFisica`, `Organizacion`; `Cuenta` (abstracta) -> `CuentaCorriente`, `CuentaAhorro` |
| Composición | `Banco` -> `Sucursal` (la sucursal solo se crea con `Banco.crearSucursal`); `Cuenta` -> `CCC` |
| Agregación | `Banco` -> `Empleado`, `Cliente`, `Auditoria` |
| Asociaciones | Cliente 1..* Cuenta; Sucursal 1 - 0..* Cuenta/Solicitud; Empleado 0..1 - Sucursal; director (0..1); Empleado 0..1 - PersonaFisica; Empleado 0..1 - Usuario; Usuario *..* Rol *..* Permiso; Auditoria *..* Normativa; Organizacion 1..* Representante; SolicitudApertura -> Cuenta |
| Dependencia / control | `ServicioConsultas` consulta el `Banco` |

## Reglas de negocio implementadas

- Una cuenta solo se crea al **aprobar** una `SolicitudApertura` (previa verificación de identidad).
- Cuenta corriente: depósito inicial mínimo de 100.000. Cuenta de ahorro: requiere un `TipoAmortizacion`.
- El CCC se forma con idBanco + idSucursal + número de cuenta (consecutivo por sucursal).
- El saldo medio se recalcula como promedio acumulado en cada depósito o retiro.
- Un empleado solo puede dirigir una sucursal y debe trabajar en ella.
- Las claves de usuario no se guardan en claro: se almacenan con sal y SHA-256.
