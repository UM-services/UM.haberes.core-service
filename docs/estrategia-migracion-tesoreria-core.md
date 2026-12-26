# Estrategia de migración de haberes-core a la arquitectura de `tesoreria-core`

> **Estado:** Ola 1 implementada. Decisiones D1–D4 resueltas; D5 (organización de commits/PR)
> diferida para enfocar el trabajo en la migración. Los commits y push siguen requiriendo
> autorización explícita por operación.

## 1. Resultado objetivo (definición verificable)

Al finalizar, `haberes-core` debe cumplir todas estas condiciones:

1. No existen los directorios:
   - `src/main/java/um/haberes/core/hexagonal/crossslice`
   - `src/main/java/um/haberes/core/hexagonal/shared`
2. Cada slice vive en `hexagonal/<contexto>/<slice>/{domain,application,infrastructure}`.
3. La comunicación entre slices cumple el patrón de `tesoreria-core`:
   - el **slice dueño** expone puertos públicos de entrada en `domain/ports/in`;
   - el **slice consumidor** define un gateway outbound en sus puertos de dominio/salida y lo
     implementa en su `infrastructure` con un `...GatewayAdapter`;
   - el adaptador llama únicamente a los puertos públicos `domain/ports/in` del dueño;
   - el consumidor usa read models, requests y excepciones locales; nunca importa entidades,
     modelos, repositorios, servicios ni DTOs de otro slice.
4. `domain/` solo importa `java.*`, Lombok y su propio dominio.
5. `application/` solo importa su propio dominio/puertos; no importa otro slice, su propia
   `infrastructure`, clientes Feign, configuración ni paquetes legacy raíz.
6. `infrastructure/` solo puede importar otro slice si es un puerto `domain/ports.in`; no importa
   entidades/modelos/repositorios/servicios de otro slice. Los controllers no importan entidades
   JPA ni modelos legacy.
7. Se mantiene un único mínimo técnico transversal permitido explícitamente por el guard (ver
   Decisión D1), equivalente al `Auditable` de `tesoreria-core`.
8. No existen imports desde `hexagonal/` hacia paquetes legacy raíz ni hacia `shared`/`crossslice`.
9. Se preservan rutas REST, JSON, permisos, transacciones, auditoría, reglas de negocio y DDL.
10. El guard de arquitectura reproduce las reglas de `tesoreria-core` y no tiene excepciones de
    `crossslice`/`shared`.

## 2. Punto de partida medido (para control de avance)

- Suite actual: **1.100 tests verdes**.
- `hexagonal/shared`: **233 archivos / 147 directorios**:
  - `liquidaciones.*`: categoría (23), código (17), cargo_liquidacion (15), contribución (10),
    liquidación (9), ítem (8), novedad, cargo, acreditación, acreditación_pago, item_detalle,
    reglas.
  - `personas.persona` (22), `personas.dependencia` (8).
  - `cursos.*`: curso (11), curso_cargo (10), curso_fusion (9), cargo_tipo (8),
    designacion_tipo (8).
  - `etec.*`: hora_escala (6), asignación_cargo, control_etec, presentismo, liquidación.
  - `facultad` (8), `geográfica` (9), `configuracion.empresa` (4), `configuracion.recibo` (2),
    `contabilidad.legajo_contabilidad` (4), `audit.model` (1), `util` (11).
- `hexagonal/crossslice`: **96 archivos / 33 directorios**, con **17 contratos**:
  `ActividadCrossSlice`, `AntiguedadCrossSlice`, `ArchivoAcreditacionCrossSlice`,
  `CargoLiquidacionCrossSlice`, `CargoLiquidacionPeriodoCrossSlice`, `CargoClaseCrossSlice`,
  `AsientoSueldosDatosCrossSlice`, `ContableLegacyCrossSlice`, `ControlCrossSlice`,
  `ItemCrossSlice`, `LegajoControlCrossSlice`, `LiquidacionCrossSlice`,
  `ProcesoLiquidacionCrossSlice`, `NovedadCrossSlice`, `PersonaCrossSlice`,
  `ReciboMaestrosCrossSlice`, `UsuarioAuthCrossSlice`.
- Dentro de `crossslice` se mezclan dos cosas que deben tratarse distinto:
  1. **Contratos/vistas/adaptadores cross-slice** (comunicación entre slices).
  2. **Adaptadores de persistencia/integración propios de un slice** que se movieron allí durante
     la migración anterior (bono, categoría, código, ítem, liquidación, persona, contribución).
- 39 de los 96 archivos de `crossslice` importan todavía paquetes legacy raíz.
- 82 archivos de producción fuera de `hexagonal/` (raíz legacy) y 114 archivos de test importan
  `shared`/`crossslice`.
