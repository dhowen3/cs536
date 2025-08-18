import java.io.*;
import java.util.*;

// **********************************************************************
// The ASTnode class defines the nodes of the abstract-syntax tree that
// represents a base program.
//
// Internal nodes of the tree contain pointers to children, organized
// either in a list (for nodes that may have a variable number of 
// children) or as a fixed set of fields.
//
// The nodes for literals and identifiers contain line and character 
// number information; for string literals and identifiers, they also 
// contain a string; for integer literals, they also contain an integer 
// value.
//
// Here are all the different kinds of AST nodes and what kinds of 
// children they have.  All of these kinds of AST nodes are subclasses
// of "ASTnode".  Indentation indicates further subclassing:
//
//     Subclass              Children
//     --------              --------
//     ProgramNode           DeclListNode
//     DeclListNode          linked list of DeclNode
//     DeclNode:
//       VarDeclNode         TypeNode, IdNode, int
//       FctnDeclNode        TypeNode, IdNode, FormalsListNode, FctnBodyNode
//       FormalDeclNode      TypeNode, IdNode
//       TupleDeclNode       IdNode, DeclListNode
//
//     StmtListNode          linked list of StmtNode
//     ExpListNode           linked list of ExpNode
//     FormalsListNode       linked list of FormalDeclNode
//     FctnBodyNode          DeclListNode, StmtListNode
//
//     TypeNode:
//       LogicalNode         --- none ---
//       IntegerNode         --- none ---
//       VoidNode            --- none ---
//       TupleNode           IdNode
//
//     StmtNode:
//       AssignStmtNode      AssignExpNode
//       PostIncStmtNode     ExpNode
//       PostDecStmtNode     ExpNode
//       IfStmtNode          ExpNode, DeclListNode, StmtListNode
//       IfElseStmtNode      ExpNode, DeclListNode, StmtListNode,
//                                    DeclListNode, StmtListNode
//       WhileStmtNode       ExpNode, DeclListNode, StmtListNode
//       ReadStmtNode        ExpNode
//       WriteStmtNode       ExpNode
//       CallStmtNode        CallExpNode
//       ReturnStmtNode      ExpNode
//
//     ExpNode:
//       TrueNode            --- none ---
//       FalseNode           --- none ---
//       IdNode              --- none ---
//       IntLitNode          --- none ---
//       StrLitNode          --- none ---
//       TupleAccessNode     ExpNode, IdNode
//       AssignExpNode       ExpNode, ExpNode
//       CallExpNode         IdNode, ExpListNode
//       UnaryExpNode        ExpNode
//         UnaryMinusNode
//         NotNode
//       BinaryExpNode       ExpNode ExpNode
//         PlusNode     
//         MinusNode
//         TimesNode
//         DivideNode
//         EqualsNode
//         NotEqualsNode
//         LessNode
//         LessEqNode
//         GreaterNode
//         GreaterEqNode
//         AndNode
//         OrNode
//
// Here are the different kinds of AST nodes again, organized according to
// whether they are leaves, internal nodes with linked lists of children, 
// or internal nodes with a fixed number of children:
//
// (1) Leaf nodes:
//        LogicalNode,  IntegerNode,  VoidNode,    IdNode,  
//        TrueNode,     FalseNode,    IntLitNode,  StrLitNode
//
// (2) Internal nodes with (possibly empty) linked lists of children:
//        DeclListNode, StmtListNode, ExpListNode, FormalsListNode
//
// (3) Internal nodes with fixed numbers of children:
//        ProgramNode,     VarDeclNode,     FctnDeclNode,  FormalDeclNode,
//        TupleDeclNode,   FctnBodyNode,    TupleNode,     AssignStmtNode,
//        PostIncStmtNode, PostDecStmtNode, IfStmtNode,    IfElseStmtNode,
//        WhileStmtNode,   ReadStmtNode,    WriteStmtNode, CallStmtNode,
//        ReturnStmtNode,  TupleAccessNode, AssignExpNode, CallExpNode,
//        UnaryExpNode,    UnaryMinusNode,  NotNode,       BinaryExpNode,   
//        PlusNode,        MinusNode,       TimesNode,     DivideNode,
//        EqualsNode,      NotEqualsNode,   LessNode,      LessEqNode,
/        GreaterNode,     GreaterEqNode,   AndNode,       OrNode
//
// **********************************************************************

// **********************************************************************
//   ASTnode class (base class for all other kinds of nodes)
// **********************************************************************

abstract class ASTnode { 
    // every subclass must provide an unparse operation
    abstract public void unparse(PrintWriter p, int indent);

    // this method can be used by the unparse methods to do indenting
    protected void doIndent(PrintWriter p, int indent) {
        for (int k=0; k<indent; k++) p.print(" ");
    }
}

// **********************************************************************
//   ProgramNode, DeclListNode, StmtListNode, ExpListNode, 
//   FormalsListNode, FctnBodyNode
// **********************************************************************

class ProgramNode extends ASTnode {
    public ProgramNode(DeclListNode L) {
        myDeclList = L;
    }

    /**
     * calls getType() on myDeclList
     * @return ErrorType if error found, else something else
     */
    protected Type getType() {
        return myDeclList.getType();
    }

    public boolean passesTypeCheck() {
        return !this.getType().isErrorType();
    }

    /***
     * nameAnalysis
     * Creates an empty symbol table for the outermost scope, then processes
     * all of the globals, tuple defintions, and functions in the program.
     ***/
    public void nameAnalysis() {
        SymTable symTab = new SymTable();
        myDeclList.nameAnalysis(symTab);
    }

    public void unparse(PrintWriter p, int indent) {
        myDeclList.unparse(p, indent);
    }

    // 1 child
    private DeclListNode myDeclList;
}

