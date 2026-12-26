# Plan de migración arquitectónica de haberes-core — estrategia `tesoreria-core`

> **Objetivo obligatorio de esta migración.** `haberes-core` debe converger a la misma
> estrategia de organización y comunicación entre slices que `tesoreria-core`. Las carpetas
> `hexagonal/shared` y `hexagonal/crossslice` que existen hoy son **estado transitorio de
> migraciones anteriores**, no el objetivo arquitectónico, y deben desaparecer. La existencia de
> baselines en 0 en el guard actual **no** significa que el objetivo esté cumplido: ese guard
> exime explícitamente esas dos carpetas.

## Objetivo

Dejar los slices de `haberes-core` aislados con el mismo patrón que `tesoreria-core`:

1. Cada slice vive en `hexagonal/<contexto>/<slice>/{domain,application,infrastructure}` y es
   dueño de su dominio, puertos, casos de uso, persistencia, DTOs, mappers, excepciones y
   adaptadores.
2. Cuando un slice necesita datos o una acción de otro slice:
   - el **slice dueño** expone un puerto público de entrada (`domain/ports/in/<UseCase>`);
   - el **slice consumidor** define su propio **gateway outbound** (`domain/ports/out` o
     gateway de aplicación) y lo implementa en su `infrastructure` con un
     `<...GatewayAdapter>` que llama al `domain/ports/in` del dueño;
   - el consumidor usa **read models, requests y excepciones locales**; nunca importa entidades,
     modelos, repositorios, servicios de aplicación ni DTOs de otro slice.
3. No existe una carpeta central `hexagonal/crossslice`. No existe un kernel de dominio
   `hexagonal/shared`. Los catálogos, hubs y reglas actualmente compartidos vuelven al slice
   dueño (o se exponen mediante sus puertos públicos) y los consumidores los resuelven con sus
   propios gateways.
4. `domain/` sólo importa `java.*`, Lombok y su propio dominio.
5. `application/` sólo importa su propio dominio/puertos; no importa otro slice, su propia
   `infrastructure`, clientes Feign, configuración ni paquetes legacy raíz.
6. `infrastructure/` sólo puede llamar a otro slice a través de su puerto público
   `domain/ports/in`; nunca a entidades, modelos, repositorios ni servicios de otro slice.
   Los controllers no importan entidades JPA ni modelos legacy.
7. Se conservan las reglas transversales ya vigentes:
   - toda escritura de negocio pasa por JPA y dispara la auditoría (`AuditCoverageGuardTest`);
   - no se agregan `@Query`, `@EntityGraph`, `@Modifying`, JDBC de negocio ni SQL manual;
   - no se agregan `@RequestParam`; se usan `@PathVariable` o `@RequestBody`;
   - el módulo de auditoría `um.haberes.core.audit.*` sigue siendo el único paquete técnico
     transversal permitido, y eventualmente un único artefacto base de auditoría equivalente al
     `Auditable` de `tesoreria-core`, fuera de `hexagonal/shared`;
   - se preservan rutas REST, contratos JSON, permisos, transacciones, auditoría y DDL.

## Estrategia objetivo vs. estado transitorio actual

| Aspecto | Objetivo (`tesoreria-core`) | Estado actual de `haberes-core` |
|---|---|---|
| Comunicación entre slices | Puerto público `domain/ports/in` del dueño + gateway outbound local del consumidor | Contratos centrales en `hexagonal/crossslice` y vistas `*View` |
| Catálogos y hubs compartidos | Cada slice dueño con sus puertos públicos | `hexagonal/shared` como kernel central |
| Adaptadores cruzados/legacy | Gateways/adaptadores en la infraestructura del slice correspondiente | Adaptadores agrupados en puntos de `hexagonal/crossslice` |
| Guard de arquitectura | Prohíbe cross-slice fuera de `domain/ports/in` y no tiene carpetas puente | Guard objetivo de Ola 1 con baselines shrink-only de deuda transitoria |
| Legacy raíz | Paquetes raíz legacy retirados/migrados a slices | Quedan paquetes raíz activos y adaptadores puente |

## Estado actual tras Ola 3 (shared disuelto)