- Legacy raíz activo: `controller` 66, `service` 81, `model` 88, `repository` 70, `exception` 42,
  `client` 7, `configuration` 1.
- El guard actual exime `crossslice` y `shared`; por eso sus baselines en 0 **no** miden el
  objetivo de esta estrategia.

## 3. Patrón exacto a replicar (convenciones de código)

Para cada dependencia del consumidor `C` hacia el dueño `D`:

1. **Dueño `D`**:
   - puerto de entrada público: `hexagonal/<contextoD>/<D>/domain/ports/in/<CasoUso>UseCase.java`;
   - implementación en `application/usecases/...UseCaseImpl.java`;
   - DTOs/read models públicos solo si son necesarios para el contrato del caso de uso.
2. **Consumidor `C`**:
   - puerto de salida/gateway: `hexagonal/<contextoC>/<C>/domain/ports/out/<Recurso>Gateway.java`
     (o `application/gateway` si se mantiene la convención del slice);
   - read models/request/exception propios del consumidor;
   - adaptador: `infrastructure/.../<Recurso>GatewayAdapter.java` que inyecta el
     `<CasoUso>UseCase` del dueño y mapea hacia los modelos locales.
3. **Tests del consumidor** mockean el gateway local, no el servicio del dueño.
4. `domain` del consumidor no importa el paquete del dueño; solo el adaptador de `infrastructure`
   importa `D.domain.ports.in`.
5. Los casos de lectura usan read models locales; no se exponen entidades JPA ni asociaciones
   entre slices.

## 4. Estrategia por oleadas

### Ola 0 — Documentación y criterio (completada)

- Objetivo y estado transitorio documentados en
  `docs/plan-refactor-hexagonal-slices.md`, `README.md`, `AGENTS.md` y
  `docs/diagrams/arquitectura-general.mmd`.

### Ola 1 — Guard objetivo y congelamiento (primera ola de código) — implementada

Objetivo: que el build impida crecer la deuda y exprese la regla de `tesoreria-core`.

1. Agregar tests al guard:
   - prohibido crear archivos nuevos en `hexagonal/shared` y `hexagonal/crossslice`
     (snapshot shrink-only de archivos existentes);
   - prohibido importar `hexagonal.shared.*` o `hexagonal.crossslice.*` desde archivos nuevos o
     desde archivos ya migrados;
   - prohibido importar otro slice en `application/` (aunque sea `domain.ports.in`);
   - en `infrastructure/`, solo permitido importar de otro slice `.domain.ports.in.*`;
   - controllers sin entidades JPA ni modelos legacy;
   - `domain/` solo `java.*`, Lombok y dominio propio;
   - sin `@Query` ni `@EntityGraph`.
2. Mantener las allowlists actuales **solo** para los archivos existentes y convertirlas en
   contadores shrink-only (`shared` 233 archivos, `crossslice` 96 archivos, imports legacy).
3. Agregar un inventario generado/verificado en test:
   - mapa contrato `crossslice` → consumidores → dueño propuesto;
   - mapa paquete `shared` → slice dueño;
   - ningún archivo nuevo puede entrar a las listas.
4. No migrar aún lógica de negocio en esta ola.

**Implementación realizada:** `CrossSliceArchitectureGuardTest` suma los tests de guard objetivo
y baselines shrink-only de deuda actual:

| Baseline objetivo | Archivos congelados hoy |
|---|---:|
| `shared-files-baseline.txt` | 233 |
| `crossslice-files-baseline.txt` | 96 |
| `domain-imports-baseline.txt` (solo java/lombok/slice propio) | 194 |
| `application-imports-baseline.txt` (sin otro slice/shared/crossslice) | 245 |
| `infrastructure-imports-baseline.txt` (solo `domain/ports/in` ajeno) | 146 |
| `controller-entity-baseline.txt` (sin entidades/modelos legacy) | 1 |
| `legacy-root-baseline.txt` | 0 |

**Gate de salida Ola 1:** `mvn clean test` verde (**1.104 tests**) y
`AuditCoverageGuardTest` verde; el guard falla ante archivos nuevos en `shared`/`crossslice`,
imports nuevos a `shared`/`crossslice`, imports de otro slice en `application`, imports fuera de
`domain/ports/in` en `infrastructure` y controllers con entidades/modelos legacy. Sin cambios de
rutas/JSON/DDL.

### Ola 2 — Eliminar comunicación vía `crossslice` (en curso — parcial)