class DeclListNode extends ASTnode {
    public DeclListNode(List<DeclNode> S) {
        myDecls = S;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, process all of the decls in the list.
     ***/
    public void nameAnalysis(SymTable symTab) {
        nameAnalysis(symTab, symTab);
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab and a global symbol table globalTab
     * (for processing tuple names in variable decls), process all of the 
     * decls in the list.
     ***/    
    public void nameAnalysis(SymTable symTab, SymTable globalTab) {
        for (DeclNode node : myDecls) {
            if (node instanceof VarDeclNode) {
                ((VarDeclNode)node).nameAnalysis(symTab, globalTab);
            } else {
                node.nameAnalysis(symTab);
            }
        }
    }

    public void unparse(PrintWriter p, int indent) {
        Iterator it = myDecls.iterator();
        try {
            while (it.hasNext()) {
                ((DeclNode)it.next()).unparse(p, indent);
            }
        } catch (NoSuchElementException ex) {
            System.err.println("unexpected NoSuchElementException in DeclListNode.print");
            System.exit(-1);
        }
    }

    /**
     * calls getType() on each decl in myDecls
     * @return ErrorType() if some decl bad
     */
    protected Type getType() {
        Type toReturn = new LogicalType();
        for (DeclNode node : myDecls) {
            Type nodeType = node.getType();
            if (nodeType.isErrorType()) {
                toReturn = new ErrorType();
            }
        }
        return toReturn;
    }

    // list of children (DeclNodes)
    private List<DeclNode> myDecls;
}

class StmtListNode extends ASTnode {
    public StmtListNode(List<StmtNode> S) {
        myStmts = S;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, process each statement in the list.
     ***/
    public void nameAnalysis(SymTable symTab) {
        for (StmtNode node : myStmts) {
            node.nameAnalysis(symTab);
        }
    } 

    public void unparse(PrintWriter p, int indent) {
        Iterator<StmtNode> it = myStmts.iterator();
        while (it.hasNext()) {
            it.next().unparse(p, indent);
        } 
    }

    /*
     * this overloaded method is for analyzing statements in a function,
     * specifically for checking type-errors associated with
     * returning.
     * @return LogicalType if all is well, ErrorType if something bad
     */
    protected Type getType(Type fctnRetType) {
        Type toReturn = new LogicalType();
        returnType = new ErrorType();
        this.hasReturnStmt = false;
        for (StmtNode node : myStmts) {
            Type nodeType = null;
            if (node instanceof ReturnStmtNode) {
                nodeType = ((ReturnStmtNode)node).getType(fctnRetType);
                returnType = nodeType;
                hasReturnStmt = true;
            } else {
                nodeType = node.getType();
            }
            if (nodeType.isErrorType()) {
                toReturn = new ErrorType();
            }
        }
        return toReturn;
    }

    /*
     * to be called for general program type-checking.
     * calls getType() on each StmtNode. Stmt returns
     * LogicalType if ok, ErrorType if bad.
     */
    protected Type getType() {
        hasReturnStmt = false;
        returnType = new ErrorType();
        Type toReturn = new LogicalType();
        for (StmtNode node : myStmts) {
            Type nodeType = node.getType();
            if (nodeType.isErrorType()) {
                toReturn = new ErrorType();
            }
        }
        return toReturn;
    }

    // used for function body's - track if there is a return stmt
    protected boolean hasReturnStmt;
    protected Type returnType;
    protected int returnLineNum;
    protected int returnCharNum;

    // list of children (StmtNodes)
    private List<StmtNode> myStmts;
}

class ExpListNode extends ASTnode {
    public ExpListNode(List<ExpNode> S) {
        myExps = S;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, process each exp in the list.
     ***/
    public void nameAnalysis(SymTable symTab) {
        for (ExpNode node : myExps) {
            node.nameAnalysis(symTab);
        }
    }

    public void unparse(PrintWriter p, int indent) {
        Iterator<ExpNode> it = myExps.iterator();
        if (it.hasNext()) {         // if there is at least one element
            it.next().unparse(p, indent);
            while (it.hasNext()) {  // print the rest of the list
                p.print(", ");
                it.next().unparse(p, indent);
            }
        } 
    }

    /**
     * getType()
     * checks each exp
     * @return LogicalType if all formals good, ErrorType if 
     * some formal bad
     */
    protected Type getType() {
        myTypes = new LinkedList();
        Type toReturn = new LogicalType();
        for (ExpNode node : myExps) {
            Type nodeType = node.getType();
            if (nodeType.isErrorType()) {
                toReturn = new ErrorType();
            }
            myTypes.add(toReturn);
        }
        return toReturn;
    }

    /**
     * getTypeForFormals()
     * checks each formal against what was passed looking for error
     * known that passed args and myTypes are the same length 
     * @return LogicalType if all formals good, ErrorType if 
     * some formal bad
     */
    protected Type getTypeForFormals( List<Type> expectedArgs) {
        Type toReturn = new LogicalType();
        int numArgs = this.size();
        assert(numArgs == expectedArgs.size()); // TODO remove
                                             // before submission
        Iterator<ExpNode> passedIter = myExps.iterator();
        Iterator<Type> expectedIter = expectedArgs.iterator();
        for (int i = 0; i < numArgs; ++i) {
            ExpNode passedExp = passedIter.next();
            Type passedType = passedExp.getType();
            Type expectedType = expectedIter.next();
            if (!passedType.equals(expectedType)) {
                ErrMsg.fatal(passedExp.myLineNum, passedExp.myCharNum,
                        TypeErrMsgs.msgs[9]);
                toReturn = new ErrorType(); 
            }
        }
        return toReturn;
    }

    protected int size() {
        return myExps.size();
    }

    protected List<Type> getTypes() {
        return myTypes;
    }


    // list of children (ExpNodes)
    private List<ExpNode> myExps;

    // list of types of children
    private List<Type> myTypes;
}

class FormalsListNode extends ASTnode {
    public FormalsListNode(List<FormalDeclNode> S) {
        myFormals = S;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * for each formal decl in the list
     *     process the formal decl
     *     if there was no error, add type of formal decl to list
     ***/
    public List<Type> nameAnalysis(SymTable symTab) {
        List<Type> typeList = new LinkedList<Type>();
        for (FormalDeclNode node : myFormals) {
            Sym sym = node.nameAnalysis(symTab);
            if (sym != null) {
                typeList.add(sym.getType());
            }
        }
        return typeList;
    }    

    /**
     * calls getType() on each FormalDecl node in myFormals.
     * @return ErrorType() if some bad decl, LogicalType otherwise
     */
    protected Type getType() {
        Type toReturn = new LogicalType();
        for (FormalDeclNode node : myFormals) {
            Type nodeType = node.getType();
            if (nodeType.isErrorType()) {
                toReturn = new ErrorType();
            }
        }
        return toReturn;
    }
    
    /***
     * Return the number of formals in this list.
     ***/
    public int length() {
        return myFormals.size();
    }

    public void unparse(PrintWriter p, int indent) {
        Iterator<FormalDeclNode> it = myFormals.iterator();
        if (it.hasNext()) { // if there is at least one element
            it.next().unparse(p, indent);
            while (it.hasNext()) {  // print the rest of the list
                p.print(", ");
                it.next().unparse(p, indent);
            }
        }
    }

    // list of children (FormalDeclNodes)
    private List<FormalDeclNode> myFormals;
}

class FctnBodyNode extends ASTnode {
    public FctnBodyNode(DeclListNode declList, StmtListNode stmtList) {
        myDeclList = declList;
        myStmtList = stmtList;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - process the declaration list
     * - process the statement list
     ***/
    public void nameAnalysis(SymTable symTab) {
        myDeclList.nameAnalysis(symTab);
        myStmtList.nameAnalysis(symTab);
    }

    public void unparse(PrintWriter p, int indent) {
        myDeclList.unparse(p, indent);
        myStmtList.unparse(p, indent);
    }

    /*
     * to be used when type-checking stmts in a fctn body
     * @return whatever type for stmtlist is
     */
    public Type getType(Type fctnReturnVal) {
        Type stmtListType = myStmtList.getType(fctnReturnVal);
        hasReturnStmt = myStmtList.hasReturnStmt;
        // 10 - missing return value.
        if (!fctnReturnVal.isVoidType() && !hasReturnStmt) {
            ErrMsg.fatal(0,0, TypeErrMsgs.msgs[10]);
        }
        return stmtListType;
    }

    /*
     * to be used in a general case. to be honest
     * not sure if it is ever called.
    public Type getType() {
        Type stmtListType = myStmtList.getType();
        returnType = myStmtList.returnType;
        returnLineNum = myStmtList.returnLineNum;
        returnCharNum = myStmtList.returnCharNum;
        if (stmtListType.isErrorType()) {
            return new ErrorType();
        } else {
            return new LogicalType();
        }
    }
    */

    // 2 children
    private DeclListNode myDeclList;
    private StmtListNode myStmtList;

    protected boolean hasReturnStmt;
    protected Type returnType;
    protected int returnLineNum;
    protected int returnCharNum;
}


// **********************************************************************
// ****  DeclNode and its subclasses
// **********************************************************************

abstract class DeclNode extends ASTnode {
    /***
     * Note: a formal decl needs to return a sym
     ***/
    abstract public Sym nameAnalysis(SymTable symTab);
    /*
     * in the general case returns LogicalType for all decl's
     * which were already handled in name-analysis.
     * note it is overrided for FctnDecl
     * @return LogicalType
     */
    protected Type getType() {
        return new LogicalType();
    }

    // lazily add the following
    IdNode formalId;
    // unlazily remove it and see what happens?
}


class VarDeclNode extends DeclNode {
    public VarDeclNode(TypeNode type, IdNode id, int size) {
        myType = type;
        myId = id;
        mySize = size;
    }

    /***
     * nameAnalysis (overloaded)
     * Given a symbol table symTab, do:
     * if this name is declared void, then error
     * else if the declaration is of a tuple type, 
     *     lookup type name (globally)
     *     if type name doesn't exist, then error
     * if no errors so far,
     *     if name has already been declared in this scope, then error
     *     else add name to local symbol table     
     *
     * symTab is local symbol table (say, for tuple field decls)
     * globalTab is global symbol table (for tuple type names)
     * symTab and globalTab can be the same
     ***/
    public Sym nameAnalysis(SymTable symTab) {
        return nameAnalysis(symTab, symTab);
    }
    
    public Sym nameAnalysis(SymTable symTab, SymTable globalTab) {
        boolean badDecl = false;
        String name = myId.name();
        Sym sym = null;
        IdNode tupleId = null;

        if (myType instanceof VoidNode) {  // check for void type
            ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
                         "Non-function declared void");
            badDecl = true;        
        }
        
        else if (myType instanceof TupleNode) {
            tupleId = ((TupleNode)myType).idNode();
			try {
				sym = globalTab.lookupGlobal(tupleId.name());
            
				// if the name for the tuple type is not found, 
				// or is not a tuple type
				if (sym == null || !(sym instanceof TupleDefSym)) {
					ErrMsg.fatal(tupleId.lineNum(), tupleId.charNum(), 
								"Invalid name of tuple type");
					badDecl = true;
				}
				else {
					tupleId.link(sym);
				}
			} catch (EmptySymTableException ex) {
				System.err.println("Unexpected EmptySymTableException " +
								    " in VarDeclNode.nameAnalysis");
				System.exit(-1);
			} 
        }
        
		try {
			if (symTab.lookupLocal(name) != null) {
				ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
							"Multiply-declared identifier");
				badDecl = true;            
			}
		} catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in VarDeclNode.nameAnalysis");
            System.exit(-1);
        } 
        
        if (!badDecl) {  // insert into symbol table
            try {
                if (myType instanceof TupleNode) {
                    sym = new TupleSym(tupleId);
                }
                else {
                    sym = new Sym(myType.type());
                }
                symTab.addDecl(name, sym);
                myId.link(sym);
            } catch (DuplicateSymNameException ex) {
                System.err.println("Unexpected DuplicateSymNameException " +
                                   " in VarDeclNode.nameAnalysis");
                System.exit(-1);
            } catch (EmptySymTableException ex) {
                System.err.println("Unexpected EmptySymTableException " +
                                   " in VarDeclNode.nameAnalysis");
                System.exit(-1);
            }
        }
        
        return sym;
    } 

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparse(p, 0);
        p.println(".");
    }

    // 3 children
    private TypeNode myType;
    private IdNode myId;
    private int mySize;  // use value NON_TUPLE if this is not a tuple type

    public static int NON_TUPLE = -1;
}

class FctnDeclNode extends DeclNode {
    public FctnDeclNode(TypeNode type,
                      IdNode id,
                      FormalsListNode formalList,
                      FctnBodyNode body) {
        myType = type;
        myId = id;
        myFormalsList = formalList;
        myBody = body;
    }


    /**
     * getType() 
     * return LogicalType if all is well else ErrorType
     */
    protected Type getType() {
        Type fctnType = myType.getType();
        Type idType = myId.getType();
        Type formalsType = myFormalsList.getType();
        Type bodyType = myBody.getType(myType.type());
        Type toReturn = new LogicalType();
        if (fctnType.isErrorType() || idType.isErrorType() || 
                formalsType.isErrorType() || bodyType.isErrorType()) {
            toReturn = new ErrorType();
        }
        return new LogicalType(); 
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * if this name has already been declared in this scope, then error
     * else add name to local symbol table
     * in any case, do the following:
     *     enter new scope
     *     process the formals
     *     if this function is not multiply declared,
     *         update symbol table entry with types of formals
     *     process the body of the function
     *     exit scope
     ***/
    public Sym nameAnalysis(SymTable symTab) {
        String name = myId.name();
        FctnSym sym = null;
        try {
			if (symTab.lookupLocal(name) != null) {
				ErrMsg.fatal(myId.lineNum(), myId.charNum(),
							"Multiply-declared identifier");
			}
        
			else { // add function name to local symbol table
				try {
					sym = new FctnSym(myType.type(), myFormalsList.length());
					symTab.addDecl(name, sym);
					myId.link(sym);
				} catch (DuplicateSymNameException ex) {
					System.err.println("Unexpected DuplicateSymNameException " +
									" in FctnDeclNode.nameAnalysis");
					System.exit(-1);
				} catch (EmptySymTableException ex) {
					System.err.println("Unexpected EmptySymTableException " +
									" in FctnDeclNode.nameAnalysis");
					System.exit(-1);
				}
			}
		} catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in FctnDeclNode.nameAnalysis");
            System.exit(-1);
        } 
        
        symTab.addScope();  // add a new scope for locals and params
        
        // process the formals
        List<Type> typeList = myFormalsList.nameAnalysis(symTab);
        if (sym != null) {
            sym.addFormals(typeList);
        }
        
        myBody.nameAnalysis(symTab); // process the function body
        
        try {
            symTab.removeScope();  // exit scope
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in FctnDeclNode.nameAnalysis");
            System.exit(-1);
        }
        
        return null;
    } 

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparse(p, 0);
        p.print("{");
        myFormalsList.unparse(p, 0);
        p.println("} [");
        myBody.unparse(p, indent+4);
        p.println("]\n");
    }

    // 4 children
    private TypeNode myType;
    private IdNode myId;
    private FormalsListNode myFormalsList;
    private FctnBodyNode myBody;
}

class FormalDeclNode extends DeclNode {
    public FormalDeclNode(TypeNode type, IdNode id) {
        myType = type;
        myId = id;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * if this formal is declared void, then error
     * else if this formal is already in the local symble table,
     *     then issue multiply declared error message and return null
     * else add a new entry to the symbol table and return that Sym
     ***/
    public Sym nameAnalysis(SymTable symTab) {
        String name = myId.name();
        boolean badDecl = false;
        Sym sym = null;
        
        if (myType instanceof VoidNode) {
            ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
                         "Non-function declared void");
            badDecl = true;        
        }
        
        try { 
			if (symTab.lookupLocal(name) != null) {
				ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
							"Multiply-declared identifier");
				badDecl = true;
			}
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in FormalDeclNode.nameAnalysis");
            System.exit(-1);
        } 
        
