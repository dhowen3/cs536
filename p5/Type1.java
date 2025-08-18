/***
 * Type class and its subclasses: 
 * ErrorType, IntegerType, LogicalType, VoidType, StringType, FctnType,
 * TupleType, TupleDefType
 ***/
abstract public class Type {

    // want to track line num and char num throughout
    // type-checking
    public int lineNum;
    public int charNum;
    public IdNode id;


    /***
     * default constructor
     ***/
    public Type() {
        // System.err.println("undefined type, exiting.");
        // System.exit(-1);
    }


    public Type(int line, int character) {
        this.lineNum = 0;
        this.charNum = 0;
    }

    /***
     * every subclass must provide a toString method and an equals method
     ***/
    abstract public String toString();
    abstract public boolean equals(Type t);

    /***
     * default methods for "isXXXType"
     ***/
    public boolean isErrorType() {
        return false;
    }

    public boolean isIntegerType() {
        return false;
    }

    public boolean isLogicalType() {
        return false;
    }

    public boolean isVoidType() {
        return false;
    }
    
    public boolean isStringType() {
        return false;
    }

    public boolean isFctnType() {
        return false;
    }

    public boolean isTupleType() {
        return false;
    }
    
    public boolean isTupleDefType() {
        return false;
    }

    public boolean isNondescriptType() {
        return false;
    }
}

// **********************************************************************
//   ErrorType
// **********************************************************************
class ErrorType extends Type {
    // only no-args constructor to be used for error type.

    public ErrorType() {
        super();
    }

    public boolean isErrorType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isErrorType();
    }

    public String toString() {
        return "error";
    }
}

// **********************************************************************
//   IntegerType
// **********************************************************************
class IntegerType extends Type {
    public IntegerType() {
        super();
    }

    public IntegerType(int line, int character) {
        this.lineNum = line; 
        this.charNum = character; 
    }

    public boolean isIntegerType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isIntegerType();
    }

    public String toString() {
        return "integer";
    }
}

// **********************************************************************
//   LogicalType
// **********************************************************************
class LogicalType extends Type {
    public LogicalType() {
        super();
    }
    public LogicalType(int line, int character) {
        this.lineNum = line; 
        this.charNum = character; 
    }

    public boolean isLogicalType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isLogicalType();
    }

    public String toString() {
        return "logical";
    }
}

// used for stmts.
class NondescriptType extends Type {
    public NondescriptType() {
        super();
    }

    public NondescriptType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }

    public boolean isNondescriptType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isNondescriptType();
    }

    public String toString() {
        return "non-descript";
    }
}

// **********************************************************************
//   VoidType
// **********************************************************************
class VoidType extends Type {
    public VoidType() {
        super();
    }

    public VoidType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }

    public boolean isVoidType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isVoidType();
    }

    public String toString() {
        return "void";
    }
}

// **********************************************************************
//   StringType
// **********************************************************************
class StringType extends Type {
    public StringType() {
        super();
    }

    public StringType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }

    public boolean isStringType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isStringType();
    }

    public String toString() {
        return "String";
    }
}

// **********************************************************************
//   FctnType
// **********************************************************************
class FctnType extends Type {

    public FctnType() {
        super();
    }

    public FctnType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }


    public boolean isFctnType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isFctnType();
    }

    public String toString() {
        return "function";
    }
}

// **********************************************************************
//   TupleType
// **********************************************************************
class TupleType extends Type {
    public TupleType() {
        super();
    }

    public TupleType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }

    private IdNode myId;
    
    public TupleType(IdNode id) {
        myId = id;
    }
    
    public boolean isTupleType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isTupleType();
    }

    public String toString() {
        return myId.name();
    }
}

// **********************************************************************
//   TupleDefType
// **********************************************************************
class TupleDefType extends Type {
    public TupleDefType() {
        super();
    }

    public TupleDefType(int line, int character) {
        this.lineNum = line;
        this.charNum = character;
    }

    public boolean isTupleDefType() {
        return true;
    }

    public boolean equals(Type t) {
        return t.isTupleDefType();
    }

    public String toString() {
        return "tuple";
    }
}
