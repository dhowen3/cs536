import java.util.*;
import java.io.*;
import java_cup.runtime.*;  // defines Symbol

/**
 * This program is to be used to test the base scanner.
 * This version is set up to test all tokens, but more code is needed to test 
 * other aspects of the scanner (e.g., input that causes errors, character 
 * numbers, values associated with tokens)
 */
public class P2 {
    public static void main(String[] args) throws IOException {
                                           // exception may be thrown by yylex
        
        // Reads allTokens.in, which contains one of each valid token
        // Writes token names to allTokens.out
        testTokens("allTokens.in", "allTokens.out");
        CharNum.num = 1;
   
        // Tests different invalid strings, include "unclosed quotes, "Invalid escape \o", and a "very bad string\
        // Excpeted warnings are piped to warnings.out, and checked against warnings.target
        testTokens("badStrings.in", "badStrings.out");
        CharNum.num = 1;

        // Tests integers above maximum integer limmit. should write "Integer.MAX_VALUE" as the int litteral value
        // Expects LINE:CHAR ****WARNING**** integer literal too large - using max value to be piped to warnings.test
        testTokens("bigInt.in", "bigInt.out");
        CharNum.num = 1;

        testEOF();
        CharNum.num = 1;

        testCharNum();
    }

    /**
     * using provided eof.txt file, confirm 
     * the unfinished strlit returns correct type
     * and produces the expected output
     */
    public static void testEOF() throws IOException {
        // open input and output files
        FileReader inFile = null;
        PrintWriter outFile = null;
        try {
            inFile = new FileReader("eof.txt");
            outFile = new PrintWriter(new FileWriter("eof.out"));
        } catch (FileNotFoundException ex) {
            System.err.println("File eof.txt not found.");
            System.exit(-1);
        } catch (IOException ex) {
            System.err.println("eof.out cannot be opened.");
            System.exit(-1);
        }
        // create and call the scanner
        Yylex scanner = new Yylex(inFile);
        Symbol token = scanner.next_token();
        while (token.sym != sym.EOF) {
            if (token.sym != sym.STRLITERAL) {
                System.out.println("unexpected sym type found" +
                        "in eof.txt");
                break;
            } else {
                outFile.println(((StrLitTokenVal)token.value).strVal);
            }
            token = scanner.next_token();
        }
    }

    /**
     * create copy of allTokens.in called testCharNum
     * use vim norm command to add quote to end of each line
     * loop through entire file using Yylex 
     * which will throw warning for unclosed quote on end of 
     * each line into warnings.out
     */
    public static void testCharNum() throws IOException {
        String inFileStr = "testCharNum.in";
        String outFileStr = "testCharNum.out";
        FileReader inFile = null;
        PrintWriter outFile = null;
        try {
            inFile = new FileReader(inFileStr);
            outFile = new PrintWriter(new FileWriter(outFileStr));
        } catch (FileNotFoundException ex) {
            System.err.println("File " + inFileStr + " not found.");
            System.exit(-1);
        } catch (IOException ex) {
            System.err.println(outFileStr + " cannot be opened.");
            System.exit(-1);
        }
        Yylex scanner = new Yylex(inFile);
        Symbol token = scanner.next_token();
        // loop through file. only interested in warnings produced
        while (token.sym != sym.EOF) {
            token = scanner.next_token();
        }
        outFile.close();
    }


    /**
     * 
     * @param inFile            File with test input
     * @param outFile           File to write test output to
     * @throws IOException      When inFile does not exist, or if outFile cannot be opened
     * 
     * Reads contents from inFile and writes output tokens to outFile. "!!! UNKNOWN TOKEN !!!" is written in the case of an unmatched token
     * Some tests use "target" output files that outFile is checked against
     * Warnings (such as 3:1 ****WARNING**** string literal with bad escaped character ignored) are piped to warnings.out through the Makefile in "make Test"
     * Warnings are also checked against a "target" file
     */
    private static void testTokens(String inFileStr, String outFileStr) throws IOException {
        // open input and output files
        FileReader inFile = null;
        PrintWriter outFile = null;
        try {
            inFile = new FileReader(inFileStr);
            outFile = new PrintWriter(new FileWriter(outFileStr));
        } catch (FileNotFoundException ex) {
            System.err.println("File " + inFileStr + " not found.");
            System.exit(-1);
        } catch (IOException ex) {
            System.err.println(outFileStr + " cannot be opened.");
            System.exit(-1);
        }

        // create and call the scanner
        Yylex scanner = new Yylex(inFile);
        Symbol token = scanner.next_token();
        while (token.sym != sym.EOF) {
            switch (token.sym) {
            case sym.LOGICAL:
                outFile.println("logical"); 
                break;
            case sym.INTEGER:
                outFile.println("integer");
                break;
            case sym.VOID:
                outFile.println("void");
                break;
            case sym.TUPLE:
                outFile.println("tuple"); 
                break;
            case sym.IF:
                outFile.println("if");
                break;
            case sym.ELSE:
                outFile.println("else");
                break;
            case sym.WHILE:
                outFile.println("while");
                break;								
            case sym.READ:
                outFile.println("read"); 
                break;
            case sym.WRITE:
                outFile.println("write");
                break;				
            case sym.RETURN:
                outFile.println("return");
                break;
            case sym.TRUE:
                outFile.println("True"); 
                break;
            case sym.FALSE:
                outFile.println("False"); 
                break;
            case sym.ID:
                outFile.println(((IdTokenVal)token.value).idVal);
                break;
            case sym.INTLITERAL:  
                outFile.println(((IntLitTokenVal)token.value).intVal);
                break;
            case sym.STRLITERAL: 
                outFile.println(((StrLitTokenVal)token.value).strVal);
                break;    
            case sym.LCURLY:
                outFile.println("{");
                break;
            case sym.RCURLY:
                outFile.println("}");
                break;
            case sym.LPAREN:
                outFile.println("(");
                break;
            case sym.RPAREN:
                outFile.println(")");
                break;
            case sym.LSQBRACKET:
                outFile.println("[");
                break;
            case sym.RSQBRACKET:
                outFile.println("]");
                break;
            case sym.COLON:
                outFile.println(":");
                break;
            case sym.COMMA:
                outFile.println(",");
                break;
            case sym.DOT:
                outFile.println(".");
                break;
            case sym.INPUTOP:
                outFile.println(">>");
                break;	
            case sym.OUTPUTOP:
                outFile.println("<<");
                break;			
            case sym.PLUSPLUS:
                outFile.println("++");
                break;
            case sym.MINUSMINUS:
                outFile.println("--");
                break;	
            case sym.PLUS:
                outFile.println("+");
                break;
            case sym.MINUS:
                outFile.println("-");
                break;
            case sym.TIMES:
                outFile.println("*");
                break;
            case sym.DIVIDE:
                outFile.println("/");
                break;
            case sym.NOT:
                outFile.println("~");
                break;
            case sym.AND:
                outFile.println("&");
                break;
            case sym.OR:
                outFile.println("|");
                break;
            case sym.EQUALS:
                outFile.println("==");
                break;
            case sym.NOTEQUALS:
                outFile.println("~=");
                break;
            case sym.LESS:
                outFile.println("<");
                break;
            case sym.GREATER:
                outFile.println(">");
                break;
            case sym.LESSEQ:
                outFile.println("<=");
                break;
            case sym.GREATEREQ:
                outFile.println(">=");
                break;
            case sym.ASSIGN:
                outFile.println("=");
                break;
            default:
                outFile.println("!!! UNKNOWN TOKEN !!!");
            } // end switch

            token = scanner.next_token();
        } // end while
        outFile.close();
    }
}
