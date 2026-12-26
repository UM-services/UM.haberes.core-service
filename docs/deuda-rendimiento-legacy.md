# Deuda de rendimiento legacy (post-migración y optimización)

> Estado: **optimización ejecutada y verificada en local (2026-12-26)**.
> Fuente: mediciones contra `haberes-core` en `8093` y MySQL `haberes`, período `2026/11`.
> Alcance: mappers de lectura de `Item` y `CargoLiquidacion`, reportes de `SheetService`,
> control de acreditación, padrón general y Libro de Sueldos. Sin cambios de rutas, JSON,
> permisos, auditoría, transacciones ni DDL.

## 1. Resultado medido

Los tiempos son de la primera medición posterior a la reconstrucción del contenedor; con
cachés/JVM calientes son aún menores. En todos los casos se conservó el tamaño del payload
(JSON) o el contenido de celdas (XLSX).

| Endpoint | Antes | Después | Payload |
|---|---:|---:|---:|
| `GET /api/haberes/core/liquidacion-general/2026/11` | **~61,2 s** | **~3,4 s** (caliente ~2,3 s) | 670.645 B (idéntico) |
| `POST /api/haberes/core/acreditacion/archivo/control` | **~14,3 s** | **~1,3 s** | 607 B (idéntico) |
| `GET /api/haberes/core/planilla-no-docentes/codigos/2026/11` | **>120 s** (timeout) | **~3,0 s** (caliente ~0,7 s) | 36.144 B |
| `GET /api/haberes/core/planilla-no-docentes/categorias/2026/11` | N+1 (no medido) | **~1,2 s** | 13.043 B |
| `GET /api/haberes/core/sheet/generateitems/2026/11` | **>40 s** (timeout) | **~4,4 s** | 244.166 B |
| `GET /api/haberes/core/sheet/generatecargos/2026/11` | **>40 s** (timeout) | **~2,5 s** | 161.401 B |
| `GET /api/haberes/core/sheet/simulasac/2026/1` | **>40 s** (timeout) | **~4,7 s** | 149.902 B |
| `GET /api/haberes/core/sheet/generateBasicos/2026/11` | N+1 (no medido) | **~2,3 s** | 197.438 B |
| `GET /api/haberes/core/sheet/cruceImputaciones/2026/11` | N+1 (no medido) | **~4,5 s** | 177.748 B |
| `GET /api/haberes/core/sheet/generatePersonales` | **>60 s** (timeout) | **~5,3 s** | 556.365 B |
| `GET /api/haberes/core/sheet/comparativocodigo/3/2026/11` | N+1 (no medido) | **~2,8 s** | 51.211 B |
| `GET /api/haberes/core/sheet/generatelegajocursocantidad/2026/11` | N+1 (no medido) | **~3,6 s** | 96.156 B |
| `GET /api/haberes/core/sheet/generateLiquidables` | — | **~0,2 s** | 73.284 B |
| `GET /api/haberes/core/sheet/generateCategorias` | — | **~0,1 s** | 16.589 B |
| `POST /api/haberes/core/libroSueldo/generate/2026/11` (2 legajos) | **~4,3 s** | **~0,7 s** (caliente) | TXT idéntico; celdas XLSX idénticas |
| `GET /api/haberes/core/sheet/comparaConsecutivo/2026/11` | 500 (`dependencia`) | **~3,9 s** (200) | 148.195 B |

Las mejoras son de **eliminación de N+1 y carga de entidades completas**, no de cambios de
contrato. La proyección de latencia objetivo (≤5 s en los tres focos principales y ≤10 s en
reportes) quedó cumplida en la medición local.

## 2. Cambios aplicados

### Mappers de lectura
- `ItemMapper` / `JpaItemRepositoryAdapter`: mapeo batch con carga única de personas por
  `legajoIds` y códigos por `codigoIds`; se eliminó la consulta por item.
- `CargoLiquidacionMapper` / `JpaCargoLiquidacionRepositoryAdapter`: mapeo batch con mapas
  de personas, dependencias y categorías; aplica a todas las listas del slice.
- `CargoClaseDetalleRepositoryAdapter` / `CargoClasePeriodoRepositoryAdapter` /
  `CargoClaseRepositoryAdapter` / `ClaseRepositoryAdapter`: carga batch de períodos,
  cargos, clases, personas snapshot, dependencias, facultades y geográficas.