**Avance 2026-12-25:** se migraron los 5 contratos sin dependencias `shared`/legacy externas:
`CargoLiquidacionPeriodo`, `ReciboMaestros`, `UsuarioAuth`, `ContableLegacy` y
`AsientoSueldosDatos`. Los contratos y vistas pasaron a `domain/ports/out`/`domain/model` de su
slice dueño; los adaptadores legacy quedan transitoriamente en `crossslice` implementando esos
puertos. `crossslice-files-baseline`: **96 → 80**; suite **1.107 tests verdes**.

**Avance Opción 1 — tanda legacy (Actividad, Antigüedad, Proceso):** se crean los slices
`liquidaciones/actividad`, `liquidaciones/antiguedad` y `liquidaciones/proceso` con puertos
públicos limpios; los adaptadores legacy quedan en `crossslice` implementándolos y los
consumidores (AFIP, individual, general) usan gateways/read models locales con adaptadores en
su infraestructura. `crossslice-files-baseline`: **80 → 75**; suite **1.107 tests verdes**.

**Avance Opción 1 — tanda CargoClase/Control/LegajoControl:** se crean los slices limpios
`liquidaciones/cargo_clase`, `liquidaciones/control` y `liquidaciones/legajo_control` con puertos
públicos y read models propios. Individual, general y SIJP consumen gateways/adaptadores locales;
los adaptadores legacy permanecen en `crossslice` implementando los puertos. `crossslice-files`:
**75 → 67**; suite **1.107 tests verdes**.

**Avance base Persona — D1 + Facultad/Geográfica:** se aplica D1 moviendo `AuditableEntity` a
`um.haberes.core.model.AuditableEntity` y `util` a `um.haberes.core.util`, permitidos como mínimo
técnico por el guard; se mueven `shared/facultad` (8 archivos) y `shared/geografica` (9) a sus
slices dueños. `shared-files-baseline`: **233 → 204**; `domain` 194 → 186; `application`
245 → 236; `infrastructure` 146 → 111; `cross-slice` pasa de 0 a 6 por deuda preexistente expuesta
en `persona_facultad`/`curso_desarraigo` al dejar de estar oculta bajo `shared` (pendiente de
gateway). Queda pendiente en esta base `personas.persona` + `personas.dependencia` (47 archivos)
por sus asociaciones cruzadas de dominio/JPA.

**Base Persona completada:** se mueven `shared/personas/dependencia` (8 archivos) y
`shared/personas/persona` (22) a sus slices dueños. `Dependencia` y `Persona` quedan con
entidades escalares, gateways a `facultad`/`geografica`/`dependencia`, DTOs y mappers propios;
los consumidores (`cargo`, `cargo_liquidacion`, `item`, `liquidacion`, `novedad`, `archivoacreditacion`
y `etec/presentismo_horas`) usan puertos públicos/gateways locales o DTOs locales sin imports
cruzados nuevos. `shared-files`: **204 → 174**; `domain` 186 → 162; `application` 236 → 215;
`infrastructure` 111 → 102; `cross-slice` vuelve a **6** (los 6 preexistentes de
`persona_facultad`/`curso_desarraigo`); `legacy-root`, estructura, `@Query` y `@EntityGraph` en 0.
**1.107 tests verdes**; sin cambios de rutas, JSON ni DDL. `PersonaCrossSlice` queda como
contrato a migrar en la siguiente tanda de Ola 2.

**PersonaCrossSlice + deuda cross-slice de persona cerrada:** se elimina el contrato
`crossslice.persona.PersonaCrossSlice` y su vista/adaptador; los consumidores usan gateways
locales en `general`, `individual`, `seguridad` y `archivoacreditacion`, y el dueño expone el
puerto público `MarcarPersonaNoLiquidaUseCase`. Se migran también `persona_facultad` y
`CursoDesarraigoEntity`: lectura enrich con gateways públicos a persona/facultad y DTOs/read
models locales; el entity queda con IDs escalares. `crossslice-files`: **67 → 64**;
`cross-slice`: **6 → 0**; `domain`: 162 → 161; `infrastructure`: 102 → 97. Suite completa:
**1.107 tests verdes**; sin cambios de rutas, JSON ni DDL. Pendiente: los otros contratos de
Ola 2 y disolver `shared`.

**ArchivoAcreditacion migrado:** se elimina `ArchivoAcreditacionCrossSlice` y sus modelos de
`crossslice`; el dueño `liquidaciones/archivoacreditacion` expone `AcreditacionBancariaGateway`
con read models locales (`LegajoBancoView`, `LiquidacionAcreditacion`, `PersonaAcreditacion`,
`ExcluidoView`). Los cuatro servicios/use cases del flujo consumen el puerto propio; el adapter
legacy permanece en `crossslice/archivoacreditacion` implementando el puerto hasta Ola 4.
`crossslice-files`: **64 → 61**; `application-imports` 215; `infrastructure` 97. Suite completa:
**1.107 tests verdes**; sin cambios de rutas, JSON ni DDL. Contenedor reconstruido y smoke OK.

