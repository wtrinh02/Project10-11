import java.io.*;

public class CompilationEngine {

    private JackTokenizer tokenizer;
    private PrintWriter   writer;
    private int           indent;

    public CompilationEngine(JackTokenizer tokenizer, String outputFile) throws IOException {
        this.tokenizer = tokenizer;
        this.writer    = new PrintWriter(new BufferedWriter(new FileWriter(outputFile)));
        this.indent    = 0;
    }

    public void compileClass() {
        tokenizer.advance();
        writer.println("<class>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> " + tokenizer.symbol() + " </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD &&
               (tokenizer.identifier().equals("static") || tokenizer.identifier().equals("field"))) {
            compileClassVarDec();
        }

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD &&
               (tokenizer.identifier().equals("constructor") || tokenizer.identifier().equals("function") || tokenizer.identifier().equals("method"))) {
            compileSubroutine();
        }

        writer.println("  ".repeat(indent) + "<symbol> " + tokenizer.symbol() + " </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("</class>");
        writer.close();
    }

    public void compileClassVarDec() {
        writer.println("  ".repeat(indent) + "<classVarDec>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        } else {
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        }
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
            writer.println("  ".repeat(indent) + "<symbol> , </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
        }

        writer.println("  ".repeat(indent) + "<symbol> ; </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</classVarDec>");
    }

    public void compileSubroutine() {
        writer.println("  ".repeat(indent) + "<subroutineDec>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        } else {
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        }
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileParameterList();

        writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileSubroutineBody();

        indent--;
        writer.println("  ".repeat(indent) + "</subroutineDec>");
    }

