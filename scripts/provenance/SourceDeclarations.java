import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/** Parse declarations only. No dependency resolution, annotation processing or code execution. */
public final class SourceDeclarations {
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        List<Path> paths = Files.readAllLines(Path.of(args[1]), StandardCharsets.UTF_8).stream()
                .map(root::resolve).toList();
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("A JDK is required");
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none", "--release", "21"), null,
                    manager.getJavaFileObjectsFromPaths(paths));
            for (CompilationUnitTree unit : task.parse()) {
                String path = root.relativize(Path.of(unit.getSourceFile().toUri())).toString().replace('\\', '/');
                String pkg = unit.getPackageName() == null ? "" : unit.getPackageName().toString();
                new TreeScanner<Void, String>() {
                    @Override public Void visitClass(ClassTree tree, String owner) {
                        String simple = tree.getSimpleName().toString();
                        // Anonymous classes do not have a stable source declaration identity.
                        if (simple.isEmpty()) return super.visitClass(tree, owner);
                        String name = owner.isEmpty() ? simple : owner + "$" + simple;
                        TreeSet<String> members = new TreeSet<>();
                        for (Tree member : tree.getMembers()) {
                            if (member instanceof MethodTree method && !method.getName().contentEquals("<init>")) {
                                members.add("m:" + method.getName() + ":" + method.getParameters().size());
                            } else if (member instanceof VariableTree field) {
                                members.add("f:" + field.getName());
                            }
                        }
                        List<String> bases = new ArrayList<>();
                        if (tree.getExtendsClause() != null) bases.add(tree.getExtendsClause().toString());
                        for (Tree base : tree.getImplementsClause()) bases.add(base.toString());
                        System.out.println("C\t" + path + "\t" + (pkg.isEmpty() ? name : pkg + "." + name)
                                + "\t" + String.join(",", members) + "\t" + String.join(";", bases).replaceAll("[\\r\\n\\t]+", " "));
                        return super.visitClass(tree, name);
                    }
                    @Override public Void visitImport(ImportTree tree, String owner) {
                        String name = tree.getQualifiedIdentifier().toString();
                        if (name.startsWith("ic2.")) System.out.println("I\t" + path + "\t" + name);
                        return super.visitImport(tree, owner);
                    }
                    @Override public Void visitMemberSelect(MemberSelectTree tree, String owner) {
                        // Only report the first two segments. A name match is a review signal,
                        // not type resolution (a local variable may have the same spelling).
                        if (tree.getExpression().toString().equals("ic2")
                                && List.of("api", "core").contains(tree.getIdentifier().toString())) {
                            System.out.println("R\t" + path + "\t" + tree);
                        }
                        return super.visitMemberSelect(tree, owner);
                    }
                }.scan(unit, "");
            }
        }
        long errors = diagnostics.getDiagnostics().stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR).count();
        if (errors != 0) {
            for (var diagnostic : diagnostics.getDiagnostics()) {
                if (diagnostic.getKind() == Diagnostic.Kind.ERROR) System.err.println(diagnostic);
            }
            throw new IllegalStateException(errors + " Java parse error(s)");
        }
        System.out.println("S\t" + paths.size());
    }
}