        if (!badDecl) {  // insert into symbol table
            try {
                sym = new Sym(myType.type());
                symTab.addDecl(name, sym);
                myId.link(sym);
            } catch (DuplicateSymNameException ex) {
                System.err.println("Unexpected DuplicateSymNameException " +
                                   " in FormalDeclNode.nameAnalysis");
                System.exit(-1);
            } catch (EmptySymTableException ex) {
                System.err.println("Unexpected EmptySymTableException " +
                                   " in FormalDeclNode.nameAnalysis");
                System.exit(-1);
            }
        }
        
        return sym;
    }  

    public void unparse(PrintWriter p, int indent) {
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparse(p, 0);
    }

    // 2 children
    private TypeNode myType;
    private IdNode myId;
}

class TupleDeclNode extends DeclNode {
    public TupleDeclNode(IdNode id, DeclListNode declList) {
        myId = id;
		myDeclList = declList;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * if this name is already in the symbol table,
     *     then multiply declared error (don't add to symbol table)
     * create a new symbol table for this tuple definition
     * process the decl list
     * if no errors
     *     add a new entry to symbol table for this tuple
     ***/
    public Sym nameAnalysis(SymTable symTab) {
        String name = myId.name();
        boolean badDecl = false;
        try {
			if (symTab.lookupLocal(name) != null) {
				ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
							"Multiply-declared identifier");
				badDecl = true;            
			}
		} catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in TupleDeclNode.nameAnalysis");
            System.exit(-1);
        } 

        SymTable tupleSymTab = new SymTable();
        
        // process the fields of the tuple
        myDeclList.nameAnalysis(tupleSymTab, symTab);
        
        if (!badDecl) {
            try {   // add entry to symbol table
                TupleDefSym sym = new TupleDefSym(tupleSymTab);
                symTab.addDecl(name, sym);
                myId.link(sym);
            } catch (DuplicateSymNameException ex) {
                System.err.println("Unexpected DuplicateSymNameException " +
                                   " in TupleDeclNode.nameAnalysis");
                System.exit(-1);
            } catch (EmptySymTableException ex) {
                System.err.println("Unexpected EmptySymTableException " +
                                   " in TupleDeclNode.nameAnalysis");
                System.exit(-1);
            }
        }
        
        return null;
    } 

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("tuple ");
        myId.unparse(p, 0);
        p.println(" {");
        myDeclList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("}.\n");
    }

    // 2 children
    private IdNode myId;
	private DeclListNode myDeclList;
}

