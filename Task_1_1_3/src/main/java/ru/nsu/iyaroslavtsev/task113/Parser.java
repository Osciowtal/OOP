package ru.nsu.iyaroslavtsev.task113;

/**
 * Parser class.
 */
class Parser {

    private final String stri;
    private int pos;

    /**
     * Parsing.
     *
     * @param str - string.
     * @return expression.
     */
    public static Expression parse(String str) {
        Parser p = new Parser(str);
        Expression e = p.parseExpr();
        p.skipSpaces();
        if (p.pos != p.stri.length()) {
            throw new IllegalArgumentException(
                    "Trouble at position " + p.pos + ": '" + p.stri.substring(p.pos) + "'");
        }
        return e;
    }

    private Parser(String s) {
        this.stri = s;
        this.pos = 0;
    }

    private void skipSpaces() {
        while (pos < stri.length() && Character.isWhitespace(stri.charAt(pos))) {
            pos++;
        }
    }

    // expr = term (('+' | '-') term)*
    private Expression parseExpr() {
        Expression left = parseTerm();
        while (true) {
            skipSpaces();
            if (pos < stri.length() && (stri.charAt(pos) == '+' || stri.charAt(pos) == '-')) {
                char op = stri.charAt(pos++);
                Expression right = parseTerm();
                if (op == '+') {
                    left = new Add(left, right);
                } else {
                    left = new Sub(left, right);
                }
            } else {
                break;
            }
        }
        return left;
    }

    // term = factor (('*' | '/') factor)*
    private Expression parseTerm() {
        Expression left = parseFactor();
        while (true) {
            skipSpaces();
            if (pos < stri.length() && (stri.charAt(pos) == '*' || stri.charAt(pos) == '/')) {
                char op = stri.charAt(pos++);
                Expression right = parseFactor();
                if (op == '*') {
                    left = new Mul(left, right);
                } else {
                    left = new Div(left, right);
                }
            } else {
                break;
            }
        }
        return left;
    }

    // factor = '-' factor | '+' factor | '(' expr ')' | atom
    private Expression parseFactor() {
        skipSpaces();
        if (pos < stri.length() && stri.charAt(pos) == '-') {
            pos++;
            Expression operand = parseFactor();
            if (operand instanceof Numberr) {
                return new Numberr(-((Numberr) operand).getValue());
            }
            return new Sub(new Numberr(0), operand);
        }
        if (pos < stri.length() && stri.charAt(pos) == '+') {
            pos++;
            return parseFactor();
        }
        if (pos < stri.length() && stri.charAt(pos) == '(') {
            pos++;
            Expression expr = parseExpr();
            skipSpaces();
            if (pos >= stri.length() || stri.charAt(pos) != ')') {
                throw new IllegalArgumentException("Expected ')' at position " + pos);
            }
            pos++;
            return expr;
        }

        // atom: number / variable
        int start = pos;
        while (pos < stri.length()) {
            char c = stri.charAt(pos);
            if (Character.isLetterOrDigit(c) || c == '_' || c == '.') {
                pos++;
            } else {
                break;
            }
        }

        String tok = stri.substring(start, pos);
        if (tok.isEmpty()) {
            throw new IllegalArgumentException("Unexpected symbol at position " + pos + ": '"
                    + (pos < stri.length() ? stri.charAt(pos) : "EOF") + "'");
        }
        if (tok.matches("\\d+(\\.\\d+)?")) {
            return new Numberr(Double.parseDouble(tok));
        } else {
            Main.variabled = 1;
            return new Variable(tok);
        }
    }
}
