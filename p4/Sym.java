import java.util.LinkedList;

class Sym {
	private String type;
	
	public Sym(String type) {
        // should not be called
        /*
        System.err.println("ambiguous Sym object created");
        System.err.println("exiting");
        System.exit(-1);
        */
		this.type = type;
	}
	
	public String getType() {
		return type;
	}

	public String toString() {
		return type;
	}
    public Sym(String type, LinkedList<Sym> list) {
        // should not be called
        /*
        System.err.println("ambiguous Sym object created");
        System.err.println("exiting");
        System.exit(-1);
        */
    }

    public SymTable myFields; 
}

class TupleDeclSym extends Sym {
    // unchanged from Sym class
	public TupleDeclSym(String type) {
        super(type);
        this.myFields = new SymTable();
        myFields.addScope();
	}

    public TupleDeclSym(String type, SymTable table) {
        super(type);
        // should not be called
        System.err.println("var method called fn/tuple constructor");
        System.err.println("exiting");
        System.exit(-1);
    }
}

class VarSym extends Sym {
    // unchanged from Sym class
	public VarSym(String type) {
        super(type);
	}

    public VarSym(String type, SymTable table) {
        super(type);
        // should not be called
        System.err.println("var method called fn/tuple constructor");
        System.err.println("exiting");
        System.exit(-1);
    }
}

class FctnSym extends Sym {
    public LinkedList<String> myParams;
    
    public FctnSym(String type) {
        super(type);
        this.myParams = new LinkedList();
    }

    public void addParam(String paramType) {
        this.myParams.add(paramType);
    }

    public int getNumParams() {
        return this.myParams.size();
    }
}

class TupleSym extends Sym {
    public TupleSym(String type) {
        super(type);
        this.myFields = new SymTable();
        myFields.addScope();
    }

    // public SymTable myFields;
}