// **********************************************************************
// *****  TypeNode and its subclasses
// **********************************************************************

abstract class TypeNode extends ASTnode {
    /* all subclasses must provide a type method */
    abstract public Type type();

    /*
     * simply return type for all Nodes extending TypeNode
     * @return TypeNodes' type
     */
    protected Type getType() {
        return type();
    }
}

class LogicalNode extends TypeNode {
    public LogicalNode() {
    }

    /***
     * type
     ***/
    public Type type() {
        return new LogicalType();
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("logical");
    }
}

class IntegerNode extends TypeNode {
    public IntegerNode() {
    }

    /***
     * type
     ***/
    public Type type() {
        return new IntegerType();
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("integer");
    }
}

class VoidNode extends TypeNode {
    public VoidNode() {
    }
    
    /***
     * type
     ***/
    public Type type() {
        return new VoidType();
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("void");
    }
}

class TupleNode extends TypeNode {
    public TupleNode(IdNode id) {
		myId = id;
    }
 
    public IdNode idNode() {
        return myId;
    }
       
    /***
     * type
     ***/
    public Type type() {
        return new TupleType(myId);
    }
    public void unparse(PrintWriter p, int indent) {
        p.print("tuple ");
        p.print(myId.name());
    }
	
	// 1 child
    private IdNode myId;
}

// **********************************************************************
// ****  StmtNode and its subclasses
// **********************************************************************

abstract class StmtNode extends ASTnode {
    abstract public void nameAnalysis(SymTable symTab);

    /**
     * getType()
     * default case for StmtNode
     * overridden where applicable
     * @return LogicalType
     */
    protected Type getType() {
        return new LogicalType();
    }
}

class AssignStmtNode extends StmtNode {
    public AssignStmtNode(AssignExpNode assign) {
        myAssign = assign;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myAssign.nameAnalysis(symTab);
    }

    public Type getType() {
        return myAssign.getType();
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myAssign.unparse(p, -1); // no parentheses
        p.println(".");
    }

    // 1 child
    private AssignExpNode myAssign;
}

class PostIncStmtNode extends StmtNode {
    public PostIncStmtNode(ExpNode exp) {
        myExp = exp;
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myExp.unparse(p, 0);
        p.println("++.");
    }

    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            // do nothing
        } else if (!expType.isIntegerType()) {
            expType = new ErrorType();
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[13]);
        }
        return expType;
    }

    // 1 child
    private ExpNode myExp;
}

class PostDecStmtNode extends StmtNode {
    public PostDecStmtNode(ExpNode exp) {
        myExp = exp;
    }

    /**
     * getType()
     * check for type errors regarding PostDecStmt
     * @return ErrorType if something bad, LogicalType
     * otherwise
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            // do nothing
        } else if (!expType.isIntegerType()) {
            expType = new ErrorType();
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[13]);
        }
        return expType;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myExp.unparse(p, 0);
        p.println("--.");
    }

    // 1 child
    private ExpNode myExp;
}

class IfStmtNode extends StmtNode {
    public IfStmtNode(ExpNode exp, DeclListNode dlist, StmtListNode slist) {
        myDeclList = dlist;
        myExp = exp;
        myStmtList = slist;
    }

    /**
     * check for type errors regarding IfStmts
     * return ErrorType if something bad, LogicalType
     * otherwise
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return new ErrorType();
        }
        if (!expType.isLogicalType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum, 
                    TypeErrMsgs.msgs[16]);
            return new ErrorType();
        }
        Type stmtType = myStmtList.getType();
        return stmtType; // either LogicalType
                         // or errortype
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - process the condition
     * - enter a new scope
     * - process the decls and stmts
     * - exit the scope
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
        symTab.addScope();
        myDeclList.nameAnalysis(symTab);
        myStmtList.nameAnalysis(symTab);
        try {
            symTab.removeScope();
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in IfStmtNode.nameAnalysis");
            System.exit(-1);        
        }
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("if ");
        myExp.unparse(p, 0);
        p.println(" [");
        myDeclList.unparse(p, indent+4);
        myStmtList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("]");  
    }

    // 3 children
    private ExpNode myExp;
    private DeclListNode myDeclList;
    private StmtListNode myStmtList;
}

class IfElseStmtNode extends StmtNode {
    public IfElseStmtNode(ExpNode exp, DeclListNode dlist1,
                          StmtListNode slist1, DeclListNode dlist2,
                          StmtListNode slist2) {
        myExp = exp;
        myThenDeclList = dlist1;
        myThenStmtList = slist1;
        myElseDeclList = dlist2;
        myElseStmtList = slist2;
    }
    

    /**
     * getType()
     * check for type errors regarding IfElseStmts
     * @return ErrorType if something bad, LogicalType otherwise
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return new ErrorType();
        }
        if (!expType.isLogicalType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum, 
                    TypeErrMsgs.msgs[16]);
            return new ErrorType();
        }
        Type stmt1Type = myThenStmtList.getType();
        Type stmt2Type = myElseStmtList.getType(); 
        if (stmt1Type.isErrorType() || stmt2Type.isErrorType()) {
            return new ErrorType();
        }
        return new LogicalType(); 
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - process the condition
     * - enter a new scope
     * - process the decls and stmts of then
     * - exit the scope
     * - enter a new scope
     * - process the decls and stmts of else
     * - exit the scope
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
        symTab.addScope();
        myThenDeclList.nameAnalysis(symTab);
        myThenStmtList.nameAnalysis(symTab);
        try {
            symTab.removeScope();
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in IfStmtNode.nameAnalysis");
            System.exit(-1);        
        }
        symTab.addScope();
        myElseDeclList.nameAnalysis(symTab);
        myElseStmtList.nameAnalysis(symTab);
        try {
            symTab.removeScope();
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in IfStmtNode.nameAnalysis");
            System.exit(-1);        
        }
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("if ");
        myExp.unparse(p, 0);
        p.println(" [");
        myThenDeclList.unparse(p, indent+4);
        myThenStmtList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("]");
        doIndent(p, indent);
        p.println("else [");
        myElseDeclList.unparse(p, indent+4);
        myElseStmtList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("]"); 
    }

    // 5 children
    private ExpNode myExp;
    private DeclListNode myThenDeclList;
    private StmtListNode myThenStmtList;
    private StmtListNode myElseStmtList;
    private DeclListNode myElseDeclList;
}

class WhileStmtNode extends StmtNode {
    public WhileStmtNode(ExpNode exp, DeclListNode dlist, StmtListNode slist) {
        myExp = exp;
        myDeclList = dlist;
        myStmtList = slist;
    }

    /**
     * getType()
     * check for type errors regarding WhileStmts
     * @return ErrorType if something bad, LogicalType otherwise
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return new ErrorType();
        }
        if (!expType.isLogicalType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum, 
                    TypeErrMsgs.msgs[17]);
            return new ErrorType();
        }
        Type stmtType = myStmtList.getType();
        return stmtType;
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - process the condition
     * - enter a new scope
     * - process the decls and stmts
     * - exit the scope
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
        symTab.addScope();
        myDeclList.nameAnalysis(symTab);
        myStmtList.nameAnalysis(symTab);
        try {
            symTab.removeScope();
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in IfStmtNode.nameAnalysis");
            System.exit(-1);        
        }
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("while ");
        myExp.unparse(p, 0);
        p.println(" [");
        myDeclList.unparse(p, indent+4);
        myStmtList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("]");
    }


    // 3 children
    private ExpNode myExp;
    private DeclListNode myDeclList;
    private StmtListNode myStmtList;
}

class ReadStmtNode extends StmtNode {
    public ReadStmtNode(ExpNode e) {
        myExp = e;
    }

    /**
     * getType() for ReadStmt
     * checks various errors for read stmt.
     * @return ErrorType if error encountered else LogicalType
     */
    protected Type getType() {
        Type expType = myExp.getType(); 
        if (expType.isErrorType()) {
            return expType;
        }
        if (myExp.myExpId == null) {
            // only checking cases where e.g.
            // read >> f.
            // where f is function name or tuple var/name
            return expType;
        }

        // 4 - read attempt of function name
        if ((myExp.myExpId.sym() instanceof FctnSym) &&
                !(myExp instanceof CallExpNode)) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[4]);
            return new ErrorType();
        }

        // 5 - read attempt of tuple name 
        if (myExp.myExpId.sym() instanceof TupleDefSym) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[5]);
            return new ErrorType();
        }

        // 6 - read attempt of tuple var
        if (myExp.myExpId.sym() instanceof TupleSym
                && !(myExp instanceof TupleAccessNode)) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[6]);
            return new ErrorType();
        }

        return expType;
    }


    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
    } 

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("read >> ");
        myExp.unparse(p, 0);
        p.println(".");
    }

    // 1 child (actually can only be an IdNode or a TupleAccessNode)
    private ExpNode myExp;
}

