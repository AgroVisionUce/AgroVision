package ec.uce.agrovision.architecture;

import static org.junit.jupiter.api.Assertions.*;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class IdentityArchitectureTest {
    private static final Path CLASSES = Path.of("target/classes/ec/uce/agrovision");
    private static final String IDENTITY = "ec/uce/agrovision/modules/identity/";
    private static final Pattern DEPENDENCY = Pattern.compile(
            "L((?:[a-zA-Z_$][\\w$]*/)+[a-zA-Z_$][\\w$]*)|^((?:[a-zA-Z_$][\\w$]*/)+[a-zA-Z_$][\\w$]*)$");

    @Test
    void dominioSoloDependeDeJdkDominioYSoporteComunPuro() throws Exception {
        var classes = classes("modules/identity/domain");
        assertTrue(classes.stream().anyMatch(p -> p.getFileName().toString().equals("Usuario.class")));
        assertTrue(classes.stream().anyMatch(p -> p.getFileName().toString().equals("PoliticaDeRegistro.class")));
        for (var file : classes) assertAllowed(file, IdentityArchitectureTest::domainDependency);
        // El soporte permitido al dominio también debe ser puro y no retornar a infraestructura.
        for (var file : classes("shared")) assertAllowed(file,
                name -> name.startsWith("ec/uce/agrovision/shared/constants/"));
    }

    @Test
    void contratosYDtoNoExponenTiposInternosNiEnGenericos() throws Exception {
        for (var file : classes("modules/identity/contract")) {
            assertAllowed(file, name -> name.startsWith(IDENTITY + "contract/"));
        }
        for (var file : classes("modules/identity/infrastructure/http/dto")) {
            assertAllowed(file, name -> name.startsWith(IDENTITY + "infrastructure/http/dto/")
                    || name.startsWith("jakarta/validation/")
                    || name.equals("ec/uce/agrovision/shared/constants/Expresiones"));
        }
    }

    @Test
    void aplicacionNoDependeDeInfraestructuraNiFrameworks() throws Exception {
        for (var file : classes("modules/identity/application")) {
            assertAllowed(file, name -> name.startsWith(IDENTITY + "application/")
                    || name.startsWith(IDENTITY + "domain/") || name.startsWith(IDENTITY + "contract/"));
        }
    }

    @Test
    void noQuedanClasesDeLosPaquetesAnteriores() {
        assertFalse(Files.exists(CLASSES.resolve("identidad")));
        assertFalse(Files.exists(CLASSES.resolve("shared/domain/Rol.class")));
    }

    @Test
    void detectorReconoceUnaDependenciaProhibidaEnFirmaGenerica() throws Exception {
        var resource = "/" + Fixture.class.getName().replace('.', '/') + ".class";
        try (var in = Fixture.class.getResourceAsStream(resource)) {
            assertNotNull(in);
            var found = dependencies(new DataInputStream(in));
            assertTrue(found.stream()
                    .anyMatch(name -> name.equals("org/springframework/context/ApplicationContext")));
            assertThrows(AssertionError.class, () -> checkDependencies(found,
                    IdentityArchitectureTest::domainDependency, "fixture"));
        }
    }

    private static final class Fixture {
        List<org.springframework.context.ApplicationContext> contextos;
    }

    private static boolean domainDependency(String name) {
        return name.startsWith(IDENTITY + "domain/")
                || name.equals("ec/uce/agrovision/shared/constants/Expresiones");
    }

    private static List<Path> classes(String relative) throws IOException {
        try (var files = Files.walk(CLASSES.resolve(relative))) {
            var result = files.filter(p -> p.toString().endsWith(".class")).toList();
            assertFalse(result.isEmpty(), "Regla arquitectónica sin clases: " + relative);
            return result;
        }
    }

    private static void assertAllowed(Path file, Predicate<String> allowed) throws IOException {
        try (var in = new DataInputStream(Files.newInputStream(file))) {
            checkDependencies(dependencies(in), allowed, file.toString());
        }
    }

    private static void checkDependencies(List<String> dependencies, Predicate<String> allowed, String file) {
        for (var dependency : dependencies) {
            assertTrue(allowed.test(dependency), file + " depende de " + dependency);
        }
    }

    // Las constantes UTF8 del bytecode contienen referencias, descriptores, anotaciones y firmas genéricas.
    // Se comprueban clases reales compiladas, no solo líneas import del código fuente.
    private static List<String> dependencies(DataInputStream in) throws IOException {
        assertEquals(0xCAFEBABE, in.readInt());
        in.readUnsignedShort();
        in.readUnsignedShort();
        int count = in.readUnsignedShort();
        var result = new ArrayList<String>();
        for (int index = 1; index < count; index++) {
            switch (in.readUnsignedByte()) {
                case 1 -> {
                    var matches = DEPENDENCY.matcher(in.readUTF());
                    while (matches.find()) {
                        var dependency = matches.group(1) == null ? matches.group(2) : matches.group(1);
                        if (!dependency.startsWith("java/") && !dependency.startsWith("jdk/")) {
                            result.add(dependency);
                        }
                    }
                }
                case 3, 4, 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                case 5, 6 -> { in.skipNBytes(8); index++; }
                case 7, 8, 16, 19, 20 -> in.skipNBytes(2);
                case 15 -> in.skipNBytes(3);
                default -> throw new IOException("Etiqueta de constant pool no soportada");
            }
        }
        return result;
    }
}