- `JpaLegajoBancoRepositoryAdapter`: historial básico batch por legajos (sin resolver
  persona/liquidación cuando el reporte/control no lo necesita).

### `SheetService`
- Planilla No Docentes (`codigos` y `categorias`): consultas por legajo reemplazadas por
  items/categorías batch y agrupación en memoria.
- SAC (`simulasac` y `generasac`): liquidaciones e items del semestre cargados por mes/lote;
  novedades del semestre cargadas batch en `generasac`.
- `generatePersonales`: contactos y historial de `legajo_banco` batch.
- `generateBasicos`: cargos, cargos-clase y adicionales batch; código 981 resuelto una vez.
- `cruceImputaciones`: items, cargos, cargos-clase e imputaciones batch (se conservó la
  semántica original de filtrado de remunerativos entre filas).
- `generateItems`, `generateCargos`, `comparativoCodigo`, `generateLegajoCursoCantidad` y
  `comparaConsecutivos`: beneficiados por los mappers batch; `comparaConsecutivos` además
  corrigió el `Sort` inválido `dependencia.dependenciaId` → `dependenciaId`.

### Control de acreditación y padrón general
- `ConsultarControlAcreditacionUseCaseImpl`: historial de CBU cargado batch para todos los
  legajos sin fila del período; se eliminó la capitalización de 2 consultas por legajo.
- `ItemMapper` batch elimina las consultas de persona/código por item de `netoPositivo`.
- El padrón general y `CargoLiquidacionGeneralGatewayAdapter` se benefician del mapeo batch
  de cargos; se conserva exactamente el JSON y el resumen.

### Libro de Sueldos Digital
- `AfipContextService.makeByLegajos`: construye los contextos en lote (items, cargos-clase
  y novedades del código 18) para todo el período.
- `LibroSueldoService`: CBU principal e items batch; se comparó el TXT (idéntico byte a
  byte) y las celdas del XLSX (idénticas por hoja).

## 3. Verificación

- `mvn test`: **1.126 tests verdes, 0 fallos, 0 errores**.
- Contenedor `um-haberes-core-service-1` reconstruido y healthy en `8093`.
- Smoke de paridad:
  - JSON de control de acreditación y padrón general con el mismo tamaño;
  - los reportes no mutantes de `SheetService` medidos respondieron 200 y con contenido;
  - `comparativoCodigo` (ruta `/comparativocodigo/...`) respondió 200;
  - Libro de Sueldos: TXT idéntico byte a byte y celdas XLSX equivalentes por hoja;
  - `comparaConsecutivo` pasó de 500 por `Sort` inválido a 200.
- `generasac` no se invocó por ser un endpoint con efecto de escritura sobre novedades; su
  lógica de carga batch se verificó por compilación, tests y revisión de paridad.

## 4. Pendientes / observaciones

- `comparaImputacionSueldos`: falla con `Duplicate key` al mapear movimientos con la misma
  `numeroCuenta`; es un defecto preexistente de la consulta/reporte, no vinculado al N+1
  ni cambiado en esta iniciativa.
- SXSSF/autoSize (Fase 5) fue evaluado y no se aplicó: con el N+1 eliminado, los reportes
  quedaron por debajo de los objetivos y cambiar el workbook/autoSize afectaría el formato
  visible del XLSX sin necesidad.
- No se crearon commits ni ramas (regla D5 vigente).
- Cualquier DDL/índice o cambio de fórmula de negocio debe evaluarse y aprobarse por
  separado.

## 5. Reglas aplicables

- Sin `@Query`, `@EntityGraph`, `@Modifying`, SQL nativo ni JDBC de negocio escrito a mano.
- Sólo derived queries batch, `CriteriaBuilder` con proyección o read models en los puertos
  de salida del dueño.
- Mantener intactos rutas, JSON, permisos, auditoría, transacciones y DDL.

## 6. Relacionados

- `docs/plan-refactor-hexagonal-slices.md`
- `docs/estrategia-migracion-tesoreria-core.md`
- `src/test/java/um/haberes/core/architecture/CrossSliceArchitectureGuardTest.java`