class WriteStmtNode extends StmtNode {
    public WriteStmtNode(ExpNode exp) {
        myExp = exp;
    }

    /**
     * getType() for WriteStmt
     * checks various errors for write stmt.
     * @return ErrorType if error encountered else LogicalType
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return expType;
        }

        // fctn name - 0
        if (myExp.myExpId != null && myExp.myExpId.sym() instanceof FctnSym &&
                !(myExp instanceof CallExpNode)) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[0]);
            return new ErrorType();
        }

        // tuple name - 1
        if (myExp.myExpId != null && myExp.myExpId.sym() instanceof TupleDefSym) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[1]);
            return new ErrorType();
        }

        // tuple var - 2
        if (myExp.myExpId != null && myExp.myExpId.sym() instanceof TupleSym
                && !(myExp instanceof TupleAccessNode)) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[2]);
            return new ErrorType();
        }

        // void write - 3
        if (expType.isVoidType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[3]);
            return new ErrorType();
        }

        return expType;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
    }
    
    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("write << ");
        myExp.unparse(p, 0);
        p.println(".");
    }

    // 1 child
    private ExpNode myExp;
}

class CallStmtNode extends StmtNode {
    public CallStmtNode(CallExpNode call) {
        myCall = call;
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myCall.nameAnalysis(symTab);
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myCall.unparse(p, indent);
        p.println(".");
    }

    /**
     * getType()
     * @return whatever type callExp is.
     */
    protected Type getType() {
        return myCall.getType();
    }

    // 1 child
    private CallExpNode myCall;
}

class ReturnStmtNode extends StmtNode {
    public ReturnStmtNode(ExpNode exp) {
        myExp = exp;
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child,
     * if it has one
     ***/
    public void nameAnalysis(SymTable symTab) {
        if (myExp != null) {
            myExp.nameAnalysis(symTab);
        }
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("return");
        if (myExp != null) {
            p.print(" ");
            myExp.unparse(p, 0);
        }
        p.println(".");
    }

    /**
     * getType()
     * is called from StmtListNode.
     * checks errors for unexpected return stmts
     *
     * @param fctnReturnType - what expected return type
     * @return LogicalType if good ErrorType if not
     */
    protected Type getType(Type fctnReturnType) {
        Type toReturn = new VoidType(); // expect this to be changed.
        Type expType = myExp.getType();
        // 11 - return with value in void function
        if (fctnReturnType.isVoidType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[11]);
            return new ErrorType();
        }
        // 12 - return value wrong type
        if (!fctnReturnType.equals(expType)) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum, 
                    TypeErrMsgs.msgs[12]);
            return new ErrorType();
        }
        return new LogicalType(); 
    }

    /*
     * getType()
     * general version of getType() for return stmt
     * @return expType's type
     */
    protected Type getType() {
        Type expType = myExp.getType();
        returnType = expType;
        returnLineNum = myExp.myLineNum;
        returnCharNum = myExp.myCharNum;
        return expType;
    }

    // 1 child
    private ExpNode myExp; // possibly null

    protected Type returnType;
    protected int returnLineNum;
    protected int returnCharNum;
}

// **********************************************************************
// ****  ExpNode and its subclasses
// **********************************************************************

abstract class ExpNode extends ASTnode {
    /***
     * Default version for nodes with no names
     ***/
    public void nameAnalysis(SymTable symTab) { }

    abstract protected Type getType();

    // following 3 fields for type-checking
    protected int myLineNum;
    protected int myCharNum;
    protected IdNode myExpId;
}

class TrueNode extends ExpNode {
    public TrueNode(int lineNum, int charNum) {
        myLineNum = lineNum;
        myCharNum = charNum;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("True");
    }

    protected Type getType() {
        return new LogicalType();
    }
}

class FalseNode extends ExpNode {
    public FalseNode(int lineNum, int charNum) {
        myLineNum = lineNum;
        myCharNum = charNum;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("False");
    }

    protected Type getType() {
        return new LogicalType();
    }
}

class IdNode extends ExpNode {
    public IdNode(int lineNum, int charNum, String strVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myStrVal = strVal;
        myExpId = this;
    }

    /***
     * Link the given symbol to this ID.
     ***/
    public void link(Sym sym) {
        mySym = sym;
    }
    
    /***
     * Return the name of this ID.
     ***/
    public String name() {
        return myStrVal;
    }
    
    /***
     * Return the symbol associated with this ID.
     ***/
    public Sym sym() {
        return mySym;
    }
    
    /***
     * Return the line number for this ID.
     ***/
    public int lineNum() {
        return myLineNum;
    }
    
    /***
     * Return the char number for this ID.
     ***/
    public int charNum() {
        return myCharNum;
    }    

    
    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - check for use of undeclared name
     * - if ok, link to symbol table entry
     ***/
    public void nameAnalysis(SymTable symTab) {
		try {
            Sym sym = symTab.lookupGlobal(myStrVal);
            if (sym == null) {
                ErrMsg.fatal(myLineNum, myCharNum, "Undeclared identifier");
            } else {
                link(sym);
            }
        } catch (EmptySymTableException ex) {
            System.err.println("Unexpected EmptySymTableException " +
                               " in IdNode.nameAnalysis");
            System.exit(-1);
        } 
    }

