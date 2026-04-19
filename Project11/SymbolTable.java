import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    
    public enum Kind {
        STATIC, FIELD, ARG, VAR, NONE
    }

   private static class Symbol {
        String type;
        Kind kind;
        int index;
        Symbol(String type, Kind kind, int index) {
            this.type = type;
            this.kind = kind;
            this.index = index;
        }
    }

    private Map<String, Symbol> classScope;
    private Map<String, Symbol> subroutineScope;
    private Map<Kind, Integer> counts;

    public SymbolTable() {
        classScope = new HashMap<>();
        subroutineScope = new HashMap<>();
        counts = new HashMap<>();
        counts.put(Kind.STATIC, 0);
        counts.put(Kind.FIELD,  0);
        counts.put(Kind.ARG,    0);
        counts.put(Kind.VAR,    0);
    }

    public void startSubroutine() {
        subroutineScope.clear();
        counts.put(Kind.ARG, 0);
        counts.put(Kind.VAR, 0);
    }

    public void define(String name, String type, Kind kind) {
        int index = counts.get(kind);
        counts.put(kind, index + 1);
        Symbol symbol = new Symbol(type, kind, index);
        if (kind == Kind.STATIC || kind == Kind.FIELD) {
            classScope.put(name, symbol);
        } else {
            subroutineScope.put(name, symbol);
        }
    }

    public int varCount(Kind kind) {
        return counts.get(kind);
    }

    public Kind kindOf(String name) {
        if (subroutineScope.containsKey(name)){
            return subroutineScope.get(name).kind;
        } 
        if (classScope.containsKey(name)){
            return classScope.get(name).kind;
        }
        return Kind.NONE;
    }

    public String typeOf(String name) {
        if (subroutineScope.containsKey(name)){
            return subroutineScope.get(name).type;
        }
        if (classScope.containsKey(name)){
            return classScope.get(name).type;
        }
        return "";
    }

    public int indexOf(String name) {
        if (subroutineScope.containsKey(name)){
            return subroutineScope.get(name).index;
        }
        if (classScope.containsKey(name)){
            return classScope.get(name).index;
        }
        return -1;
    }
}