- La suite completa está en **1.111 tests verdes** y el contenedor fue reconstruido y verificado.
- `src/main/java/um/haberes/core/hexagonal/shared` **ya no existe**: sus 174 archivos se
  reubicaron en el slice dueño correspondiente (`configuracion`, `contabilidad`, `cursos`,
  `etec`, `liquidaciones`, `reglas`) y se eliminaron todas las carpetas vacías debajo de `src`.
- `hexagonal/crossslice` conserva **47 archivos** (adapters legacy y de persistencia que aún
  dependen de `shared` movido o de legacy raíz; se retiran en Ola 4).
- El `CrossSliceArchitectureGuardTest` sigue activo con baselines shrink-only. Al disolver
  `shared` quedó expuesta deuda que antes estaba oculta en esa carpeta:
  - `shared-files`: **0**
  - `crossslice-files`: **47**
  - `domain-imports`: **10**
  - `application-imports`: **35**
  - `infrastructure-imports`: **29**
  - `cross-slice`: **73**
  - `legacy-root`: **0**
  - `controller-entity`: **0**
  - `structure` / `@Query` / `@EntityGraph`: **0**
- Las violaciones expuestas (`cross-slice`, `legacy-root` y las de capas de slices que
  importan clases recién reubicadas) se limpian en Ola 4 al migrar a puertos/gateways y retirar
  el legacy raíz. `docs/deuda-rendimiento-legacy.md` mantiene la deuda de rendimiento.

## Inventario de trabajo y destino de cada pieza

| Pieza actual | Destino objetivo |
|---|---|
| Contratos/vistas de `hexagonal/crossslice` | Reemplazar por un puerto público en `domain/ports/in` del slice dueño y un gateway outbound local en cada consumidor; las vistas pasan a read models locales del consumidor |
| Adaptadores de `hexagonal/crossslice` hacia otros slices | `<Gateway>Adapter` en `infrastructure` del slice consumidor llamando al `domain/ports/in` del dueño |
| Adaptadores legacy dentro de `crossslice` | Gateway/adaptador en la infraestructura del slice dueño de la operación; dejar el legacy raíz detrás de esa frontera hasta retirarlo |
| Catálogos maestros de `shared` (`persona`, `dependencia`, `facultad`, `geográfica`, `categoría`, `código`, `cursos`) | Volver al slice dueño (`personas/persona`, `dependencias/facultad`, etc.) con puertos públicos y gateways en los consumidores |
| Hubs ETEC, liquidaciones, contabilidad, recibo y reglas de `shared` | Reubicar en sus slices dueños y exponer únicamente los puertos públicos que necesiten los demás slices |
| `shared/audit/AuditableEntity` y `shared/util` | Mantener sólo un artefacto técnico transversal mínimo, claramente documentado y fuera de `hexagonal/shared` (como `Auditable` en `tesoreria-core`) |
| Paquetes legacy raíz (`model`, `service`, `repository`, `client`, `exception`) | Migrar los endpoints/consumidores activos a slices y retirar los paquetes raíz, preservando rutas y JSON |

## Fases de ejecución

### Fase 0 — Objetivo documentado (esta corrección)

- Este documento, `README.md`, `AGENTS.md` y el diagrama de arquitectura deben dejar explícito
  que la estrategia objetivo es la de `tesoreria-core` y que `crossslice`/`shared` son deuda
  transitoria a eliminar.
- No se modifica código de producción ni tests en esta fase.

### Fase 1 — Endurecer el criterio y congelar la dirección (Ola 1 implementada)

- Ola 2 parcial y tandas Opción 1: base D1 (Auditable/util a paquete técnico raíz), `facultad` y `geografica` movidos a slices (shared 233 → 204; domain 194 → 186; application 245 → 236; infrastructure 146 → 111); 11 contratos migrados (`CargoLiquidacionPeriodo`,
  `ReciboMaestros`, `UsuarioAuth`, `ContableLegacy`, `AsientoSueldosDatos`, `Actividad`,
  `Antiguedad`, `Proceso`, `CargoClase`, `Control` y `LegajoControl`) con slices/ports/gateways
  locales; `crossslice` 96 → 67 archivos. El resto queda pendiente por dependencias de
  `shared`/legacy raíz.
