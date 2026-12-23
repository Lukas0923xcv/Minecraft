import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassTransform;
import java.lang.classfile.CodeTransform;
import java.lang.classfile.instruction.InvokeInstruction;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Java shuffles the order of Set.of() and Map.of() at every start, seeded from the clock. Villagers, piglins and other
 * mobs walk over such sets, so two runs of the same server differ. This writes a copy of java.util.ImmutableCollections
 * with a constant in place of the clock, for --patch-module java.base=DIR. Only the tests use it.
 */
public class FixSetOrder {
    public static void main(String[] args) throws Exception {
        byte[] original;
        try (var in = Object.class.getResourceAsStream("/java/util/ImmutableCollections.class")) {
            original = in.readAllBytes();
        }
        int[] replaced = {0};
        CodeTransform constant = (builder, element) -> {
            if (element instanceof InvokeInstruction call && call.name().equalsString("nanoTime")) {
                builder.loadConstant(Long.getLong("salt", 1234567890123456789L));
                replaced[0]++;
            } else {
                builder.with(element);
            }
        };
        ClassFile classFile = ClassFile.of();
        byte[] patched = classFile.transformClass(classFile.parse(original), ClassTransform.transformingMethodBodies(constant));
        if (replaced[0] != 1) {
            throw new IllegalStateException("expected one call of System.nanoTime, found " + replaced[0]);
        }
        Path target = Path.of(args[0], "java", "util", "ImmutableCollections.class");
        Files.createDirectories(target.getParent());
        Files.write(target, patched);
    }
}
