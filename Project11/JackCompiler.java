import java.io.*;
import java.util.*;

public class JackCompiler {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java JackCompiler <source.jack | directory>");
            return;
        }

        File input = new File(args[0]);

        if (!input.exists()) {
            System.out.println("Error: not found: " + args[0]);
            return;
        }

        List<File> jackFiles = new ArrayList<>();

        if (input.isDirectory()) {
            File[] all = input.listFiles();
            if (all != null) {
                for (File f : all) {
                    if (f.getName().endsWith(".jack")) jackFiles.add(f);
                }
            }
            Arrays.sort(jackFiles.toArray(new File[0]));
        } else {
            jackFiles.add(input);
        }

        for (File jackFile : jackFiles) {
            String path = jackFile.getAbsolutePath();
            String vmPath = path.replace(".jack", ".vm");
            JackTokenizer tokenizer = new JackTokenizer(path);
            CompilationEngine engine = new CompilationEngine(tokenizer, vmPath);
            engine.compileClass();
            System.out.println("Compiled: " + path + "  ->  " + vmPath);
        }
    }
}