**Item y Novedad migrados:** se eliminan `ItemCrossSlice`/`NovedadCrossSlice` y sus vistas de
contrato. Los consumidores (`afip`, `bono`, `individual`, `sijp`, `general` y el servicio
transitorio `item_detalle`) usan gateways/read models locales o los puertos públicos del dueño;
`liquidaciones/novedad` expone `GetNovedadViewsUseCase` y `GestionarNovedadViewsUseCase` con el
adapter legacy en `crossslice/novedad`. `crossslice-files`: **61 → 54**; `domain`: 161 → 160;
`application`: 215 → 213; `cross-slice`: 0. Suite completa: **1.107 tests verdes**; sin cambios de
rutas, JSON ni DDL. Pendientes: `Liquidacion` y `CargoLiquidacion`, luego Ola 3.

**LiquidacionCrossSlice migrado:** se elimina el contrato `LiquidacionCrossSlice` y sus modelos
`LiquidacionView`/`LiquidacionFiscalView` de `crossslice`; los consumidores (`general`,
`individual`, `afip`, `recibo/lote`, `personas/persona` y `ReglasElegibilidadLiquidacion`) usan
read models y gateways locales que llaman a los puertos públicos del dueño
`liquidaciones/liquidacion` (`GetLiquidacionByUniqueKeyUseCase`, `GetLiquidacionByPeriodoAnteriorUseCase`,
`GetLiquidacionesByPeriodoUseCase`, `GetLiquidacionesByAcreditadoUseCase`,
`GetLiquidacionesByAnhoAndMesBetweenUseCase`). `GeneracionCargosGuard` también consume puertos
públicos. Los dos adapters JPA legacy de `crossslice/liquidacion` permanecen transitoriamente.
`crossslice-files`: **61 → 50**; `application-imports`: 213 → 205; `domain`: 161 → 160.
Suite completa: **1.111 tests verdes**; sin cambios de rutas, JSON ni DDL. Contenedor
reconstruido y smoke OK. Queda `CargoLiquidacion` y luego Ola 3 (`shared`).

**Ola 2 completa — CargoLiquidacion migrado:** se elimina `CargoLiquidacionCrossSlice` y su
`CargoLiquidacionView`/adapter; el dueño expone `getCargosByPeriodo` en su puerto público y los
consumidores `general`, `individual` y `categoria` definen read models y gateways outbound
propios; `ReglasElegibilidadLiquidacion` e `ItemDetalleService` consumen directamente los puertos
públicos del dueño (`GetCargosActivosByLegajoUseCase`/`GetCargoLiquidacionesByLegajoUseCase`).
Quedan en `crossslice/cargo_liquidacion` sólo adapters legacy de persistencia/generación.
`crossslice-files`: **50 → 47**; `application-imports`: 205 → 203; `domain-imports`: 160 → 159;
`infrastructure-imports`: 97 → 96. **1.114 tests verdes**; sin cambios de rutas, JSON ni DDL.
Contenedor reconstruido y smoke OK. Próxima ola: disolver `shared` (174 archivos).

**Ola 3 ejecutada — disolución de `hexagonal/shared`:** se reubicaron los 174 archivos de
`shared` en sus slices dueños (`configuracion`, `contabilidad`, `cursos`, `etec`,
`liquidaciones`, `liquidaciones/reglas`) con actualización global de imports/paquetes y se
eliminaron todas las carpetas vacías debajo de `src` (264 directorios). `shared-files`: **174 → 0**.
La mayoría de los imports de consumidores que apuntaban a `shared` pertenecían a su mismo slice
y quedaron limpios, reduciendo `application-imports` 203 → 36, `domain-imports` 159 → 11 e
`infrastructure-imports` 96 → 36. La disolución expuso acoplamiento antes oculto:
`cross-slice` 0 → 80, `legacy-root` 0 → 5 (slices que importan clases recién movidas o legacy
raíz), que se migran en Ola 4 junto con los 47 archivos de `crossslice`. Suite completa:
**1.111 tests verdes**; sin cambios de rutas, JSON ni DDL. Contenedor reconstruido y smoke OK.

