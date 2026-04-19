import java.io.*;
import java.util.*;

public class JackTokenizer {

    public enum TokenType {
        KEYWORD, SYMBOL, IDENTIFIER, INT_CONST, STRING_CONST
    }

    public enum Keyword {
        CLASS, CONSTRUCTOR, FUNCTION, METHOD, FIELD, STATIC,
        VAR, INT, CHAR, BOOLEAN, VOID, TRUE, FALSE, NULL, THIS,
        LET, DO, IF, ELSE, WHILE, RETURN
    }

    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "class","constructor","function","method","field","static",
        "var","int","char","boolean","void","true","false","null","this",
        "let","do","if","else","while","return"
    ));

    private static final Set<Character> SYMBOLS = new HashSet<>(Arrays.asList(
        '{','}','(',')','[',']','.',',',';','+','-','*','/',
        '&','|','<','>','=','~'
    ));

    private List<String> tokens;
    private int index;
    private String currentToken;

    public JackTokenizer(String inputFile) throws IOException {
        tokens = new ArrayList<>();
        index = -1;
        currentToken = null;

        StringBuilder code = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                code.append(currentLine).append("\n");
            }
        }

        String cleanedCode = removeComments(code.toString());
        tokenize(cleanedCode);
    }

    private String removeComments(String code) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < code.length()) {
            if (i + 1 < code.length() && code.charAt(i) == '/' && code.charAt(i + 1) == '/') {
                while (i < code.length() && code.charAt(i) != '\n') i++;
            } else if (i + 1 < code.length() && code.charAt(i) == '/' && code.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < code.length() && !(code.charAt(i) == '*' && code.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else {
                result.append(code.charAt(i));
                i++;
            }
        }
        return result.toString();
    }

    private void tokenize(String code) {
        int i = 0;
        while (i < code.length()) {
            char c = code.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            if (SYMBOLS.contains(c)) {
                tokens.add(String.valueOf(c));
                i++;
                continue;
            }

            if (c == '"') {
                int start = i + 1;
                i++;
                while (i < code.length() && code.charAt(i) != '"') i++;
                tokens.add('"' + code.substring(start, i) + '"');
                i++;
                continue;
            }

            if (Character.isDigit(c)) {
                int start = i;
                while (i < code.length() && Character.isDigit(code.charAt(i))) i++;
                tokens.add(code.substring(start, i));
                continue;
            }

            if (Character.isLetter(c) || c == '_') {
                int start = i;
                while (i < code.length() && (Character.isLetterOrDigit(code.charAt(i)) || code.charAt(i) == '_')) {
                    i++;
                }
                tokens.add(code.substring(start, i));
                continue;
            }

            i++;
        }
    }

    public boolean hasMoreTokens() {
        return index < tokens.size() - 1;
    }

    public void advance() {
        index++;
        currentToken = tokens.get(index);
    }

    public TokenType tokenType() {
        if (KEYWORDS.contains(currentToken)) return TokenType.KEYWORD;
        if (currentToken.length() == 1 && SYMBOLS.contains(currentToken.charAt(0))) return TokenType.SYMBOL;
        if (currentToken.startsWith("\"")) return TokenType.STRING_CONST;
        if (Character.isDigit(currentToken.charAt(0))) return TokenType.INT_CONST;
        return TokenType.IDENTIFIER;
    }

    public Keyword keyWord() {
        return Keyword.valueOf(currentToken.toUpperCase());
    }

    public char symbol() {
        return currentToken.charAt(0);
    }

    public String identifier() {
        return currentToken;
    }

    public int intVal() {
        return Integer.parseInt(currentToken);
    }

    public String stringVal() {
        return currentToken.substring(1, currentToken.length() - 1);
    }

}
