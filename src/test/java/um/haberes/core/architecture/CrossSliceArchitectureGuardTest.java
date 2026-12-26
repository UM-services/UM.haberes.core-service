package um.haberes.core.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guardrail de arquitectura para los slices hexagonales de haberes-core.
 *
 * <p>Objetivo de la migración: replicar la estrategia de {@code tesoreria-core}.</p>
 * <ul>
 *   <li><b>Objetivo final:</b> sin {@code hexagonal/crossslice} ni {@code hexagonal/shared};
 *       comunicación entre slices sólo por {@code domain/ports/in} del dueño y gateway outbound
 *       local del consumidor.</li>
 *   <li><b>Estado transitorio congelado:</b> los archivos que hoy existen en {@code shared} y
 *       {@code crossslice} quedan en baselines shrink-only; no se pueden agregar archivos nuevos
 *       ni nuevos imports a esas carpetas.</li>
 *   <li>{@code domain/} sólo importa {@code java.*}, Lombok y su propio slice.</li>
 *   <li>{@code application/} no importa otro slice (incluidos {@code shared}/{@code crossslice}),
 *       su propia {@code infrastructure/} ni paquetes legacy raíz.</li>
 *   <li>{@code infrastructure/} sólo puede importar otro slice a través de
 *       {@code domain/ports/in}; prohibido importar {@code shared}/{@code crossslice} o legacy raíz.
 *       Se exceptúan las anotaciones de seguridad ({@code RequierePermiso}/{@code Identidad}) y el
 *       módulo transversal de auditoría ({@code um.haberes.core.audit.*}).</li>
 *   <li>Los controllers no importan entidades JPA ni modelos legacy.</li>
 *   <li>Todo archivo de un slice vive bajo {@code domain/}, {@code application/} o
 *       {@code infrastructure/}.</li>
 *   <li>No se agregan {@code @Query} ni {@code @EntityGraph}.</li>
 * </ul>
 *
 * <p>Las baselines viven en {@code src/test/resources/architecture/} y son shrink-only:
 * un archivo nuevo que viole una regla rompe el test y, cuando un archivo de la baseline
 * queda limpio o se elimina, hay que quitar su entrada.</p>
 */
class CrossSliceArchitectureGuardTest {