**Ola 4.1 ejecutada — legacy raíz expuesto y controller:** se mueven `NivelEntity` a
`cursos/curso` y `AfipConceptoSueldoEntity` a `liquidaciones/codigo`, actualizando entidades,
mappers, repositorios, controllers y tests. `ItemDetalleService` usa el puerto local
`ControlItemDetalleGateway` (implementado en `crossslice/control`); `ContribucionCalculoService`
usa `ContribucionCalculoGateway` + `LiquidacionContribucion` local (implementado en
`crossslice/contribucion`); `ReciboLoteController` deja de importar la entidad JPA. Baselines:
`legacy-root` 5 → **0**, `controller-entity` 1 → **0**, `infrastructure-imports` 36 → **34**;
`cross-slice` 80, `domain` 11, `application` 36, `crossslice-files` 47, `shared-files` 0.
**1.113 tests verdes**; sin cambios de rutas, JSON ni DDL. Queda pendiente el resto de Ola 4
(`cross-slice` 80, `crossslice` 47 y retiro de paquetes raíz legacy).

**Ola 4.2 — clúster Cursos/CursoDesarraigo:** `cursos/curso` pasa a read models locales y
gateways (`FacultadCursoGateway`, `GeograficaCursoGateway`, `CursoCargoIdsGateway`), `CursoEntity`
queda escalar y `CursoResponse` usa DTOs locales; `CursoDesarraigoEntity` pierde la asociación a
`CursoEntity`. `cross-slice`: **80 → 73**; `domain`: 11 → 10; `application`: 36 → 35;
`infrastructure`: 34 → 29. Suite completa: **1.113 tests verdes**; sin cambios de rutas, JSON ni DDL.

**Ola 4.6 — cierre de violaciones de slices:** ETEC (`asignacion_cargo`, `catalogo`, `control`,
`escala_hora`, `liquidacion`, `presentismo`, `presentismo_horas`) y no-ETEC (`asientoSueldos`,
`legajo_contabilidad`, `archivoacreditacion`, `contribucion`, `general`, `individual`/reglas,
`item_detalle`, `liquidacion`, `recibo`, `persona`, `empresa`) migrados a modelos/read models,
puertos públicos, gateways/adapters locales y entidades escalares; `AcreditacionEscrituraUseCase`,
`AcreditarLiquidacionDatosUseCase`, `ContribucionCalculoUseCase`, `GetEmpresaActualUseCase`,
`NoDocentesOrigenGateway` y los gateways de reglas/liquidación quedan como puertos públicos.
Baselines: `cross-slice 0`, `domain 0`, `application 0`, `infrastructure 0`, `controller-entity 0`,
`legacy-root 0`, `shared-files 0`, `structure/query/entity-graph 0`; `crossslice-files` 47 adapters
legacy (39 con imports legacy raíz, 8 limpios). **1.116 tests verdes**; sin cambios de rutas,
JSON ni DDL. Pendiente: retirar `crossslice` y raíz legacy con aprobación D4 por endpoint/slice;
deuda de performance en `docs/deuda-rendimiento-legacy.md`.

**Ola 4.7 — adapters clean migrados:** se retiran de `crossslice` los 8 adapters sin import legacy
raíz y pasan a infraestructura de los slices dueños, llamando puertos públicos: bono
(`CargoLiquidacionQueryAdapter`, `ItemQueryAdapter`, `LiquidacionQueryAdapter`,
`PersonaQueryAdapter`) y persona (`CursoCargoQueryAdapter`, `CursoQueryAdapter`), con tests
`QueryAdaptersTest` reubicados. `crossslice-files`: **47 → 39**; quedan sólo adapters
root-backed y los paquetes legacy raíz (~383 archivos), sujetos a decisión D4 por slice/endpoint.
**1.123 tests verdes**; sin cambios de rutas, JSON ni DDL.

**Bloqueo estructural detectado para el resto de la Ola 2:** los 12 contratos restantes
dependen de clases de `hexagonal/shared` o de adaptadores que importan legacy raíz. Con el guard
de la Ola 1 no se puede mover un archivo existente de `crossslice` a un slice si conserva esos
imports (crearía entradas nuevas en baselines shrink-only). Los ports/gateways limpios requieren
primero mover el paquete dueño de `shared` al slice (Ola 3) o migrar la persistencia legacy
(Ola 4). Decisión pendiente: reordenar/mergear Ola 2+3 por slice (recomendado) o flexibilizar el
guard transitoriamente.

Se migra por contrato, de menor a mayor acoplamiento. En cada uno: crear puerto público en el
dueño + gateway local en consumidor(es), eliminar contrato/vistas/adaptador de `crossslice`,
actualizar tests y ejecutar suite.

Orden propuesto:

| Orden | Contrato(s) | Dueño propuesto | Consumidores actuales |
|---:|---|---|---|
| 1 | `CargoLiquidacionPeriodoCrossSlice` | `liquidaciones/cargo_liquidacion` | mismo slice (`CargoLiquidacionController`) |
| 2 | `ArchivoAcreditacionCrossSlice` | `liquidaciones/archivoacreditacion` | mismo slice |
| 3 | `AsientoSueldosDatosCrossSlice`, `ContableLegacyCrossSlice` | `contabilidad/asientoSueldos` (+ gateway contable si aplica) | mismo slice |
| 4 | `ReciboMaestrosCrossSlice` | `liquidaciones/recibo` o `liquidaciones/codigo`/`control` (Decisión D2) | `liquidaciones/recibo` |
| 5 | `UsuarioAuthCrossSlice` | `seguridad` | `seguridad` |
| 6 | `ActividadCrossSlice`, `AntiguedadCrossSlice` | slice dueño nuevo o existente (Decisión D3) | `afip`, `individual` |
| 7 | `CargoLiquidacionCrossSlice` | `liquidaciones/cargo_liquidacion` | `categoria`, `general`, `individual` y consumidores que hoy están en `shared` |
| 8 | `ItemCrossSlice` | `liquidaciones/item` | `afip`, `bono`, `individual`, `sijp` |
| 9 | `ControlCrossSlice`, `LegajoControlCrossSlice` | dueño a definir (Decisión D3) | `individual`, `sijp`, `general` |
| 10 | `NovedadCrossSlice` | `liquidaciones/novedad` | `general`, `individual`, `sijp` |
| 11 | `PersonaCrossSlice` | `personas/persona` | `general`, `individual`, `seguridad` |
| 12 | `CargoClaseCrossSlice` | dueño existente o slice nuevo (Decisión D3) | `individual` |
| 13 | `LiquidacionCrossSlice` | `liquidaciones/liquidacion` | `afip`, `general`, `individual`, `recibo`, `persona` y consumidores `shared` |
| 14 | `ProcesoLiquidacionCrossSlice` | dueño del motor de proceso (Decisión D3) | `general`, `individual` |

Reglas de la ola 2:

- Ningún adaptador que importe legacy raíz se mueve a un slice: primero se convierte la
  dependencia en puerto/gateway y se resuelve con persistencia/puerto del dueño; si el dueño aún
  no existe, entra en la ola 4.
- Los archivos de `crossslice` que no son contratos cross-slice (adaptadores propios de bono,
  categoría, código, ítem, liquidación, persona, contribución) se reubican en la infraestructura
  de su slice **solo cuando dejen de importar legacy raíz**; se convierten a puertos/JPA propios
  del slice.
- Prohibido agregar archivos a `crossslice`; cada contrato eliminado reduce el contador.

**Gate de salida Ola 2:** `crossslice` eliminado o únicamente con archivos clasificados en el
inventario de legacy a retirar; no hay nuevos imports legacy; suite verde; smoke de endpoints
representativos sin cambios de JSON.

### Ola 3 — Disolver `hexagonal/shared`

Se migra por grupos de dominio, respetando dependencias internas (primero catálogos hoja, luego
hubs):

1. **Catálogos base**: `personas.persona`, `personas.dependencia`, `facultad`, `geográfica`,
   `cursos.*`, `liquidaciones.categoria`, `liquidaciones.codigo`.
   - mover cada paquete a su slice dueño;
   - exponer puertos públicos necesarios;
   - reemplazar consumidores por gateways/read models locales;
   - actualizar referencias de raíz legacy solo para compilar; la raíz se retira en Ola 4.
2. **Configuración y contabilidad**: `configuracion.empresa`, `configuracion.recibo`,
   `contabilidad.legajo_contabilidad`.
3. **Hubs de liquidaciones**: `item`, `novedad`, `liquidacion`, `cargo_liquidacion`, `cargo`,
   `acreditacion`, `acreditacion_pago`, `contribucion`, `item_detalle`.
4. **ETEC y reglas**: `etec.*`, `liquidaciones.reglas`, y los modelos/servicios que hayan quedado.
5. **Técnicos**: `audit.model` y `util` → mínimo transversal definido en D1; borrar `shared`.

Regla por paquete:

- El slice dueño no puede importar otro slice salvo `domain.ports.in` desde su infraestructura.
- Cada consumidor define gateway/read models locales.
- Los archivos raíz legacy que importen clases movidas se actualizan en el mismo paso para
  compilar; su eliminación definitiva es Ola 4.
- Prohibido crear archivos nuevos en `shared`.

**Gate de salida Ola 3:** `hexagonal/shared` vacío/eliminado; guard sin excepciones
`shared`/`crossslice`; suite completa verde; smoke OK.

### Ola 4 — Legacy raíz y cierre