    /*
     * getType()
     * @return type linked to Id
     */
    protected Type getType() {
        // sym can be assumed to have
        // linked successfully in name-analysis
        Type type = mySym.getType();
        return type;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print(myStrVal);
        if (mySym != null) {
            p.print("<" + mySym + ">");
        }
    }

    private String myStrVal;
    private Sym mySym;
}

class IntLitNode extends ExpNode {
    public IntLitNode(int lineNum, int charNum, int intVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myIntVal = intVal;
    }

    /*
     * getType()
     * @return IntegerType
     */
    protected Type getType() {
        return new IntegerType();
    }

    public void unparse(PrintWriter p, int indent) {
        p.print(myIntVal);
    }

    private int myIntVal;
}

class StrLitNode extends ExpNode {
    public StrLitNode(int lineNum, int charNum, String strVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myStrVal = strVal;
    }

    /*
     * getType()
     * @return StrLitType
     */
    protected Type getType() {
        return new StringType();
    }

    public void unparse(PrintWriter p, int indent) {
        p.print(myStrVal);
    }

    private String myStrVal;
}

class TupleAccessNode extends ExpNode {
    public TupleAccessNode(ExpNode loc, IdNode id) {
        myLoc = loc;	
        myId = id;
        myExpId = id;
        myLineNum = id.myLineNum;
        myCharNum = id.myCharNum;
    }

    /*
     * getType()
     * @return myId's type
     */
    protected Type getType() {
        return myId.getType();
    }

    /***
     * Return the symbol associated with this colon-access node.
     ***/
    public Sym sym() {
        return mySym;
    }    

    
    /***
     * Return the line number for this colon-access node. 
     * The line number is the one corresponding to the RHS of the colon-access.
     ***/
    public int lineNum() {
        return myId.lineNum();
    }
    
    /***
     * Return the char number for this colon-access node.
     * The char number is the one corresponding to the RHS of the colon-access.
     ***/
    public int charNum() {
        return myId.charNum();
    }
    
    /***
     * nameAnalysis
     * Given a symbol table symTab, do:
     * - process the LHS of the colon-access
     * - process the RHS of the colon-access
     * - if the RHS is of a tuple type, set the sym for this node so that
     *   a colon-access "higher up" in the AST can get access to the symbol
     *   table for the appropriate tuple definition
     ***/
    public void nameAnalysis(SymTable symTab) {
        badAccess = false;
        SymTable tupleSymTab = null; // to lookup RHS of colon-access
        Sym sym = null;
        
        myLoc.nameAnalysis(symTab);  // do name analysis on LHS
        
        // if myLoc is really an ID, then sym will be a link to the ID's symbol
        if (myLoc instanceof IdNode) {
            IdNode id = (IdNode)myLoc;
            sym = id.sym();
            
            // check ID has been declared to be of a tuple type
            
            if (sym == null) { // ID was undeclared
                badAccess = true;
            }
            else if (sym instanceof TupleSym) { 
                // get symbol table for tuple type
                Sym tempSym = ((TupleSym)sym).getTupleType().sym();
                tupleSymTab = ((TupleDefSym)tempSym).getSymTable();
            } 
            else {  // LHS is not a tuple type
                ErrMsg.fatal(id.lineNum(), id.charNum(), 
                             "Colon-access of non-tuple type");
                badAccess = true;
            }
        }
        
        // if myLoc is really a colon-access (i.e., myLoc was of the form
        // LHSloc.RHSid), then sym will either be
        // null - indicating RHSid is not of a tuple type, or
        // a link to the Sym for the tuple type RHSid was declared to be
        else if (myLoc instanceof TupleAccessNode) {
            TupleAccessNode loc = (TupleAccessNode)myLoc;
            
            if (loc.badAccess) {  // if errors in processing myLoc
                badAccess = true; // don't continue proccessing this colon-access
            }
            else { //  no errors in processing myLoc
                sym = loc.sym();

                if (sym == null) {  // no tuple in which to look up RHS
                    ErrMsg.fatal(loc.lineNum(), loc.charNum(), 
                                 "Colon-access of non-tuple type");
                    badAccess = true;
                }
                else {  // get the tuple's symbol table in which to lookup RHS
                    if (sym instanceof TupleDefSym) {
                        tupleSymTab = ((TupleDefSym)sym).getSymTable();
                    }
                    else {
                        System.err.println("Unexpected Sym type in TupleAccessNode");
                        System.exit(-1);
                    }
                }
            }

        }
        
        else { // don't know what kind of thing myLoc is
            System.err.println("Unexpected node type in LHS of colon-access");
            System.exit(-1);
        }
        
        // do name analysis on RHS of colon-access in the tuple's symbol table
        if (!badAccess) {
			try {
				sym = tupleSymTab.lookupGlobal(myId.name()); // lookup
				if (sym == null) { // not found - RHS is not a valid field name
					ErrMsg.fatal(myId.lineNum(), myId.charNum(), 
								"Invalid tuple field name");
					badAccess = true;
				}
            
				else {
					myId.link(sym);  // link the symbol
					// if RHS is itself as tuple type, link the symbol for its tuple 
					// type to this colon-access node (to allow chained colon-access)
					if (sym instanceof TupleSym) {
						mySym = ((TupleSym)sym).getTupleType().sym();
					}
				}
			} catch (EmptySymTableException ex) {
				System.err.println("Unexpected EmptySymTableException " +
								" in TupleAccessNode.nameAnalysis");
				System.exit(-1);
			} 
        }
    }    

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myLoc.unparse(p, 0);
        p.print("):");
        myId.unparse(p, 0);
    }

    // 4 children
    private ExpNode myLoc;	
    private IdNode myId;
    private Sym mySym;          // link to Sym for tuple type
    private boolean badAccess;  // to prevent multiple, cascading errors
}

class AssignExpNode extends ExpNode {
    public AssignExpNode(ExpNode lhs, ExpNode exp) {
        myLhs = lhs;
        myExp = exp;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's 
     * two children
     ***/
    public void nameAnalysis(SymTable symTab) {
        myLhs.nameAnalysis(symTab);
        myExp.nameAnalysis(symTab);
    }

    /*
     * getType()
     * checks for various errors regarding type checking assign exps.
     * @return myExp's type if all is well, error type otherwise.
     */
    protected Type getType() {
        Type lhsType = myLhs.getType();
        Type expType = myExp.getType();
        if (lhsType.isErrorType() || expType.isErrorType()) {
            return new ErrorType();
        }
        // 18 - mismatched type
        if (!lhsType.equals(expType)) {
            ErrMsg.fatal(myLhs.myLineNum, myLhs.myCharNum,
                    TypeErrMsgs.msgs[18]);
            return new ErrorType();
        }
        // 23 - assignment to fctn name
        if ((myLhs.myExpId.sym() instanceof FctnSym) &&
                !(myExp instanceof CallExpNode)) {
            ErrMsg.fatal(myLhs.myLineNum, myLhs.myCharNum,
                    TypeErrMsgs.msgs[23]);
            return new ErrorType();
        }
        // 24 - assignment to tuple name
        if (myLhs.myExpId.sym() instanceof TupleDefSym) {
            ErrMsg.fatal(myLhs.myLineNum, myLhs.myCharNum,
                    TypeErrMsgs.msgs[24]);
            return new ErrorType();
        }

        // 25 - assignment to tuple var
        if (myLhs.myExpId.sym() instanceof TupleSym
                && !(myExp instanceof TupleAccessNode)) {
            ErrMsg.fatal(myLhs.myLineNum, myLhs.myCharNum,
                    TypeErrMsgs.msgs[25]);
            return new ErrorType();
        }
        myLineNum = myLhs.myLineNum;
        myCharNum = myLhs.myCharNum;
        return expType;
    }

    public void unparse(PrintWriter p, int indent) {
        if (indent != -1)  p.print("(");
        myLhs.unparse(p, 0);
        p.print(" = ");
        myExp.unparse(p, 0);
        if (indent != -1)  p.print(")");    
    }

    // 2 children
    private ExpNode myLhs;
    private ExpNode myExp;
}

class CallExpNode extends ExpNode {
    public CallExpNode(IdNode name, ExpListNode elist) {
        myId = name;
        myExpList = elist;
        myLineNum = myId.myLineNum;
        myCharNum = myId.myCharNum;
    }

