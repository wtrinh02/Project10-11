import java.io.*;
import java.util.*;

public class JackAnalyzer {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java JackAnalyzer <source.jack | directory>");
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

        for (File jack : jackFiles) {
            String path = jack.getAbsolutePath();
            String xmlPath = path.replace(".jack", ".xml");
            JackTokenizer tokenizer = new JackTokenizer(path);
            CompilationEngine engine = new CompilationEngine(tokenizer, xmlPath);
            engine.compileClass();
            System.out.println("Compiled: " + path + "  ->  " + xmlPath);
        }
    }
}