- Implementada la Ola 1 en `CrossSliceArchitectureGuardTest`:
  - tests de archivos nuevos en `shared` y `crossslice` (snapshot shrink-only);
  - `domain` solo `java.*`, Lombok y slice propio;
  - `application` sin otro slice (incluye `shared`/`crossslice`), infraestructura propia ni
    legacy raíz;
  - `infrastructure` solo `domain/ports/in` ajeno, sin `shared`/`crossslice` ni legacy raíz;
  - controllers sin entidades JPA ni modelos legacy;
  - `legacy-root-baseline.txt` en 0.
- Baselines actuales de deuda transitoria tras Ola 3: `shared-files` **0**,
  `crossslice-files` 47, `domain-imports` 10, `application-imports` 35,
  `infrastructure-imports` 29, `cross-slice` 73, `legacy-root` 0, `controller-entity` 0 (Ola 4.2).
  Suite completa: **1.111 tests verdes**; contenedor reconstruido y smoke OK.

### Fase 2 — Migrar `crossslice` a puertos y gateways por slice

- Empezar por contratos chicos y de menor acoplamiento (`Actividad`, `ReciboMaestros`,
  `CargoLiquidacionPeriodo`, `UsuarioAuth`, etc.) y continuar por los de liquidaciones.
- En cada contrato:
  1. crear el puerto público de entrada en el slice dueño;
  2. crear el gateway outbound y su adaptador en el slice consumidor;
  3. eliminar el contrato/vistas/adaptador de `crossslice` y actualizar tests;
  4. ejecutar `CrossSliceArchitectureGuardTest` y `mvn clean test`.

### Fase 3 — Disolver `hexagonal/shared`

- Mover cada catálogo/hub al slice dueño; los consumidores pasan a usar sus puertos/gateways.
- Mantener separado únicamente el mínimo técnico transversal de auditoría/utilidades, con el
  mismo tratamiento que `tesoreria-core` da a `Auditable`.
- Eliminar `hexagonal/shared` al terminar.

### Fase 4 — Cerrar el guard objetivo y retirar legacy raíz

- Eliminar las excepciones de `crossslice`/`shared` del guard y alinear sus reglas con las de
  `tesoreria-core` (`domain` puro, `application` sin otros slices ni infraestructura/legacy,
  `infrastructure` sólo por `domain/ports/in`, controllers sin entidades/modelos legacy).
- Migrar los endpoints/consumidores que aún dependen de paquetes raíz y retirar el legacy que
  quede sin uso, preservando contratos REST/JSON.
- Verificar con `mvn clean test`, reconstrucción de contenedor y smoke test.

### Avance Ola 4.2 — clúster Cursos/CursoDesarraigo

Se desacopla `cursos/curso` de `facultad`/`geografica`/`curso_cargo`: `Curso` usa read models locales
(`FacultadResumen`, `GeograficaResumen`), gateways `FacultadCursoGateway`/`GeograficaCursoGateway`
y `CursoCargoIdsGateway`; `CursoEntity` queda con IDs escalares; se agregan DTOs locales y mapper
propio. `CursoDesarraigoEntity` queda sin asociación JPA a `CursoEntity`. `CrossSliceArchitectureGuard`:
`cross-slice` 80 → **73**, `domain` 11 → **10**, `application` 36 → **35**, `infrastructure` 34 → **29**;
`legacy-root`, `controller-entity`, `shared` y estructura siguen en 0. **1.113 tests verdes**.

### Deuda abierta: rendimiento legacy

La migración de contratos **no corrige por sí sola** el costo N+1 del modelo legacy. El
padrón general (`GET /api/haberes/core/liquidacion-general/{anho}/{mes}`, ~40 s para ~2.000
legajos) y el control de acreditación (~28 s) quedan registrados para retomar después de
`CargoLiquidacion`/Ola 3: ver [`deuda-rendimiento-legacy.md`](deuda-rendimiento-legacy.md).

### Avance Ola 4 — exportaciones de slices