    /**
     * getType()
     * checks for various errors regarding type checking assign exps.
     * @return myExp's type if all is well, error type otherwise.
     */
    public CallExpNode(IdNode name) {
        myId = name;
        myExpList = new ExpListNode(new LinkedList<ExpNode>());
    }

    protected Type getType() {
        Type idType = myId.getType();
        myExpList.getType();
        Sym fctnSym = myId.sym();
        if (idType.isErrorType()) {
            return new ErrorType();
        }

        // 7 - "Call attempt on non-function",
        if (!(fctnSym instanceof FctnSym)) {
            ErrMsg.fatal(myId.lineNum(), myId.charNum(),
                    TypeErrMsgs.msgs[7]);
            return new ErrorType();
        }

        // 8 - "Function call with wrong # of args",
        int expectedNumParams = ((FctnSym)fctnSym).getNumParams();
        int callActualNumParams = myExpList.size(); 
        if (expectedNumParams != callActualNumParams) {
            ErrMsg.fatal(myId.lineNum(), myId.charNum(),
                    TypeErrMsgs.msgs[8]);
            return new ErrorType();
        }

        // 9 - "Actual type does not match formal type",
        List<Type> expectedArgs = ((FctnSym)myId.sym()).getParamTypes();
        myExpList.getTypeForFormals(expectedArgs);

        // 10 - "Return value missing",
            
        // 11 - "Return with value in void function",

        // 12 - "Return value wrong type",
         
        return idType;  // if all checks ok.
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's 
     * two children
     ***/
    public void nameAnalysis(SymTable symTab) {
        myId.nameAnalysis(symTab);
        myExpList.nameAnalysis(symTab);
    } 

    // **** unparse ****
    public void unparse(PrintWriter p, int indent) {
        myId.unparse(p, 0);
        p.print("(");
        if (myExpList != null) {
            myExpList.unparse(p, 0);
        }
        p.print(")");   
    }

    // 2 children
    private IdNode myId;
    private ExpListNode myExpList;  // possibly null
}

abstract class UnaryExpNode extends ExpNode {
    public UnaryExpNode(ExpNode exp) {
        myExp = exp;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's child
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp.nameAnalysis(symTab);
    }
    
    // 1 child
    protected ExpNode myExp;
}

abstract class BinaryExpNode extends ExpNode {
    public BinaryExpNode(ExpNode exp1, ExpNode exp2) {
        myExp1 = exp1;
        myExp2 = exp2;
        myLineNum = myExp1.myLineNum;
        myCharNum = myExp1.myCharNum;
    }

    /***
     * nameAnalysis
     * Given a symbol table symTab, perform name analysis on this node's 
     * two children
     ***/
    public void nameAnalysis(SymTable symTab) {
        myExp1.nameAnalysis(symTab);
        myExp2.nameAnalysis(symTab);
    }


    /**
     * firstly runs getType() for both myExp1
     * and myExp2
     * also,
     * let f an operand in the operation.
     * below runs the following 3 checks for f,
     * setting the relevant field in the class.
     *     check 1: f is not fctn name that is not a fctn call
     *     check 2: f is not the name of a tuple
     *     check 3: f is not a tuple var
     */

    protected void checkForBadFctnTuple() {
        exp1Type = myExp1.getType();
        exp2Type = myExp2.getType();
        exp1IsFctnName = 
            myExp1.myExpId != null && 
            (myExp1.myExpId.sym() instanceof FctnSym) &&
            !(myExp1 instanceof CallExpNode);
        exp2IsFctnName = 
            myExp2.myExpId != null && 
            (myExp2.myExpId.sym() instanceof FctnSym) &&
            !(myExp2 instanceof CallExpNode);
        exp1IsTupleName = 
            myExp1.myExpId != null && 
            (myExp1.myExpId.sym() instanceof TupleDefSym);
        exp2IsTupleName = 
            myExp2.myExpId != null && 
            (myExp2.myExpId.sym() instanceof TupleDefSym);
        exp1IsTupleVar = 
            myExp1.myExpId != null && 
            (myExp1.myExpId.sym() instanceof TupleSym) &&
            !(myExp1 instanceof TupleAccessNode);
        exp2IsTupleVar = 
            myExp2.myExpId != null && 
            (myExp2.myExpId.sym() instanceof TupleSym) &&
            !(myExp2 instanceof TupleAccessNode);
    }

    // i have edited Type s.t. (FctnType).getType() returns
    // Fctn's return type.
    // below two fields set to true if exp1 is e.g. f 
    // where f is fctn name and f is not fctn call
    protected Type exp1Type; 
    protected Type exp2Type; 
    protected boolean exp1IsFctnName;
    protected boolean exp2IsFctnName;
    protected boolean exp1IsTupleName;
    protected boolean exp2IsTupleName;
    protected boolean exp1IsTupleVar;
    protected boolean exp2IsTupleVar;

    // 2 children
    protected ExpNode myExp1;
    protected ExpNode myExp2;
}

// **********************************************************************
// ****  Subclasses of UnaryExpNode
// **********************************************************************

class NotNode extends UnaryExpNode {
    public NotNode(ExpNode exp) {
        super(exp);
        myLineNum = exp.myLineNum;
        myCharNum = exp.myCharNum;
    }

