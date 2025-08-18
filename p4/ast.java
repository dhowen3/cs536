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
//        GreaterNode,     GreaterEqNode,   AndNode,       OrNode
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

    // added in p4 - many classes have analyze() method for name
    // analysis. but we do not require it at this top level.

}

// **********************************************************************
//   ProgramNode, DeclListNode, StmtListNode, ExpListNode, 
//   FormalsListNode, FctnBodyNode
// **********************************************************************

class ProgramNode extends ASTnode {
    public ProgramNode(DeclListNode L) {
        myDeclList = L;
        myTable = new SymTable();
    }

    public void unparse(PrintWriter p, int indent) {
        myDeclList.unparse(p, indent);
    }

    public void analyze() {
        myTable.addScope();
        myDeclList.analyze(myTable);
        //myTable.print(); //debug
    }

    // 1 child
    private DeclListNode myDeclList;
    private SymTable myTable;
}

class DeclListNode extends ASTnode {
    public DeclListNode(List<DeclNode> S) {
        myDecls = S;
        iAmValidDeclList = true;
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

    public void analyze(SymTable table) {
        Iterator it = myDecls.iterator();
        DeclNode current = null;
        try {
            while (it.hasNext()) {
                current = (DeclNode)it.next();
                current.analyze(table);
                iAmValidDeclList = iAmValidDeclList && current.iAmValidDecl;
            }
        } catch (NoSuchElementException ex) {
            System.err.println("unexpected NoSuchElementException in DeclListNode.print");
            System.exit(-1);
        }
    }

    // list of children (DeclNodes)
    private List<DeclNode> myDecls;
    boolean iAmValidDeclList;
}

class StmtListNode extends ASTnode {
    public StmtListNode(List<StmtNode> S) {
        myStmts = S;
    }

    public void unparse(PrintWriter p, int indent) {
        Iterator<StmtNode> it = myStmts.iterator();
        while (it.hasNext()) {
            it.next().unparse(p, indent);
        } 
    }

    public void analyze(SymTable table) {
        Iterator<StmtNode> it = myStmts.iterator();
        while (it.hasNext()) {
            it.next().analyze(table);
        } 
    }