    public void compileParameterList() {
        writer.println("  ".repeat(indent) + "<parameterList>");
        indent++;

        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ')')) {
            if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
                writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
            } else {
                writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            }
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
                writer.println("  ".repeat(indent) + "<symbol> , </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();

                if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
                    writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
                } else {
                    writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
                }
                if (tokenizer.hasMoreTokens()) tokenizer.advance();

                writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
            }
        }

        indent--;
        writer.println("  ".repeat(indent) + "</parameterList>");
    }

    private void compileSubroutineBody() {
        writer.println("  ".repeat(indent) + "<subroutineBody>");
        indent++;

        writer.println("  ".repeat(indent) + "<symbol> { </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD && tokenizer.identifier().equals("var")) {
            compileVarDec();
        }

        compileStatements();

        writer.println("  ".repeat(indent) + "<symbol> } </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</subroutineBody>");
    }

    public void compileVarDec() {
        writer.println("  ".repeat(indent) + "<varDec>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
        } else {
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        }
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
            writer.println("  ".repeat(indent) + "<symbol> , </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
        }

        writer.println("  ".repeat(indent) + "<symbol> ; </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</varDec>");
    }

    public void compileStatements() {
        writer.println("  ".repeat(indent) + "<statements>");
        indent++;

        while (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            String kw = tokenizer.identifier();
            if      (kw.equals("let"))    compileLet();
            else if (kw.equals("if"))     compileIf();
            else if (kw.equals("while"))  compileWhile();
            else if (kw.equals("do"))     compileDo();
            else if (kw.equals("return")) compileReturn();
            else break;
        }

        indent--;
        writer.println("  ".repeat(indent) + "</statements>");
    }

    public void compileLet() {
        writer.println("  ".repeat(indent) + "<letStatement>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> let </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '[') {
            writer.println("  ".repeat(indent) + "<symbol> [ </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            compileExpression();
            writer.println("  ".repeat(indent) + "<symbol> ] </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
        }

        writer.println("  ".repeat(indent) + "<symbol> = </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileExpression();

        writer.println("  ".repeat(indent) + "<symbol> ; </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</letStatement>");
    }

    public void compileIf() {
        writer.println("  ".repeat(indent) + "<ifStatement>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> if </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileExpression();

        writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> { </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileStatements();

        writer.println("  ".repeat(indent) + "<symbol> } </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD && tokenizer.identifier().equals("else")) {
            writer.println("  ".repeat(indent) + "<keyword> else </keyword>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            writer.println("  ".repeat(indent) + "<symbol> { </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            compileStatements();

            writer.println("  ".repeat(indent) + "<symbol> } </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
        }

        indent--;
        writer.println("  ".repeat(indent) + "</ifStatement>");
    }

    public void compileWhile() {
        writer.println("  ".repeat(indent) + "<whileStatement>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> while </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileExpression();

        writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> { </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileStatements();

        writer.println("  ".repeat(indent) + "<symbol> } </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</whileStatement>");
    }

    public void compileDo() {
        writer.println("  ".repeat(indent) + "<doStatement>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> do </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '.') {
            writer.println("  ".repeat(indent) + "<symbol> . </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
        }

        writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        compileExpressionList();

        writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        writer.println("  ".repeat(indent) + "<symbol> ; </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</doStatement>");
    }

    public void compileReturn() {
        writer.println("  ".repeat(indent) + "<returnStatement>");
        indent++;

        writer.println("  ".repeat(indent) + "<keyword> return </keyword>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ';')) {
            compileExpression();
        }

        writer.println("  ".repeat(indent) + "<symbol> ; </symbol>");
        if (tokenizer.hasMoreTokens()) tokenizer.advance();

        indent--;
        writer.println("  ".repeat(indent) + "</returnStatement>");
    }

    public void compileExpression() {
        writer.println("  ".repeat(indent) + "<expression>");
        indent++;

        compileTerm();

        while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL) {
            char sym = tokenizer.symbol();
            if (sym != '+' && sym != '-' && sym != '*' && sym != '/' &&
                sym != '&' && sym != '|' && sym != '<' && sym != '>' && sym != '=') break;

            String out;
            if      (sym == '<') out = "&lt;";
            else if (sym == '>') out = "&gt;";
            else if (sym == '&') out = "&amp;";
            else                  out = String.valueOf(sym);
            writer.println("  ".repeat(indent) + "<symbol> " + out + " </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            compileTerm();
        }

        indent--;
        writer.println("  ".repeat(indent) + "</expression>");
    }

    public void compileTerm() {
        writer.println("  ".repeat(indent) + "<term>");
        indent++;

        if (tokenizer.tokenType() == JackTokenizer.TokenType.INT_CONST) {
            writer.println("  ".repeat(indent) + "<integerConstant> " + tokenizer.intVal() + " </integerConstant>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.STRING_CONST) {
            writer.println("  ".repeat(indent) + "<stringConstant> " + tokenizer.stringVal() + " </stringConstant>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.KEYWORD) {
            writer.println("  ".repeat(indent) + "<keyword> " + tokenizer.identifier() + " </keyword>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '(') {
            writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            compileExpression();
            writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

        } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL &&
                   (tokenizer.symbol() == '-' || tokenizer.symbol() == '~')) {
            writer.println("  ".repeat(indent) + "<symbol> " + tokenizer.symbol() + " </symbol>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();
            compileTerm();

        } else {
            writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
            if (tokenizer.hasMoreTokens()) tokenizer.advance();

            if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '[') {
                writer.println("  ".repeat(indent) + "<symbol> [ </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                compileExpression();
                writer.println("  ".repeat(indent) + "<symbol> ] </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();

            } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '(') {
                writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                compileExpressionList();
                writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();

            } else if (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == '.') {
                writer.println("  ".repeat(indent) + "<symbol> . </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                writer.println("  ".repeat(indent) + "<identifier> " + tokenizer.identifier() + " </identifier>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                writer.println("  ".repeat(indent) + "<symbol> ( </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                compileExpressionList();
                writer.println("  ".repeat(indent) + "<symbol> ) </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
            }
        }

        indent--;
        writer.println("  ".repeat(indent) + "</term>");
    }

    public void compileExpressionList() {
        writer.println("  ".repeat(indent) + "<expressionList>");
        indent++;

        if (!(tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ')')) {
            compileExpression();
            while (tokenizer.tokenType() == JackTokenizer.TokenType.SYMBOL && tokenizer.symbol() == ',') {
                writer.println("  ".repeat(indent) + "<symbol> , </symbol>");
                if (tokenizer.hasMoreTokens()) tokenizer.advance();
                compileExpression();
            }
        }

        indent--;
        writer.println("  ".repeat(indent) + "</expressionList>");
    }
}