- Migrar/retirar los paquetes raíz `model`, `service`, `repository`, `client`, `exception`,
  `configuration`, `controller` (hoy 66 controllers, 81 services, 88 models, 70 repositories,
  42 exceptions, 7 clients).
- Cada endpoint legacy se migra a su slice dueño o se retira solo si se confirma que no tiene
  consumidores, preservando rutas/JSON/permisos.
- Eliminar los paquetes raíz al quedar sin referencias; dejar solo el mínimo técnico de D1.
- Ajustar guard al estado final equivalente a `tesoreria-core`.

**Gate de salida Ola 4:** sin legacy raíz en slices; `CrossSliceArchitectureGuardTest` sin
excepciones de `crossslice`/`shared`; `AuditCoverageGuardTest` verde; 1.100+ tests verdes;
contenedor reconstruido y smoke test de endpoints reales OK.

## 5. Estrategia de verificación (cómo se comprueba cada paso)

Por cada PR/ola:

```bash
mvn -q -Dtest=CrossSliceArchitectureGuardTest,AuditCoverageGuardTest test
mvn clean test
```

Y verificación estructural obligatoria:

```bash
# 1. No deben existir nuevos archivos en las carpetas transitorias
find src/main/java/um/haberes/core/hexagonal/shared src/main/java/um/haberes/core/hexagonal/crossslice -type f | wc -l
# 2. No debe haber imports prohibidos en slices
grep -RIn 'hexagonal\.shared\.\|hexagonal\.crossslice\.' src/main/java/um/haberes/core/hexagonal | wc -l
# 3. Componentes prohibidos en application/infrastructure según guard
grep -RIn '@Query\|@EntityGraph' src/main/java | grep -v '/audit/'
```

Criterios de aceptación acumulativos:

- **Cero tests rojos** en cada paso; no se agregan tests superficiales para ocultar fallas.
- **Shrink-only real**: contadores de archivos/imports de `shared`/`crossslice`/legacy solo
  disminuyen; nunca aumentan.
- **Sin cambios funcionales**: mismas rutas, JSON, permisos, transacciones, auditoría y DDL;
  smoke test de endpoints representativos al cierre de cada ola.
- **Trazabilidad**: cada archivo migrado se referencia en el mapa dueño/consumidor y en el
  commit correspondiente; cada PR indica cuántos archivos salieron de `shared`/`crossslice`.

## 6. Decisiones resueltas

- **D1 — Mínimo transversal fuera de slices: RESUELTA.** Paquete técnico raíz permitido
  explícitamente por el guard (equivalente al `Auditable` de `tesoreria-core`). Allí se moverán
  `AuditableEntity` y las utilidades transversales al disolver `hexagonal/shared`.
- **D2 — Dueño de `ReciboMaestrosCrossSlice` y `configuracion.recibo`: RESUELTA.**
  `liquidaciones/recibo` es el slice dueño de los datos maestros del recibo y
  `ReciboProperties`; los consumidores los usan por sus puertos/gateways.
- **D3 — Dueños faltantes: RESUELTA.** Se crean slices dedicados para Actividad, Antigüedad,
  Control, LegajoControl, CargoClase, ProcesoLiquidacion, `etec/liquidacion` y
  `liquidaciones/reglas`, cada uno con sus puertos públicos `domain/ports/in` y gateways en los
  consumidores.
- **D4 — Alcance de la Ola 4: RESUELTA.** El retiro de legacy raíz se hace slice por slice y
  requiere aprobación explícita antes de retirar cada endpoint, preservando rutas/JSON.
- **D5 — Commits/PR y verificaciones: DIFERIDA.** No se define por ahora; el foco es la
  migración. Cualquier commit/push/PR seguirá necesitando autorización explícita separada.

## 6.1 Avance Ola 4 (Opción A, paso a paso)

Estado verificado del cierre parcial: **1.126 tests verdes**; `crossslice-files` **47 → 9**;
resto de baselines de violaciones en **0**; sin cambios de rutas/JSON/permisos/DDL.
Clústeres migrados a slices dueños con puertos públicos: `Actividad`, `Antigüedad`, `Novedad`
+ `NovedadExiste`, `Persona` (Contacto, MailValidator, PersonaSearch), `Seguridad` (Usuario),
`Control` + `ModoLiquidación`, `LegajoControl`, `Código` + `CodigoGrupo` + `ItemVersion`,
`Categoría` + `CategoriaPeriodo` + `Designación`, `CargoLiquidacionPeriodo`/versión,
`LiquidaciónPeriodo`/versión, `BonoImpresión`, `ReciboMaestros`, `SeguridadSocial` y escritura
del asiento de sueldos. Pendientes (9 adapters `crossslice` y clústeres raíz acoplados):
`ArchivoAcreditación` (LegajoBanco/Excluido/OrdenPago), `BonoLote`, `CargoClase`,
`Contable`/`AsientoSueldosDatos`, `ProcesoLiquidacion`, `Contribución`/`AfipContext` y
`LegacyGeneracionCargos`. Cada bloque requiere preservar contratos y smoke al cierre.
Contenedor `haberes-core-service` reconstruido (`healthy`, Consul passing) y smoke OK sobre
health/readiness, 401 sin token y 20 endpoints representativos de los clústeres migrados.