    // list of children (StmtNodes)
    private List<StmtNode> myStmts;
}

class ExpListNode extends ASTnode {
    public ExpListNode(List<ExpNode> S) {
        myExps = S;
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

    public void analyze(SymTable table) {
        Iterator<ExpNode> it = myExps.iterator();
        while (it.hasNext()) {
            it.next().analyze(table);
        } 
    }

    // list of children (ExpNodes)
    private List<ExpNode> myExps;
}

class FormalsListNode extends ASTnode {
    public FormalsListNode(List<FormalDeclNode> S) {
        myFormals = S;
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

    // should be unused.
    public void analyze(SymTable table) {
        System.err.println("wrong analyze method called for Formals List");
        System.err.println("exiting");
        System.exit(-1);
    }

    public void analyze(SymTable table, LinkedList<String> paramList) {
        Iterator<FormalDeclNode> it = myFormals.iterator();
        FormalDeclNode current = null;
        if (it.hasNext()) { // if there is at least one element
            current = it.next();
            current.analyze(table);
            if (current.iAmValidDecl) {
                paramList.add(current.getType());
            }
            while (it.hasNext()) {  // traverse remainder of list
                current = it.next();
                current.analyze(table);
                if (current.iAmValidDecl) {
                    paramList.add(current.getType());
                }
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

    public void unparse(PrintWriter p, int indent) {
        myDeclList.unparse(p, indent);
        myStmtList.unparse(p, indent);
    }

    public void analyze(SymTable table) {
        myDeclList.analyze(table);
        myStmtList.analyze(table);
    }

    // 2 children
    private DeclListNode myDeclList;
    private StmtListNode myStmtList;
}


// **********************************************************************
// ****  DeclNode and its subclasses
// **********************************************************************

abstract class DeclNode extends ASTnode {
    abstract public void analyze(SymTable table); 

    // called on all decls
    // return true if decl valid hence added to table else false
    protected boolean addDecl(IdNode id, SymTable table) {
        Sym newSym = id.mySym;
        try {
            table.addDecl(id.myStrVal, newSym);
        } catch (DuplicateSymNameException dsm) {
            ErrMsg.fatal(id.myLineNum, id.myCharNum, ErrMsg.multDeclId); 
            return false;
        } catch (EmptySymTableException est) {
            System.err.println("empty sym table in addDecl. exiting");
            System.exit(-1);
        }
        return true;
    }

    // will not be called on fctn but called on the others
    protected boolean hasNonVoidType(IdNode id, TypeNode type) {
        boolean toReturn = true;
        if (type.getType().equals("void")) {
            ErrMsg.fatal(id.myLineNum, id.myCharNum, ErrMsg.badDeclVoid);
            toReturn = false;
        }
        return toReturn;
    }

    boolean iAmValidDecl;
}

class VarDeclNode extends DeclNode {
    public VarDeclNode(TypeNode type, IdNode id, int size) {
        myType = type;
        myId = id;
        mySize = size;
        iAmValidDecl = true;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparseDecl(p, 0);
        p.println(".");
    }


    public void analyze(SymTable table) {
        if (myType instanceof TupleNode) {
            String tupleName = myType.myIdRef.myStrVal;
            VarSym newSym = new VarSym(tupleName);
            myId.mySym = newSym;
            iAmValidDecl = this.addDecl(myId, table);
            /*
            String tupleName = myType.myIdRef.myStrVal;
            VarSym newSym = new VarSym(tupleName);
            myId.mySym = newSym;
            Sym foundSym = null;
            try {
                foundSym = table.lookupGlobal(tupleName);
            } catch (Exception e) {
            }
            if (foundSym == null) {
                ErrMsg.fatal(myId.myLineNum, myId.myCharNum, 
                        ErrMsg.badDeclTuple);
            } else {
                this.addDecl(myId, table);
            }
            */
        } else if (this.hasNonVoidType(myId, myType)) {
            VarSym newSym = new VarSym(myType.getType()); 
            myId.mySym = newSym;
            iAmValidDecl = this.addDecl(myId, table);
        } else {
            // has void type in this case
            // run 2nd check to see if also multiply declared
            try {
                if (table.lookupLocal(myId.myStrVal) != null) {
                    ErrMsg.fatal(myId.myLineNum, myId.myCharNum, 
                            ErrMsg.multDeclId); 
                }
            } catch (Exception e) {
            }
        }
        //myId.analyze(table);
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

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparseDecl(p, 0);
        p.print("{");
        myFormalsList.unparse(p, 0);
        p.println("} [");
        myBody.unparse(p, indent+4);
        p.println("]\n");
    }

    public void analyze(SymTable table) {
        FctnSym newSym = new FctnSym(myType.getType());
        myId.mySym = newSym;
        boolean addedToTable = this.addDecl(myId, table);
        table.addScope();
        myFormalsList.analyze(table, newSym.myParams);
        myBody.analyze(table);
        try {
            table.removeScope();
        } catch (EmptySymTableException estt) {
            // should never occur as we added scope 6 lines above
            System.err.println("unexpected empty sym table exception, fctn decl node, analyze");
            System.exit(-1);
        }
        // don't run non-void check here.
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
        this.myId = id;
        iAmValidDecl = true;
    }

    public void unparse(PrintWriter p, int indent) {
        myType.unparse(p, 0);
        p.print(" ");
        myId.unparseDecl(p, 0);
    }

    public void analyze(SymTable table) {
        if (this.hasNonVoidType(myId, myType)) {
            // using VarSym for FormalSym, should be ok.
            VarSym newSym = new VarSym(myType.getType()); 
            myId.mySym = newSym;
            iAmValidDecl = this.addDecl(myId, table);
        } else {
            iAmValidDecl = false;
        }
    }

    String getType() {
        return myType.getType();
    }

    // 2 children
    private TypeNode myType;
    private IdNode myId;
}

class TupleDeclNode extends DeclNode {
    public TupleDeclNode(IdNode id, DeclListNode declList) {
        myId = id;
		myDeclList = declList;
        iAmValidDecl = true;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("tuple ");
        myId.unparseDecl(p, 0);
        p.println(" {");
        myDeclList.unparse(p, indent+4);
        doIndent(p, indent);
        p.println("}.\n");
    }

    public void analyze(SymTable table) {
        TupleDeclSym newSym = new TupleDeclSym("tuple");
        myId.mySym = newSym;
        myDeclList.analyze(myId.mySym.myFields);
        // myId.mySym.myFields.print();
        // may need to reorder this check - look @ specs.pdf
        // skip void check? always is tuple type if we're in this node?
        if (myDeclList.iAmValidDeclList && this.iAmValidDecl) { 
            this.addDecl(myId, table);
        } else {
            this.iAmValidDecl = false;
            ErrMsg.fatal(myId.myLineNum, myId.myCharNum, ErrMsg.badDeclTuple);
        }
    }

    // 2 children
    private IdNode myId;
	private DeclListNode myDeclList;
}

// **********************************************************************
// *****  TypeNode and its subclasses
// **********************************************************************

abstract class TypeNode extends ASTnode {
    abstract String getType();
    public IdNode myIdRef; // null except for TupleNode
}

class LogicalNode extends TypeNode {
    public LogicalNode() {
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("logical");
    }

    String getType() {
        return "logical";
    }

    public void analyze(SymTable table) {
        // do nothing
    }

}

class IntegerNode extends TypeNode {
    public IntegerNode() {
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("integer");
    }

    String getType() {
        return "integer";
    }

    public void analyze(SymTable table) {
        // do nothing
    }
}

class VoidNode extends TypeNode {
    public VoidNode() {
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("void");
    }


    String getType() {
        return "void";
    }

    public void analyze(SymTable table) {
        // do nothing
    }
}

class TupleNode extends TypeNode {
    public TupleNode(IdNode id) {
		myId = id;
        myIdRef = id;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("tuple ");
        myId.unparse(p, 0);
    }

    String getType() {
        return "tuple " + myId.mySym.getType();
    }

    public void analyze(SymTable table) {
        // do nothing
    }
	
	// 1 child
    public IdNode myId;
}

// **********************************************************************
// ****  StmtNode and its subclasses
// **********************************************************************

abstract class StmtNode extends ASTnode {
    abstract public void analyze(SymTable table);
}

class AssignStmtNode extends StmtNode {
    public AssignStmtNode(AssignExpNode assign) {
        myAssign = assign;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myAssign.unparse(p, -1); // no parentheses
        p.println(".");
    }

    public void analyze(SymTable table) {
        myAssign.analyze(table);
    }

    // 1 child
    private AssignExpNode myAssign;
}

class PostIncStmtNode extends StmtNode {
    public PostIncStmtNode(ExpNode exp) {
        myExp = exp;
    }

    public void analyze(SymTable table) {
        myExp.analyze(table);
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myExp.unparse(p, 0);
        p.println("++.");
    }

    // 1 child
    private ExpNode myExp;
}

class PostDecStmtNode extends StmtNode {
    public PostDecStmtNode(ExpNode exp) {
        myExp = exp;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myExp.unparse(p, 0);
        p.println("--.");
    }

    public void analyze(SymTable table) {
        myExp.analyze(table);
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

    public void analyze(SymTable table) {
        myExp.analyze(table);
        table.addScope();
        myDeclList.analyze(table);
        myStmtList.analyze(table);
        try {
            // should always be fine because we added scope
            // a few lines earlier.
            table.removeScope();
        } catch (EmptySymTableException este) {
            System.err.println("unexpected empty sym table exception " +
                    "in IfStmtNode. exiting."); 
            System.exit(-1);
        }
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

    public void analyze(SymTable table) {
        myExp.analyze(table);
        table.addScope();
        myThenDeclList.analyze(table);
        myThenStmtList.analyze(table);
        try {
            // should always be fine because we added scope
            // a few lines earlier.
            table.removeScope();
        } catch (EmptySymTableException este) {
            System.err.println("unexpected empty sym table exception " +
                    "in IfStmtNode. exiting."); 
            System.exit(-1);
        }
        table.addScope();
        myElseDeclList.analyze(table);
        myElseStmtList.analyze(table);
        try {
            // should always be fine because we added scope
            // a few lines earlier.
            table.removeScope();
        } catch (EmptySymTableException este) {
            System.err.println("unexpected empty sym table exception " +
                    "in IfStmtNode. exiting."); 
            System.exit(-1);
        }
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

    public void analyze(SymTable table) {
        myExp.analyze(table);
        table.addScope();
        myDeclList.analyze(table);
        myStmtList.analyze(table);
        try {
            // should always be fine because we added scope
            // a few lines earlier.
            table.removeScope();
        } catch (EmptySymTableException este) {
            System.err.println("unexpected empty sym table exception " +
                    "in WhileStmtNode. exiting."); 
            System.exit(-1);
        }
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

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("read >> ");
        myExp.unparse(p, 0);
        p.println(".");
    }

    public void analyze(SymTable table) {
        myExp.analyze(table);
    }

    // 1 child (actually can only be an IdNode or a TupleAccessNode)
    private ExpNode myExp;
}

class WriteStmtNode extends StmtNode {
    public WriteStmtNode(ExpNode exp) {
        myExp = exp;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        p.print("write << ");
        myExp.unparse(p, 0);
        p.println(".");
    }

    public void analyze(SymTable table) {
        myExp.analyze(table);
    }

    // 1 child
    private ExpNode myExp;
}

class CallStmtNode extends StmtNode {
    public CallStmtNode(CallExpNode call) {
        myCall = call;
    }

    public void unparse(PrintWriter p, int indent) {
        doIndent(p, indent);
        myCall.unparse(p, indent);
        p.println(".");
    }

    public void analyze(SymTable table) {
        myCall.analyze(table);
    }

    // 1 child
    private CallExpNode myCall;
}

class ReturnStmtNode extends StmtNode {
    public ReturnStmtNode(ExpNode exp) {
        myExp = exp;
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

    public void analyze(SymTable table) {
        myExp.analyze(table);
    }

    // 1 child
    private ExpNode myExp; // possibly null
}

// **********************************************************************
// ****  ExpNode and its subclasses
// **********************************************************************

abstract class ExpNode extends ASTnode {
    abstract public void analyze(SymTable table);
    public boolean valid = true;
    public IdNode myIdRef;
    public String myStrVal;
}

class TrueNode extends ExpNode {
    public TrueNode(int lineNum, int charNum) {
        myLineNum = lineNum;
        myCharNum = charNum;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("True");
    }

    private int myLineNum;
    private int myCharNum;

    public void analyze(SymTable table) {
        // do nothing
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

    private int myLineNum;
    private int myCharNum;


    public void analyze(SymTable table) {
        // do nothing
    }
}

class IdNode extends ExpNode {
    public IdNode(int lineNum, int charNum, String strVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myStrVal = strVal;
        Sym mySym = null;
        myIdRef = this;
    }

    public void unparseDecl(PrintWriter p, int indent) {
        p.print(myStrVal);
    }


    public void unparse(PrintWriter p, int indent) {
        String toPrint = "";
        if (mySym == null) {
            //p.print("null");
            p.print(myStrVal); // in tuple decl's
        } else if (mySym instanceof FctnSym) {
            FctnSym fctnSym = (FctnSym)mySym;
            toPrint += this.myStrVal;
            toPrint += "<";
            int numParams = fctnSym.myParams.size();
            if (numParams != 0) {
                for (int i = 0; i < numParams - 1; ++i) {
                    toPrint += fctnSym.myParams.get(i);
                    toPrint += ",";
                }
                toPrint += fctnSym.myParams.get(numParams - 1);
            } else {
                toPrint += " "; // for some reason in specs it's dif 
                                // for zero size list
            }
            toPrint += "->" + fctnSym.getType();
            toPrint += ">";
        } else if (mySym instanceof TupleSym) {
            toPrint = this.myStrVal + "<" + mySym.getType() + ">"; 
        } else if (mySym instanceof VarSym) {
            toPrint = this.myStrVal + "<" + mySym.getType() + ">"; 
        } else {
            System.err.println("ambiguous Sym encountered in unparse." + 
                    "exiting.");
            System.exit(-1);
        }
        p.print(toPrint);
    }

    // lookup global
    // do i need some sort of boolean field that indicates if Sym was found
    // in table?
    public void analyze(SymTable table) {
        Sym foundSym = null;
        try {
            foundSym = table.lookupGlobal(myStrVal);
            if (foundSym != null) {
                mySym = foundSym;
            }
        } catch (EmptySymTableException este) {
            // do nothing, foundSym can remain null.
        }
        if (foundSym == null) {
            ErrMsg.fatal(myLineNum, myCharNum, ErrMsg.undeclId);
        } else {
            // if i add boolean field i set to true here.
        }
    }

    // change all IdNode fields
    // public -> protected such that all can be used
    // for reporting errors in name-analysis
    int myLineNum;
    int myCharNum;
    String myStrVal;
    Sym mySym;
}

class IntLitNode extends ExpNode {
    public IntLitNode(int lineNum, int charNum, int intVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myIntVal = intVal;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print(myIntVal);
    }

    private int myLineNum;
    private int myCharNum;
    private int myIntVal;

    public void analyze(SymTable table) {
        // do nothing
    }
}

class StrLitNode extends ExpNode {
    public StrLitNode(int lineNum, int charNum, String strVal) {
        myLineNum = lineNum;
        myCharNum = charNum;
        myStrVal = strVal;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print(myStrVal);
    }

    private int myLineNum;
    private int myCharNum;
    private String myStrVal;

    public void analyze(SymTable table) {
        // do nothing
    }
}

class TupleAccessNode extends ExpNode {
    public TupleAccessNode(ExpNode loc, IdNode id) {
        myLoc = loc;	
        this.myId = id;
        this.myIdRef = id;
    }

    public void unparse(PrintWriter p, int indent) {
        p.print("(");
        myLoc.unparse(p, 0);
        p.print("):");
        myId.unparse(p, 0);
    }

    public void analyze(SymTable table) {
        myLoc.analyze(table);
        // myId.analyze(table);
        SymTable parentTable = null;
        Sym foundSym = null;
        try {
            IdNode parentTuple = myLoc.myIdRef;
            String parentType = parentTuple.mySym.getType();
            foundSym = table.lookupGlobal(parentType);
            parentTable = foundSym.myFields;
            myId.analyze(parentTable);
        } catch (Exception e) {
            // System.out.println(e);
            // including null pointer exception
        }
        // LHS check
        if (parentTable == null) {
            ErrMsg.fatal(myLoc.myIdRef.myLineNum, myLoc.myIdRef.myCharNum, 
                    ErrMsg.badTupleLhs);
            return;
        }
        // RHS check
        boolean isFound = false;
        try {
            isFound = parentTable.lookupGlobal(myId.myStrVal) != null;
        } catch (Exception e) {
        }
        if (!isFound) {
            ErrMsg.fatal(myLoc.myIdRef.myLineNum, myLoc.myIdRef.myCharNum, 
                    ErrMsg.badTupleRhs);
            return;
        }
        //myId.mySym = foundSym;
    }
        /*
        // base.cup => loc only derives IdNode or TupleAccessNode
        if (myLoc instanceof TupleAccessNode) {
            SymTable parentTable = null; // parentTuple.myFields
            try {
                IdNode parentTuple = myLoc.myIdRef;
                String parentType = parentTuple.mySym.getType();
                Sym foundSym = table.lookupGlobal(parentType);
                parentTable = foundSym.myFields;
            } catch (Exception e) {
                // System.out.println(e);
                // including null pointer exception
            }
            if (parentTable == null) {
                ErrMsg.fatal(myLoc.myIdRef.myLineNum, myLoc.myIdRef.myCharNum, 
                        ErrMsg.badTupleLhs);
                return;
            } else {
                
            }
        } else if (myLoc instanceof IdNode) {
            //////////////////////////////////// Plane
            String parentName = myLoc.myIdRef.myStrVal;
            SymTable parentTable = null;
            try {
                Sym foundSym = table.lookupGlobal(parentName);
                System.out.println(foundSym);
                if (foundSym.toString().equals("Plane")) {
                    System.out.println("uwu");
                    System.out.println(foundSym.myFields == null);
                }
                parentTable = foundSym.myFields;
            } catch (Exception e) {
                // System.out.println(e);
                // including null pointer exception
            }
            // handle LHS check
            if (parentTable == null) {
                ErrMsg.fatal(myLoc.myIdRef.myLineNum, myLoc.myIdRef.myCharNum, 
                        ErrMsg.badTupleLhs);
                return;
            } 
            parentTable.print();
            // handle RHS check
            boolean isFound = false;
            try {
                isFound = parentTable.lookupGlobal(myId.myStrVal) != null;
            } catch (Exception e) {
            }
            if (!isFound) {
                ErrMsg.fatal(myLoc.myIdRef.myLineNum, myLoc.myIdRef.myCharNum, 
                        ErrMsg.badTupleRhs);
                return;
            }
            */


    // 2 children
    private ExpNode myLoc;	
    public IdNode myId;
}

class AssignExpNode extends ExpNode {
    public AssignExpNode(ExpNode lhs, ExpNode exp) {
        myLhs = lhs;
        myExp = exp;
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

    public void analyze(SymTable table) {
        myLhs.analyze(table);
        myExp.analyze(table);
    }
}

class CallExpNode extends ExpNode {
    public CallExpNode(IdNode name, ExpListNode elist) {
        myId = name;
        myExpList = elist;
    }

    public CallExpNode(IdNode name) {
        myId = name;
        myExpList = new ExpListNode(new LinkedList<ExpNode>());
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

    public void analyze(SymTable table) {
        myId.analyze(table);
        myExpList.analyze(table);
    }


    // 2 children
    public IdNode myId;
    private ExpListNode myExpList;  // possibly null
}

abstract class UnaryExpNode extends ExpNode {
    public UnaryExpNode(ExpNode exp) {
        myExp = exp;
    }

    public void analyze(SymTable table) {
        myExp.analyze(table);
    }

    // 1 child
    protected ExpNode myExp;
}

abstract class BinaryExpNode extends ExpNode {
    public BinaryExpNode(ExpNode exp1, ExpNode exp2) {
        myExp1 = exp1;
        myExp2 = exp2;
    }

    public void analyze(SymTable table) {
        myExp1.analyze(table);
        myExp2.analyze(table);
    }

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

    public void unparse(PrintWriter p, int indent) {
        p.print("(-");
        myExp.unparse(p, 0);
        p.print(")");
    }

}

// **********************************************************************
// ****  Subclasses of BinaryExpNode
// **********************************************************************

class PlusNode extends BinaryExpNode {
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

class MinusNode extends BinaryExpNode {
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

class TimesNode extends BinaryExpNode {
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

class DivideNode extends BinaryExpNode {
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

class EqualsNode extends BinaryExpNode {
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

class NotEqualsNode extends BinaryExpNode {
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

class GreaterNode extends BinaryExpNode {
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

class GreaterEqNode extends BinaryExpNode {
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

class LessNode extends BinaryExpNode {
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

class LessEqNode extends BinaryExpNode {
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


class AndNode extends BinaryExpNode {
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

class OrNode extends BinaryExpNode {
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