    /**
     * getType()
     * checks for various errors regarding type checking exps.
     * @return myExp's type if all is well, error type otherwise.
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return expType;
        }
        if (!expType.isLogicalType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[15]);
            return new ErrorType();
        }
        return expType;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(~");
        myExp.unparse(p, 0);
        p.print(")");
    }
}

class UnaryMinusNode extends UnaryExpNode {
    public UnaryMinusNode(ExpNode exp) {
        super(exp);
    }

    /**
     * getType()
     * checks for various errors regarding type checking exps.
     * @return myExp's type if all is well, error type otherwise.
     */
    protected Type getType() {
        Type expType = myExp.getType();
        if (expType.isErrorType()) {
            return expType;
        }
        if (!expType.isIntegerType()) {
            ErrMsg.fatal(myExp.myLineNum, myExp.myCharNum,
                    TypeErrMsgs.msgs[13]);
            return new ErrorType();
        }
        myLineNum = myExp.myLineNum;
        myCharNum = myExp.myCharNum;
        return expType;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(-");
        myExp.unparse(p, 0);
        p.print(")");
    }
}

// **********************************************************************
// ****  Subclasses of BinaryExpNode
// **********************************************************************

/**
 * a class extending BinaryNode for 
 * binary arithmetic expressions.
 */
abstract class ArithmeticNode extends BinaryExpNode {
    public ArithmeticNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    /**
     * getType()
     * checks for various errors regarding type checking arithmetic exps.
     * @return myExp's type if all is well, error type otherwise.
     */
    protected Type getType() {
        checkForBadFctnTuple();
        Type toReturn = exp1Type; // return this if
                                  // nothing interferes.
                                  // contains all relevant
                                  // info.
        boolean exp1IsFunctionName = 
            myExp1.myExpId != null && 
            (myExp1.myExpId.sym() instanceof FctnSym) &&
            !(myExp1 instanceof CallExpNode);
        boolean exp2IsFunctionName = 
            myExp2.myExpId != null && 
            (myExp2.myExpId.sym() instanceof FctnSym) &&
            !(myExp2 instanceof CallExpNode);
        if (exp1Type.isErrorType() || exp2Type.isErrorType()) {
            // err troubleshooting ?breakpoint?
            // adjust if necessary
            toReturn = new ErrorType();
            return toReturn;
        }
        if (!exp1Type.isIntegerType() || exp1IsFctnName) {
            ErrMsg.fatal(myExp1.myLineNum, myExp1.myCharNum,
                    TypeErrMsgs.msgs[13]); 
            toReturn = new ErrorType();
        } 
        if (!exp2Type.isIntegerType() || exp2IsFctnName) {
            ErrMsg.fatal(myExp2.myLineNum, myExp2.myCharNum,
                    TypeErrMsgs.msgs[13]); 
            toReturn = new ErrorType();
        }
        return toReturn;
    }
}

class PlusNode extends ArithmeticNode {
    public PlusNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" + ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class MinusNode extends ArithmeticNode {
    public MinusNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" - ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class TimesNode extends ArithmeticNode {
    public TimesNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" * ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class DivideNode extends ArithmeticNode {
    public DivideNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" / ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

abstract class EqualityNode extends BinaryExpNode {
    public EqualityNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    /**
     * getType()
     * checks for various errors regarding type checking equality exps.
     * @return integer type if all is well, error type otherwise.
     */
    protected Type getType() {
        int myExp1Line = myExp1.myLineNum;
        int myExp1Char = myExp1.myCharNum;
        int myExp2Line = myExp2.myLineNum;
        int myExp2Char = myExp2.myCharNum;
        checkForBadFctnTuple();
        if (exp1Type.isErrorType() || exp2Type.isErrorType()) {
            return new ErrorType();
        }

        // case matching, 18-20


        // 18 - mismatched type
        if (!exp1Type.equals(exp2Type) ||     
            (exp1IsFctnName ^ exp2IsFctnName) ||
            (exp1IsTupleName ^ exp2IsTupleName) ||
            (exp1IsTupleVar ^ exp2IsTupleVar)) {
            ErrMsg.fatal(myExp1Line, myExp1Char,
                    TypeErrMsgs.msgs[18]); 
            return new ErrorType();
        }
        // 20 - fctn names
        if (exp1IsFctnName && exp2IsFctnName) {
            ErrMsg.fatal(myExp1Line, myExp1Char,
                    TypeErrMsgs.msgs[20]); 
            return new ErrorType();
        }

        // 19 - void fctn calls
        if (exp1Type.isVoidType() && exp2Type.isVoidType()) {
            ErrMsg.fatal(myExp1Line, myExp1Char,
                    TypeErrMsgs.msgs[19]); 
            return new ErrorType();
        }

        // 21 - tuple names
        if (exp1IsTupleName && exp2IsTupleName) {
            ErrMsg.fatal(myExp1Line, myExp1Char,
                    TypeErrMsgs.msgs[21]); 
            return new ErrorType();
        }

        // 22 - tuple vars
        if (exp1IsTupleVar && exp2IsTupleVar) {
            ErrMsg.fatal(myExp1Line, myExp1Char,
                    TypeErrMsgs.msgs[22]); 
            return new ErrorType();
        }
        return new LogicalType();
    }
}

class EqualsNode extends EqualityNode {
    public EqualsNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" == ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class NotEqualsNode extends EqualityNode {
    public NotEqualsNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" ~= ");
        myExp2.unparse(p, 0);
        p.print(")");
    }

}

/**
 * RelationalNode
 * a class extending BinaryExpNode for
 * binary comparison expressions.
 */
abstract class RelationalNode extends BinaryExpNode {
    public RelationalNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    /**
     * getType()
     * checks for various errors regarding type checking relational exps.
     * @return logical type if all is well, error type otherwise.
     */
    protected Type getType() {
        checkForBadFctnTuple();
        // return the following if everything is ok.
        Type toReturn = new LogicalType();
        if (exp1Type.isErrorType() || exp2Type.isErrorType()) {
            // ?breakpoint? based on err
            toReturn = new ErrorType();
            return toReturn;
        }

        if (!exp1Type.isIntegerType() || exp1IsFctnName) {
            ErrMsg.fatal(myExp1.myLineNum, myExp1.myCharNum,
                    TypeErrMsgs.msgs[14]);
            toReturn = new ErrorType();
        } 
        if (!exp2Type.isIntegerType() || exp2IsFctnName) {
            ErrMsg.fatal(myExp2.myLineNum, myExp2.myCharNum,
                    TypeErrMsgs.msgs[14]);
            toReturn = new ErrorType();
        }
        return toReturn;
    }
}

class GreaterNode extends RelationalNode {
    public GreaterNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" > ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class GreaterEqNode extends RelationalNode {
    public GreaterEqNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" >= ");
        myExp2.unparse(p, 0);
        p.print(")");
    }

}

class LessNode extends RelationalNode {
    public LessNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" < ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class LessEqNode extends RelationalNode {
    public LessEqNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" <= ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

/**
 * a class extending BinaryExpNode for
 * binary logical expressions.
 */
abstract class BinaryLogicalNode extends BinaryExpNode {
    public BinaryLogicalNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    /**
     * getType()
     * checks for various errors regarding type checking relational exps.
     * @return logical type if all is well, error type otherwise.
     */
    protected Type getType() {
        checkForBadFctnTuple();
        Type toReturn = exp1Type;
        if (exp1Type.isErrorType() || exp2Type.isErrorType()) {
            toReturn = new ErrorType();
            return toReturn;
        }

        if (!exp1Type.isLogicalType()) {
            ErrMsg.fatal(myExp1.myLineNum, myExp1.myCharNum,
                    TypeErrMsgs.msgs[15]);
            toReturn = new ErrorType();
        } 
        if (!exp2Type.isLogicalType()) {
            ErrMsg.fatal(myExp2.myLineNum, myExp2.myCharNum,
                    TypeErrMsgs.msgs[15]);
            toReturn = new ErrorType();
        }
        return toReturn;
    }
}

class AndNode extends BinaryLogicalNode {
    public AndNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" & ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

class OrNode extends BinaryLogicalNode {
    public OrNode(ExpNode exp1, ExpNode exp2) {
        super(exp1, exp2);
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myExp1.unparse(p, 0);
        p.print(" | ");
        myExp2.unparse(p, 0);
        p.print(")");
    }
}

/**
 * class TypeErrMsgs holds a String array of 
 * error messages for type-checking.
 */
class TypeErrMsgs {
    /* the String array */
    public static final String[] msgs = {
        "Write attempt of function name", // 0
        "Write attempt of tuple name", // 1
        "Write attempt of tuple variable", // 2
        "Write attempt of void", // 3
        "Read attempt of function name", // 4
        "Read attempt of tuple name", // 5
        "Read attempt of tuple variable", // 6
        "Call attempt on non-function", // 7
        "Function call with wrong # of args", // 8
        "Actual type does not match formal type", // 9
        "Return value missing", // 10
        "Return with value in void function", // 11
        "Return value wrong type", // 12
        "Arithmetic operator used with non-integer operand", // 13
        "Relational operator used with non-integer operand", // 14
        "Logical operator used with non-logical operand", // . // 15
        "Non-logical expression used in if condition", // 16
        "Non-logical expression used in while condition", // 17 
        "Mismatched type", // 18
        "Equality operator used with void function calls", // 19
        "Equality operator used with function names", // 20
        "Equality operator used with tuple names", // 21
        "Equality operator used with tuple variables", // 22
        "Assignment to function name", // 23
        "Assignment to tuple name", // 24
        "Assignment to tuple variable" // 25 
    };
}/