- **Ola 4.1:** legacy raíz expuesto y controller en 0 (`legacy-root: 5→0`, `controller-entity: 1→0`).
- **Ola 4.2:** `Curso`/`CursoDesarraigo` migrados (`cross-slice: 80→73`, `domain: 11→10`, `application: 36→35`, `infrastructure: 34→29`).
- **Ola 4.3:** `Item` y `Novedad` migrados a read models/gateways/DTOs locales, entidades escalares y mappers con puertos públicos; `cross-slice: 73→63`, `domain: 10→8`, `infrastructure: 29→21`, tests 1.113 verdes.
- **Ola 4.4:** `Cargo`, `CargoLiquidacion` y `Categoria` migrados a modelos locales, puertos públicos y adapters sin imports cruzados; `cross-slice: 63→38`, `domain: 8→4`, `application: 35→23`, `infrastructure: 21→12`.
- **Ola 4.5:** `CursoCargo` y `CursoFusion` migrados a modelos/DTOs locales y mappers con puertos públicos; repositorios/adaptadores escalarizados; `cross-slice: 38→28`, `domain: 4→2`, `infrastructure: 12→4`; tests 1.113 verdes.
- **Ola 4.4:** clúster `Cargo`/`CargoLiquidacion`/`Categoria` migrado: modelos locales de lectura/generación, gateways `CategoriaGeneracionGateway`/`LiquidacionGeneracionGuardGateway`, mappers con puertos públicos, entidades/consultas escalares y adaptación de generación/DTOs/tests; `cross-slice: 63→38`, `domain: 8→4`, `application: 35→23`, `infrastructure: 21→12`, `controller-entity: 1→0`; tests 1.113 verdes.
- **Ola 4.6 — cierre de clústeres ETEC y no-ETEC:** quedan adaptados ETEC (`asignacion_cargo`, `catalogo`, `control`, `escala_hora`, `liquidacion`, `presentismo`, `presentismo_horas`), contabilidad (`asientoSueldos`, `legajo_contabilidad`), `archivoacreditacion`, `contribucion`, `general`, `individual` + reglas en slice dueño, `item_detalle`, `liquidacion` (persona/dependencia locales y entidades sin asociaciones), `recibo`, `persona` (`GetNoDocentes`), `empresa`, con gateways/adapters y tests actualizados. Todos los baselines de violaciones de slices quedan en **0**: `cross-slice 0`, `domain-imports 0`, `application-imports 0`, `infrastructure-imports 0`, `controller-entity 0`, `legacy-root 0`, `shared-files 0`, `structure/query/entity-graph 0`; `crossslice-files` se mantiene en **47** adapters legacy (39 importan root legacy; 8 limpios). Suite completa: **1.116 tests verdes**; sin cambios de rutas, JSON, permisos ni DDL.
- **Ola 4.7 — adapters clean fuera de `crossslice`:** los 8 adapters que no dependían de legacy raíz se migraron a infraestructura de sus slices dueños (`liquidaciones/bono/infrastructure/adapter`: 4; `personas/persona/infrastructure/adapter`: 2) usando puertos públicos del dueño, y se eliminaron los archivos/mappers correspondientes (`PersonaFiscalView`/Mapper incluidos). `crossslice-files`: **47 → 39** (todos los restantes dependen de legacy raíz). Suite: **1.123 tests verdes**; sin cambios de rutas, JSON ni DDL.
- **Ola 4.8–4.14 — Ola A por clústeres (rutas/JSON preservados):** se migran a slices dueños y puertos públicos los clústeres `Actividad`, `Antigüedad`, `Novedad` (incl. `NovedadExiste`), `Persona` (Contacto/MailValidator/PersonaSearch), `Seguridad` (Usuario/auth/seguridad), `Control` + `ModoLiquidación`, `LegajoControl`, `Código`/`CodigoGrupo` + `ItemVersion`, `Categoría` + `CategoriaPeriodo` + `Designación`, `CargoLiquidacionPeriodo`/versión de cargos, `LiquidaciónPeriodo`/versión, `BonoImpresión`, `ReciboMaestros` y `SeguridadSocial`/escritura de asiento de sueldos. Se eliminan los adaptadores `crossslice` correspondientes y los paquetes legacy raíz asociados; los repositorios se resuelven con derived queries/Criteria (sin `@Query`/SQL manual). `crossslice-files`: **47 → 9**; `legacy-root` y demás baselines de slices en **0**; **1.126 tests verdes** (incluye guard e integración H2). Quedan 9 adapters `crossslice` y clústeres legacy raíz de borde (`ArchivoAcreditación`/`LegajoBanco`/`Excluido`/`OrdenPago`, `BonoLote`, `CargoClase`, `Contable`/`AsientoSueldosDatos`, `ProcesoLiquidacion`, `Contribucion`/`AfipContext`, `LegacyGeneracionCargos`) para la siguiente tanda.
- **Ola 4.15–4.22 — segunda tanda Opción A:** se agregan slices `contabilidad/externos` (Ejercicio/Cuenta/ProveedorMovimiento con clientes Feign propios), `liquidaciones/excluido` y `liquidaciones/legajo_banco` (consultas batch con puertos públicos); se migran `OrdenPago` a `acreditacion_pago`, `Acreditación bancaria` a infraestructura de `archivoacreditacion`, el clúster `CargoClase` completo (`Clase`, `CargoClase`, `CargoClasePeriodo`, `CargoClaseDetalle`, `CargoClaseTool` y controllers), las vistas/controllers/servicios de `TotalMensual`, `TotalSalida`, `ImputadoSueldo`, `ImputadoAporte`, `ImputadoTotal` y `AsientoSueldosDatosGatewayAdapter`, y `GeneracionCargosDatosAdapter` (ex `LegacyGeneracionCargosAdapter`) a `cargo_liquidacion/infrastructure/adapter` usando sólo puertos públicos. Se actualizan `SheetService`, `LibroSueldoService`, `BonoLoteJpaAdapter`, `ContableService`, `MakeLiquidacionService`, `AfipContextService` y tests/integraciones; se preservan contratos (se mapean DTOs para `FormularioAsignacionCargo` sin `created/updated` y se corrigen imports de infraestructura). `crossslice-files`: **9 → 4**; `legacy-root` y demás baselines de slices en **0**; **1.126 tests verdes** (clean test, incluye guard e H2). Pendientes: 4 adapters `crossslice` (`BonoLote`, `ContableLegacy`, `ControlPeriodo`, `ProcesoLiquidacion`) y ~202 archivos legacy raíz, concentrados en facades grandes (`MakeLiquidacionService`, `ContableService`, `SheetService`, `LibroSueldoService`, `DesignacionToolService`, `AfipContextService`) y catálogos/consultas legacy menores.
- **Ola 4.23–4.26 — cierre de adapters `crossslice`:** se migran los últimos 4 adapters root-backed: `ProcesoLiquidacionAdapter` (puerto `EjecutarLiquidacionLegacyUseCase` implementado por `MakeLiquidacionService`), `ContableLegacyGatewayAdapter` (`ContableLegacyUseCase` implementado por `ContableService`), `ContribucionControlPeriodoGatewayAdapter` (con `CalcularContextoAfipContribucionUseCase` y `ContextoAfipContribucionLegacyAdapter` para `AfipContextService`) y `BonoLoteJpaAdapter` a `liquidaciones/bono/infrastructure/adapter`. Se agrega el slice `liquidaciones/adicional` (CRUD/controller/rutas/JSON de `LiquidacionAdicional` y batch por legajos) y puertos batch públicos para items, `CursoCargo` y `CargoLiquidacion`; se actualizan `MakeLiquidacionService`, `ContableService`, `SheetService`, `BonoLoteJpaAdapter`, tests e integraciones. `crossslice-files`: **4 → 0**; todos los baselines del guard en **0**; **1.126 tests verdes** (clean test, H2 e integración incluidos); sin cambios de rutas/JSON/permisos/DDL.
- **Ola 4.27 — tanda 1 (clústeres chicos y vistas):** se migran a slices dueños preservando rutas/JSON/permisos/DDL: `AdicionalCursoRango`/`AdicionalCursoTabla` a `liquidaciones/adicional`; `AfipConceptoSueldo` a `liquidaciones/codigo` (búsqueda Criteria local); `AfipSituacion` a `liquidaciones/afip` y `Situacion` a `liquidaciones/situacion`; `Build` a `configuracion/build`, `ConversionLog` a `configuracion/conversionlog`, `Lectivo` a `cursos/lectivo` y `Nivel` a `cursos/curso`; `Anotador` a `liquidaciones/anotador` (gateway de personas por puerto público); `NovedadUpload` a `liquidaciones/novedad`; `InasistenciaDescuento`/`LegajoInasistencia` a `liquidaciones/inasistencia`; vistas/controllers/servicios de `AsignadoCategoria`, `AsignadoClase`, `CargoLiquidacionDocente`, `CargoLiquidacionNoDocente`, `DocenteDesignacion`, `LegajoCursoCantidad`, `NovedadAcumulado`, `NovedadDuplicada`, `TotalItem` y `TotalNovedad` a sus slices dueños con entidades/adaptadores separados. Se actualizan facades consumidores (`MakeLiquidacionService`, `NovedadFileService`, `SheetService`, `LiquidacionEtecService`), tests e integraciones. Legacy raíz: **198 → 94 archivos**; `crossslice` 0 y todos los baselines del guard en 0; **1.126 tests verdes** (clean test) y smoke OK. Quedan facades grandes y catálogos/controllers raíz para la tanda 2.
- **Ola 4.28 — tanda 2 (facades y controllers legacy):** se migran a slices dueños preservando rutas/JSON/permisos/DDL: `Contratado`/clientes Feign a `liquidaciones/contratado`; `FormularioAsignacionCargo`/`FormularioImprimir` a `liquidaciones/formulario`; `CursoCargoNovedad`/tool a `cursos/curso_cargo_novedad`; `DesignacionTool`/`FusionPeriodo` a `liquidaciones/designacion`; `Contable`/DTOs de imputación y `CuentaMovimiento` externo a `contabilidad/asientoSueldos` + `contabilidad/externos`; `MakeLiquidacion`/`MakeLiquidacionGeneral`/`LiquidacionProceso`/`LiquidacionState`/`AfipContextService`/`ContextoAfipContribucionLegacyAdapter` a `liquidaciones/general` + `liquidaciones/contribucion`; `NovedadFile`/excepciones comunes a `liquidaciones/novedad`; `Sheet`/`PlanillaNoDocentes`/`Sac` a `reportes/planillas`; `LibroSueldo` a `reportes/libro_sueldos`; `Mailing` a `comunicaciones/mailing`; `LiquidacionEtec` a `liquidaciones/inasistencia` y se eliminan `FacultadCarreraEntity`/`FacultadMateriaEntity` sin uso. Se agregan/adaptan puertos públicos y tests. Legacy raíz: **94 → 31 archivos**, todos técnicos transversales permitidos (`audit/*`, `util/*`, `model/AuditableEntity`, `HaberesApplication`, `configuration/HaberesConfiguration`); `crossslice` 0; todos los baselines del guard en 0; **1.126 tests verdes** (clean test); sin regresiones de rutas/JSON/permisos/DDL.
- **Cierre Ola 4:** el legacy raíz de negocio quedó retirado; sólo permanecen el mínimo técnico transversal (`audit`, `util`, `AuditableEntity`, `HaberesApplication`, `HaberesConfiguration`). `hexagonal/crossslice` en **0** y todos los baselines del guard en **0**. La deuda de rendimiento queda separada en `docs/deuda-rendimiento-legacy.md`; D5 (commits/PR) sigue diferida.
 retirar los paquetes legacy raíz aún activos (~94 archivos; facades grandes `MakeLiquidacionService`, `ContableService`, `SheetService`, `LibroSueldoService`, `DesignacionToolService`, `AfipContextService`, catálogos/consultas/controllers menores). `hexagonal/crossslice` quedó en **0 archivos** y su baseline vacío; no se agregan archivos nuevos. La deuda de rendimiento queda separada en `docs/deuda-rendimiento-legacy.md`.

## Reglas de trabajo durante la migración

- No agregar archivos nuevos en `hexagonal/crossslice` ni en `hexagonal/shared`.
- No usar `crossslice` ni `shared` como atajo para nuevas dependencias entre slices.
- No cambiar comportamiento: rutas, DTOs/JSON, permisos, transacciones, auditoría y DDL se
  preservan en cada paso.
- Cada paso debe dejar `CrossSliceArchitectureGuardTest`, `AuditCoverageGuardTest` y la suite
  completa en verde.


## Estrategia detallada de ejecución

La estrategia por oleadas, el inventario medido, las decisiones abiertas (D1–D5) y los gates de
verificación están en [`estrategia-migracion-tesoreria-core.md`](estrategia-migracion-tesoreria-core.md).

## Referencias

- Estrategia de referencia: `tesoreria-core`,
  `src/test/java/um/tesoreria/core/architecture/CrossSliceArchitectureGuardTest.java`.
- Guard actual de `haberes-core`:
  `src/test/java/um/haberes/core/architecture/CrossSliceArchitectureGuardTest.java`.
- Baseline actual (foto transitoria, no métrica de objetivo):
  `src/test/resources/architecture/`.
