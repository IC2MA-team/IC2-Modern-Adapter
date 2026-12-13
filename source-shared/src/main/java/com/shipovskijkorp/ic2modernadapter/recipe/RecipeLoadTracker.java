package com.shipovskijkorp.ic2modernadapter.recipe;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Records each attempted original INI import without weakening the strict archive validation. */
public final class RecipeLoadTracker {
    public record FileResult(String file,int expected,int imported,List<String> definitions,String error) {
        public FileResult {definitions=List.copyOf(definitions);}
    }
    @FunctionalInterface public interface Import<T> {List<T> read() throws IOException;}
    private static final Map<String,FileResult> RESULTS=new LinkedHashMap<>();
    private static final ThreadLocal<Map<String,FileResult>> PREPARING = new ThreadLocal<>();
    public record Prepared<T>(T value, List<FileResult> files) {}
    public static <T> Prepared<T> prepare(IoTask<T> task) throws IOException {
        if (PREPARING.get() != null) throw new IllegalStateException("Nested recipe preparation");
        Map<String,FileResult> pending = new LinkedHashMap<>();
        PREPARING.set(pending);
        try {
            return new Prepared<>(task.run(), List.copyOf(pending.values()));
        } finally {
            PREPARING.remove();
        }
    }
    @FunctionalInterface public interface IoTask<T> { T run() throws IOException; }
    public static synchronized void publish(List<FileResult> files) {
        RESULTS.clear();
        for (FileResult file : files) RESULTS.put(file.file(), file);
    }
    private RecipeLoadTracker(){}
    public static synchronized void clear(){RESULTS.clear();}
    public static <T> List<T> track(String file,int expected,Import<T> read,java.util.function.Function<T,String> description) throws IOException {
        try {
            List<T> rows=read.read();
            record(new FileResult(file,expected,rows.size(),rows.stream().map(description).toList(),rows.size()==expected?null:"Expected "+expected+", found "+rows.size()));
            return rows;
        }catch(IOException|RuntimeException e){record(new FileResult(file,expected,0,List.of(),e.toString()));throw e;}
    }
    private static synchronized void record(FileResult result){
        Map<String,FileResult> pending = PREPARING.get();
        (pending == null ? RESULTS : pending).put(result.file(),result);
    }
    public static synchronized List<FileResult> snapshot(){return List.copyOf(RESULTS.values());}
    public static List<String> report(boolean detailed){
        var snapshot=snapshot();var result=new ArrayList<String>();
        int expected=snapshot.stream().mapToInt(FileResult::expected).sum(), imported=snapshot.stream().mapToInt(FileResult::imported).sum();
        long failures=snapshot.stream().filter(r->r.error()!=null).count();
        result.add("Original IC2 recipe import: "+imported+" / "+expected+", files: "+snapshot.size()+", failures: "+failures);
        if(snapshot.isEmpty())result.add("No original archive import has been recorded.");
        for(var file:snapshot){
            result.add(file.file()+": "+file.imported()+" / "+file.expected()+(file.error()==null?"":" ERROR: "+file.error()));
            if(detailed)result.addAll(file.definitions());
        }
        return List.copyOf(result);
    }
}