    private static final Path MAIN_JAVA_ROOT = Path.of(System.getProperty("user.dir"), "src/main/java");
    private static final Path HEXAGONAL_ROOT = MAIN_JAVA_ROOT.resolve("um/haberes/core/hexagonal");
    private static final Path BASELINE_DIR = Path.of(System.getProperty("user.dir"), "src/test/resources/architecture");
    private static final String HEXAGONAL_PACKAGE = "um.haberes.core.hexagonal.";
    private static final Pattern IMPORT_PATTERN = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.*]+);", Pattern.MULTILINE);
    private static final Set<String> LAYERS = Set.of("domain", "application", "infrastructure");
    private static final Set<String> ALLOWED_CROSS_CUTTING_IMPORTS = Set.of(
            "um.haberes.core.hexagonal.seguridad.infrastructure.security.RequierePermiso",
            "um.haberes.core.hexagonal.seguridad.infrastructure.security.Identidad");
    private static final Set<String> ALLOWED_CROSS_CUTTING_ROOT_PREFIXES = Set.of(
            "um.haberes.core.audit.", "um.haberes.core.util.");
    private static final String ALLOWED_TECHNICAL_MODEL = "um.haberes.core.model.AuditableEntity";

    @Test
    void noHayImportsCruzadosEntreSlices() throws IOException {
        assertBaseline("cross-slice-baseline.txt", crossSliceViolations(),
                "Imports directos entre slices. Pasá por domain/ports/in del dueño con un gateway "
                        + "outbound local; no agregues puentes nuevos.");
    }

    @Test
    void todosLosArchivosHexagonalesPertenecenAUnaCapaReconocida() throws IOException {
        assertBaseline("structure-baseline.txt", structureViolations(),
                "Archivos bajo hexagonal fuera de domain/application/infrastructure.");
    }

    @Test
    void domainSoloImportaJavaLombokYSuPropioSlice() throws IOException {
        assertBaseline("domain-imports-baseline.txt", domainImportViolations(),
                "Imports no permitidos en domain. Usá modelos propios del slice; el objetivo elimina shared/crossslice.");
    }

    @Test
    void applicationNoImportaOtroSliceInfrastructurePropiaNiLegacyRaiz() throws IOException {
        assertBaseline("application-imports-baseline.txt", applicationImportViolations(),
                "application importa otro slice (shared/crossslice incluidos), su infraestructura o legacy raíz. "
                        + "Usá puertos/gateways propios.");
    }

    @Test
    void noHayArchivosNuevosEnShared() throws IOException {
        assertBaseline("shared-files-baseline.txt", filesUnderShared(),
                "No se agregan archivos nuevos en hexagonal/shared; es deuda transitoria a eliminar.");
    }

    @Test
    void noHayArchivosNuevosEnCrossSlice() throws IOException {
        assertBaseline("crossslice-files-baseline.txt", filesUnderCrossslice(),
                "No se agregan archivos nuevos en hexagonal/crossslice; es deuda transitoria a eliminar.");
    }

    @Test
    void infrastructureSoloImportaPuertosPublicosDeOtroSlice() throws IOException {
        assertBaseline("infrastructure-imports-baseline.txt", infrastructureImportViolations(),
                "infrastructure importa shared/crossslice, otro slice fuera de domain/ports/in o legacy raíz.");
    }

    @Test
    void controllersNoImportanEntidadesNiModelosLegacy() throws IOException {
        assertBaseline("controller-entity-baseline.txt", controllerEntityViolations(),
                "Controllers con imports de entidades JPA o modelos legacy. Exponé DTOs propios del slice.");
    }

    @Test
    void slicesHexagonalesNoIncorporanNuevosImportsLegacyRaiz() throws IOException {
        assertBaseline("legacy-root-baseline.txt", legacyRootViolations(),
                "Imports nuevos desde hexagonal hacia paquetes legacy raíz (um.haberes.core.* fuera de hexagonal). "
                        + "Mové el acceso detrás de crossslice o de un puerto del slice.");
    }

    @Test
    void noSeAgreganAnotacionesQuery() throws IOException {
        assertBaseline("query-annotation-baseline.txt", annotatedFiles("Query"),
                "Archivos con @Query. Usá derived queries o Criteria API.");
    }

    @Test
    void noSeAgreganAnotacionesEntityGraph() throws IOException {
        assertBaseline("entity-graph-baseline.txt", annotatedFiles("EntityGraph"),
                "No se permiten @EntityGraph.");
    }

    private void assertBaseline(String baselineFile, Set<String> current, String message) throws IOException {
        Set<String> baseline = readBaseline(baselineFile);

        List<String> nuevos = current.stream()
                .filter(path -> !baseline.contains(path))
                .sorted()
                .toList();
        assertThat(nuevos)
                .withFailMessage(() -> """
                        %s
                        Archivos nuevos:
                        %s
                        Actualizá la implementación; no agregues entradas a %s.""".formatted(
                        message, String.join("\n", nuevos), baselineFile))
                .isEmpty();

        List<String> obsoletos = baseline.stream()
                .filter(path -> !current.contains(path))
                .sorted()
                .toList();
        assertThat(obsoletos)
                .withFailMessage(() -> """
                        La baseline %s tiene entradas que ya no violan la regla (archivo limpio o eliminado):
                        %s
                        Quitalas de src/test/resources/architecture/%s.""".formatted(
                        baselineFile, String.join("\n", obsoletos), baselineFile))
                .isEmpty();
    }

    private Set<String> crossSliceViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts)) {
                continue;
            }
            String key = key(file);
            String ownPackage = ownPackage(parts);
            boolean infrastructure = "infrastructure".equals(layerOf(parts));
            for (String imported : imports(file)) {
                if (isCrossSliceImport(ownPackage, imported, infrastructure)) {
                    violations.add(key);
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> structureViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts)) {
                continue;
            }
            if (layerOf(parts) == null) {
                violations.add(key(file));
            }
        }
        return violations;
    }

    private Set<String> domainImportViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts) || !"domain".equals(layerOf(parts))) {
                continue;
            }
            String ownPackage = ownPackage(parts);
            for (String imported : imports(file)) {
                if (!(imported.startsWith("java.")
                        || imported.startsWith("lombok.")
                        || imported.startsWith(ownPackage + ".")
                        || imported.equals(ALLOWED_TECHNICAL_MODEL)
                        || imported.startsWith("um.haberes.core.util."))) {
                    violations.add(key(file));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> applicationImportViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts) || !"application".equals(layerOf(parts))) {
                continue;
            }
            String ownPackage = ownPackage(parts);
            for (String imported : imports(file)) {
                if ((imported.startsWith(HEXAGONAL_PACKAGE) && !imported.startsWith(ownPackage + "."))
                        || imported.startsWith(ownPackage + ".infrastructure.")
                        || isNonTransversalLegacyRoot(imported)) {
                    violations.add(key(file));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> legacyRootViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts)) {
                continue;
            }
            for (String imported : imports(file)) {
                if (isNonTransversalLegacyRoot(imported)) {
                    violations.add(key(file));
                    break;
                }
            }
        }
        return violations;
    }

    private boolean isNonTransversalLegacyRoot(String imported) {
        return imported.startsWith("um.haberes.core.")
                && !imported.startsWith("um.haberes.core.hexagonal.")
                && !imported.equals(ALLOWED_TECHNICAL_MODEL)
                && ALLOWED_CROSS_CUTTING_ROOT_PREFIXES.stream().noneMatch(imported::startsWith);
    }

    private boolean isCrossSliceImport(String ownPackage, String imported, boolean infrastructure) {
        if (!imported.startsWith(HEXAGONAL_PACKAGE)) {
            return false;
        }
        if (imported.startsWith(HEXAGONAL_PACKAGE + "crossslice.")
                || imported.startsWith(HEXAGONAL_PACKAGE + "shared.")
                || ALLOWED_CROSS_CUTTING_IMPORTS.contains(imported)) {
            return false;
        }
        if (infrastructure && imported.contains(".domain.ports.in.")) {
            return false;
        }
        return !imported.startsWith(ownPackage + ".");
    }

    private Set<String> filesUnderShared() throws IOException {
        return filesUnder(HEXAGONAL_ROOT.resolve("shared"));
    }

    private Set<String> filesUnderCrossslice() throws IOException {
        return filesUnder(HEXAGONAL_ROOT.resolve("crossslice"));
    }

    private Set<String> filesUnder(Path root) throws IOException {
        Set<String> files = new LinkedHashSet<>();
        for (Path file : javaFiles(root)) {
            files.add(key(file));
        }
        return files;
    }

    private Set<String> infrastructureImportViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts) || !"infrastructure".equals(layerOf(parts))) {
                continue;
            }
            String ownPackage = ownPackage(parts);
            for (String imported : imports(file)) {
                if (isForbiddenInfrastructureImport(ownPackage, imported)) {
                    violations.add(key(file));
                    break;
                }
            }
        }
        return violations;
    }

    private boolean isForbiddenInfrastructureImport(String ownPackage, String imported) {
        if (imported.startsWith(HEXAGONAL_PACKAGE + "shared.")
                || imported.startsWith(HEXAGONAL_PACKAGE + "crossslice.")) {
            return true;
        }
        if (imported.startsWith(HEXAGONAL_PACKAGE)) {
            if (imported.startsWith(ownPackage + ".")) {
                return false;
            }
            return !ALLOWED_CROSS_CUTTING_IMPORTS.contains(imported)
                    && !imported.contains(".domain.ports.in.");
        }
        return isNonTransversalLegacyRoot(imported);
    }

    private Set<String> controllerEntityViolations() throws IOException {
        Set<String> violations = new LinkedHashSet<>();
        for (Path file : javaFiles(HEXAGONAL_ROOT)) {
            List<String> parts = parts(HEXAGONAL_ROOT.relativize(file));
            if (isBridge(parts)
                    || !file.getFileName().toString().endsWith("Controller.java")
                    || !parts.contains("infrastructure")
                    || !parts.contains("web")
                    || !parts.contains("controller")) {
                continue;
            }
            for (String imported : imports(file)) {
                if ((imported.startsWith("um.haberes.core.model.")
                        && !imported.equals(ALLOWED_TECHNICAL_MODEL))
                        || imported.contains(".infrastructure.persistence.entity.")
                        || imported.contains(".legacy.model.")) {
                    violations.add(key(file));
                    break;
                }
            }
        }
        return violations;
    }

    private Set<String> annotatedFiles(String annotation) throws IOException {
        Set<String> files = new LinkedHashSet<>();
        Pattern pattern = Pattern.compile("^@(?:[\\w]+\\.)*" + annotation + "\\b.*");
        for (Path file : javaFiles(MAIN_JAVA_ROOT)) {
            boolean found = Files.readAllLines(file).stream()
                    .anyMatch(line -> pattern.matcher(line.trim()).matches());
            if (found) {
                files.add(key(file));
            }
        }
        return files;
    }

    private Set<String> readBaseline(String file) throws IOException {
        Set<String> entries = new LinkedHashSet<>();
        for (String line : Files.readAllLines(BASELINE_DIR.resolve(file))) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private Set<String> imports(Path file) throws IOException {
        Set<String> imports = new LinkedHashSet<>();
        Matcher matcher = IMPORT_PATTERN.matcher(Files.readString(file));
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return List.of();
        }
        try (var stream = Files.walk(root)) {
            return stream.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }

    private List<String> parts(Path relative) {
        List<String> parts = new ArrayList<>();
        for (Path part : relative) {
            parts.add(part.toString());
        }
        return parts;
    }

    private boolean isBridge(List<String> parts) {
        return !parts.isEmpty()
                && ("crossslice".equals(parts.getFirst()) || "shared".equals(parts.getFirst()));
    }

    private String ownPackage(List<String> parts) {
        String slice = (parts.size() >= 2 && !LAYERS.contains(parts.get(1)))
                ? parts.get(0) + "." + parts.get(1)
                : parts.getFirst();
        return HEXAGONAL_PACKAGE + slice;
    }

    private String layerOf(List<String> parts) {
        for (String part : parts) {
            if (LAYERS.contains(part)) {
                return part;
            }
        }
        return null;
    }

    private String key(Path file) {
        return MAIN_JAVA_ROOT.relativize(file).toString().replace('\\', '/');
    }
}
