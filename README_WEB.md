# SISOL Web — avance de implementación CU04

Esta rama contiene el primer módulo web de órdenes de laboratorio y conserva pacientes web. La versión Swing completa está respaldada en `legacy/swing`.

## Requisitos
- Java 21, Maven y MySQL; esquema `biosalud`.
- Configurar `SISOL_DB_URL`, `SISOL_DB_USER` y `SISOL_DB_PASSWORD` (no subir credenciales a Git).
- Verificar en MySQL tablas `Paciente`, `Medico`, `OrdenLaboratorio` y procedimiento `sp_registrar_orden(?,?,?)` que devuelva un ID positivo.

## Ejecución
```bash
mvn test
mvn spring-boot:run
```
Abrir `http://localhost:8080/pacientes` y `http://localhost:8080/ordenes`.

## Precauciones
No se ha verificado la ejecución contra la base MySQL local del estudiante. No utilizar pacientes ni resultados reales: faltan autenticación, autorización, auditoría y pruebas integrales.
Los otros DAO siguen migrándose y utilizan el conector legado. El objetivo es trasladarlos a conexiones administradas por Spring.