## 6.2 Avance segunda tanda Opción A

Se agregaron `contabilidad/externos`, `liquidaciones/excluido`, `liquidaciones/legajo_banco`; se migraron `OrdenPago`, la acreditación bancaria, `CargoClase` completo, vistas y servicios de `TotalMensual`/`TotalSalida`/`ImputadoSueldo`/`ImputadoAporte`/`ImputadoTotal`, `AsientoSueldosDatosGatewayAdapter` y `GeneracionCargosDatosAdapter`. `crossslice-files`: **9 → 4**; **1.126 tests verdes**. Quedan 4 adapters (`BonoLote`, `ContableLegacy`, `ControlPeriodo`, `ProcesoLiquidacion`) y ~202 archivos raíz, acoplados a los facades legacy grandes.

## 6.3 Cierre de `crossslice`

Migrados los últimos 4 adapters: `Proceso`, `Contable`, `Contribución` y `BonoLote`; se agregó `liquidaciones/adicional` y puertos batch públicos (items, `CursoCargo`, `CargoLiquidacion`). `crossslice-files`: **0** (baseline vacío), resto de baselines en 0, **1.126 tests verdes**. Quedan ~198 archivos legacy raíz para la fase de retiro de facades/catálogos.


## 6.4 Tanda 1 de retiro legacy raíz

Migrados los clústeres chicos y vistas de la tanda 1 a sus slices dueños con puertos/adapters y
tests movidos: `AdicionalCursoRango`/`AdicionalCursoTabla`, `AfipConceptoSueldo`, `AfipSituacion`,
`Situacion`, `Build`, `ConversionLog`, `Lectivo`, `Nivel`, `Anotador`, `NovedadUpload`,
`InasistenciaDescuento`/`LegajoInasistencia`, y las vistas `AsignadoCategoria`, `AsignadoClase`,
`CargoLiquidacionDocente`, `CargoLiquidacionNoDocente`, `DocenteDesignacion`,
`LegajoCursoCantidad`, `NovedadAcumulado`, `NovedadDuplicada`, `TotalItem` y `TotalNovedad`.
Se actualizaron consumidores (`MakeLiquidacionService`, `NovedadFileService`, `SheetService`,
`LiquidacionEtecService`). Legacy raíz: **198 → 94 archivos**; `crossslice` 0; baselines del guard
en 0; **1.126 tests verdes**; sin cambios de rutas/JSON/permisos/DDL.


## 6.5 Tanda 2 de retiro legacy raíz

Migrados los facades, controllers, DTOs y clientes restantes a slices dueños con puertos públicos
y adapters: `Contratado` (`liquidaciones/contratado`), `Formulario` (`liquidaciones/formulario`),
`CursoCargoNovedad` (`cursos/curso_cargo_novedad`), `DesignacionTool`/`FusionPeriodo`
(`liquidaciones/designacion`), `Contable` y `CuentaMovimiento` (`contabilidad/asientoSueldos` +
`contabilidad/externos`), `MakeLiquidacion`/`LiquidacionProceso`/`AfipContext`
(`liquidaciones/general` y `liquidaciones/contribucion`), `NovedadFile` (`liquidaciones/novedad`),
`Sheet`/`PlanillaNoDocentes`/`Sac` (`reportes/planillas`), `LibroSueldo`
(`reportes/libro_sueldos`), `Mailing` (`comunicaciones/mailing`) y `LiquidacionEtec`
(`liquidaciones/inasistencia`). Legacy raíz: **94 → 31 archivos**, todos técnicos transversales
permitidos; `crossslice` 0; baselines del guard en 0; **1.126 tests verdes**; sin cambios de
rutas/JSON/permisos/DDL.


## 7. Resumen para aprobación

- La estrategia replica el patrón de `tesoreria-core` sin introducir nuevas carpetas puente.
- El orden recomendado es: **guard/inventario → eliminar `crossslice` → disolver `shared` →
  retirar legacy raíz**.
- La verificación es cuantificable por archivos/imports shrink-only, tests completos, guard sin
  excepciones y smoke de endpoints.
- No se toca código hasta que se validen D1–D5.
