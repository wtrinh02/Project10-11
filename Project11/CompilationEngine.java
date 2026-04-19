import java.io.*;

public class CompilationEngine {

    private JackTokenizer tokenizer;
    private VMWriter      vmWriter;
    private SymbolTable   symbolTable;
    private String        className;
    private String        subroutineType;
    private int           labelCount;

    public CompilationEngine(JackTokenizer tokenizer, String outputFile) throws IOException {
        this.tokenizer     = tokenizer;
        this.vmWriter      = new VMWriter(outputFile);
        this.symbolTable   = new SymbolTable();
        this.labelCount    = 0;
    }

    public void compileClass() {
        tokenizer.advance();

        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        className = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD &&
               (tokenizer.identifier().equals("static") || tokenizer.identifier().equals("field"))) {
            compileClassVarDec();
        }

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD &&
               (tokenizer.identifier().equals("constructor") || tokenizer.identifier().equals("function") || tokenizer.identifier().equals("method"))) {
            compileSubroutine();
        }

        if (tokenizer.hasMoreTokens())
            {
                tokenizer.advance();
            }

        vmWriter.close();
    }

    public void compileClassVarDec() {
        SymbolTable.Kind kind = tokenizer.identifier().equals("static") ? SymbolTable.Kind.STATIC : SymbolTable.Kind.FIELD;
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String type = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String name = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        symbolTable.define(name, type, kind);

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            name = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            symbolTable.define(name, type, kind);
        }

        if (tokenizer.hasMoreTokens()){
             tokenizer.advance();
        }
    }

    public void compileSubroutine() {
        symbolTable.startSubroutine();

        subroutineType = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String subroutineName = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        if (subroutineType.equals("method")) {
            symbolTable.define("this", className, SymbolTable.Kind.ARG);
        }

        compileParameterList();

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        compileSubroutineBody(className + "." + subroutineName);
    }

    public void compileParameterList() {
        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ')')) {
            String type = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            String name = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            symbolTable.define(name, type, SymbolTable.Kind.ARG);

            while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }

                type = tokenizer.identifier();
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }

                name = tokenizer.identifier();
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }
                symbolTable.define(name, type, SymbolTable.Kind.ARG);
            }
        }
    }

    private void compileSubroutineBody(String fullName) {
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD && tokenizer.identifier().equals("var")) {
            compileVarDec();
        }

        int nLocals = symbolTable.varCount(SymbolTable.Kind.VAR);
        vmWriter.writeFunction(fullName, nLocals);

        if (subroutineType.equals("constructor")) {
            int nFields = symbolTable.varCount(SymbolTable.Kind.FIELD);
            vmWriter.writePush(VMWriter.Segment.CONST, nFields);
            vmWriter.writeCall("Memory.alloc", 1);
            vmWriter.writePop(VMWriter.Segment.POINTER, 0);
        } else if (subroutineType.equals("method")) {
            vmWriter.writePush(VMWriter.Segment.ARG, 0);
            vmWriter.writePop(VMWriter.Segment.POINTER, 0);
        }

        compileStatements();

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
    }

    public void compileVarDec() {
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String type = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String name = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        symbolTable.define(name, type, SymbolTable.Kind.VAR);

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
            name = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            symbolTable.define(name, type, SymbolTable.Kind.VAR);
        }

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
    }

    public void compileStatements() {
        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            String kw = tokenizer.identifier();
            if      (kw.equals("let"))    compileLet();
            else if (kw.equals("if"))     compileIf();
            else if (kw.equals("while"))  compileWhile();
            else if (kw.equals("do"))     compileDo();
            else if (kw.equals("return")) compileReturn();
            else break;
        }
    }

    public void compileLet() {
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        String varName = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        boolean isArray = tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '[';
        if (isArray) {
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
            compileExpression();
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            vmWriter.writeArithmetic(VMWriter.Command.ADD);
        }

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        compileExpression();

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        if (isArray) {
            vmWriter.writePop(VMWriter.Segment.TEMP, 0);
            vmWriter.writePop(VMWriter.Segment.POINTER, 1);
            vmWriter.writePush(VMWriter.Segment.TEMP, 0);
            vmWriter.writePop(VMWriter.Segment.THAT, 0);
        } else {
            popVar(varName);
        }
    }

    public void compileIf() {
        String labelFalse = "IF_FALSE" + labelCount;
        String labelEnd   = "IF_END"   + labelCount;
        labelCount++;

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        compileExpression();

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        vmWriter.writeArithmetic(VMWriter.Command.NOT);
        vmWriter.writeIf(labelFalse);

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        compileStatements();

        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD && tokenizer.identifier().equals("else")) {
            vmWriter.writeGoto(labelEnd);
            vmWriter.writeLabel(labelFalse);

            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }

            compileStatements();

            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }

            vmWriter.writeLabel(labelEnd);
        } else {
            vmWriter.writeLabel(labelFalse);
        }
    }

    public void compileWhile() {
        String labelExp = "WHILE_EXP" + labelCount;
        String labelEnd = "WHILE_END" + labelCount;
        labelCount++;

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        vmWriter.writeLabel(labelExp);

        compileExpression();

        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        vmWriter.writeArithmetic(VMWriter.Command.NOT);
        vmWriter.writeIf(labelEnd);

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        compileStatements();

        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }

        vmWriter.writeGoto(labelExp);
        vmWriter.writeLabel(labelEnd);
    }

    public void compileDo() {
        if (tokenizer.hasMoreTokens()){
            tokenizer.advance();
        }
        String name = tokenizer.identifier();
        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }
        int nArgs = 0;
        String fullName;

        if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '.') {
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
            String methodName = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }

            if (symbolTable.kindOf(name) != SymbolTable.Kind.NONE) {
                pushVar(name);
                fullName = symbolTable.typeOf(name) + "." + methodName;
                nArgs = 1;
            } else {
                fullName = name + "." + methodName;
            }
        } else {
            vmWriter.writePush(VMWriter.Segment.POINTER, 0);
            fullName = className + "." + name;
            nArgs = 1;
        }

        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }
        nArgs += compileExpressionList();

        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }
        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        vmWriter.writeCall(fullName, nArgs);
        vmWriter.writePop(VMWriter.Segment.TEMP, 0);
    }

    public void compileReturn() {
        if (tokenizer.hasMoreTokens()) {
            tokenizer.advance();
        }

        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ';')) {
            compileExpression();
        } else {
            vmWriter.writePush(VMWriter.Segment.CONST, 0);
        }

        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        vmWriter.writeReturn();
    }

    public void compileExpression() {
        compileTerm();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL) {
            char sym = tokenizer.symbol();
            if (sym != '+' && sym != '-' && sym != '*' && sym != '/' &&
                sym != '&' && sym != '|' && sym != '<' && sym != '>' && sym != '=') break;

            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }

            compileTerm();

            if      (sym == '+') vmWriter.writeArithmetic(VMWriter.Command.ADD);
            else if (sym == '-') vmWriter.writeArithmetic(VMWriter.Command.SUB);
            else if (sym == '&') vmWriter.writeArithmetic(VMWriter.Command.AND);
            else if (sym == '|') vmWriter.writeArithmetic(VMWriter.Command.OR);
            else if (sym == '<') vmWriter.writeArithmetic(VMWriter.Command.LT);
            else if (sym == '>') vmWriter.writeArithmetic(VMWriter.Command.GT);
            else if (sym == '=') vmWriter.writeArithmetic(VMWriter.Command.EQ);
            else if (sym == '*') vmWriter.writeCall("Math.multiply", 2);
            else if (sym == '/') vmWriter.writeCall("Math.divide",   2);
        }
    }

    public void compileTerm() {
        if (tokenizer.tokenType() == JackTokenizer.TokenType.INT_CONST) {
            vmWriter.writePush(VMWriter.Segment.CONST, tokenizer.intVal());
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.STRING_CONST) {
            String str = tokenizer.stringVal();
            vmWriter.writePush(VMWriter.Segment.CONST, str.length());
            vmWriter.writeCall("String.new", 1);
            for (char c : str.toCharArray()) {
                vmWriter.writePush(VMWriter.Segment.CONST, (int) c);
                vmWriter.writeCall("String.appendChar", 2);
            }
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            String kw = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }

            if (kw.equals("true")) {
                vmWriter.writePush(VMWriter.Segment.CONST, 1);
                vmWriter.writeArithmetic(VMWriter.Command.NEG);
            } else if (kw.equals("false") || kw.equals("null")) {
                vmWriter.writePush(VMWriter.Segment.CONST, 0);
            } else if (kw.equals("this")) {
                vmWriter.writePush(VMWriter.Segment.POINTER, 0);
            }

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '(') {
            if (tokenizer.hasMoreTokens()){
                tokenizer.advance();
            }
            compileExpression();
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL &&
                   (tokenizer.symbol() == '-' || tokenizer.symbol() == '~')) {
            char op = tokenizer.symbol();
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }
            compileTerm();
            if (op == '-') vmWriter.writeArithmetic(VMWriter.Command.NEG);
            else           vmWriter.writeArithmetic(VMWriter.Command.NOT);

        } else {
            String name = tokenizer.identifier();
            if (tokenizer.hasMoreTokens()) {
                tokenizer.advance();
            }

            if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '[') {
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();
                }
                pushVar(name);
                compileExpression();
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }
                vmWriter.writeArithmetic(VMWriter.Command.ADD);
                vmWriter.writePop(VMWriter.Segment.POINTER, 1);
                vmWriter.writePush(VMWriter.Segment.THAT, 0);

            } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '(') {
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();
                }
                vmWriter.writePush(VMWriter.Segment.POINTER, 0);
                int nArgs = compileExpressionList();
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();
                }
                vmWriter.writeCall(className + "." + name, nArgs + 1);

            } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '.') {
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();
                }
                String methodName = tokenizer.identifier();
                if (tokenizer.hasMoreTokens()) {
                    tokenizer.advance();
                }
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }

                int nArgs = 0;
                String fullName;
                if (symbolTable.kindOf(name) != SymbolTable.Kind.NONE) {
                    pushVar(name);
                    fullName = symbolTable.typeOf(name) + "." + methodName;
                    nArgs = 1;
                } else {
                    fullName = name + "." + methodName;
                }

                nArgs += compileExpressionList();
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }
                vmWriter.writeCall(fullName, nArgs);

            } else {
                pushVar(name);
            }
        }
    }

    public int compileExpressionList() {
        int nArgs = 0;

        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ')')) {
            compileExpression();
            nArgs++;

            while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
                if (tokenizer.hasMoreTokens()){
                    tokenizer.advance();
                }
                compileExpression();
                nArgs++;
            }
        }

        return nArgs;
    }

    private void pushVar(String name) {
        VMWriter.Segment seg = kindToSegment(symbolTable.kindOf(name));
        vmWriter.writePush(seg, symbolTable.indexOf(name));
    }

    private void popVar(String name) {
        VMWriter.Segment seg = kindToSegment(symbolTable.kindOf(name));
        vmWriter.writePop(seg, symbolTable.indexOf(name));
    }

    private VMWriter.Segment kindToSegment(SymbolTable.Kind kind) {
        if (kind == SymbolTable.Kind.STATIC) return VMWriter.Segment.STATIC;
        if (kind == SymbolTable.Kind.FIELD)  return VMWriter.Segment.THIS;
        if (kind == SymbolTable.Kind.ARG)    return VMWriter.Segment.ARG;
        if (kind == SymbolTable.Kind.VAR)    return VMWriter.Segment.LOCAL;
        return VMWriter.Segment.TEMP;
    }
}