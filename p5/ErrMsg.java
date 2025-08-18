/**
 * ErrMsg
 *
 * This class is used to generate warning and fatal error messages.
 */
class ErrMsg {
    

    private static boolean err = false;

    public static final String[] typeErrMsgs = {
        "Write attempt of function name",
        "Write attempt of tuple name",
        "Write attempt of tuple variable",
        "Write attempt of void",
        "Read attempt of function name",
        "Read attempt of tuple name",
        "Read attempt of tuple variable",
        "Call attempt on non-function",
        "Function call with wrong # of args",
        "Actual type does not match formal type",
        "Return value missing",
        "Return with value in void function",
        "Return value wrong type",
        "Arithmetic operator used with non-integer operand",
        "Relational operator used with non-integer operand",
        "Logical operator used with non-logical operand", // .
        "Non-logical expression used in if condition",
        "Non-logical expression used in while condition",
        "Mismatched type",
        "Equality operator used with void function calls",
        "Equality operator used with function names",
        "Equality operator used with tuple names",
        "Equality operator used with tuple variables",
        "Assignment to function name",
        "Assignment to tuple name",
        "Assignment to tuple variable"
    };
    /**
     * Generates a fatal error message.
     * @param lineNum line number for error location
     * @param charNum character number (i.e., column) for error location
     * @param msg associated message for error
     */
    static void fatal(int lineNum, int charNum, String msg) {
        err = true;
        System.err.println(lineNum + ":" + charNum + " ****ERROR**** " + msg);
    }

    /**
     * Generates a warning message.
     * @param lineNum line number for warning location
     * @param charNum character number (i.e., column) for warning location
     * @param msg associated message for warning
     */
    static void warn(int lineNum, int charNum, String msg) {
        System.err.println(lineNum + ":" + charNum + " ****WARNING**** " + msg);
    }

    /**
     * Returns the err flag.
     */
    static boolean getErr() {
        return err;
    }
}
