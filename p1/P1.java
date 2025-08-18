/*
 * cs532 project file header
 * project : p1 , part 1
 *
 * name : david owen
 * csl username : dowen
 * email : dhowen@wisc.edu
 */

/**
 * class with the goal of testing other classes which will create a symbol
 * table
 *
 * @author david owen
 */
public class P1 {

	/**
	 * main() function runs tests to see if SymTable and Sym behave correctly
	 *
	 * @param args unused
	 */
	public static void main(String[] args) {

		System.out.println("Testing...");

		// test - confirm Sym constructed w / out exception
		try {
			String oneTimeStr = "test";
			Sym oneTimeSym = new Sym(oneTimeStr);
		} catch (Exception e) {
			System.out.println("Exception thrown during construction of Sym");
		}

		// test - confirm SymTable constructed w / out exception
		try {
			SymTable oneTimeTable = new SymTable();
		} catch (Exception e) {
			System.out.println("Exception thrown during construction of " +
					"SymTable");
		}

		// declare vars to be used throughout main()
		String newStr = "test";
		Sym newSym = new Sym(newStr);
		SymTable newTable = new SymTable();

		// test - confirm Sym's getType() returns type passed
		// to constructor
		if (!newStr.equals(newSym.getType())) {
			System.out.println("Sym's getType() did not correctly return " +
					"Sym's type");
		}

		// test - confirm Sym's toString() returns type passed
		// to constructor. 
		if (!newStr.equals(newSym.toString())) {
			System.out.println("Sym's getType() did not correctly return " +
					"Sym's type");
		}

		// test - confirm addDecl() throws EmptySymTableException
		// when SymTable is empty
		try {
			newTable.addDecl(newStr, newSym); 
			System.out.println("addDecl() did not throw any exception when " +
					"called on empty SymTable.");
		} catch (EmptySymTableException esm) {
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown when addDecl() " +
					"called on empty SymTable.");
		}

		// test - confirm removeScope() throws EmptySymTableException
		// when SymTable is empty
		try {
			newTable.removeScope();
			System.out.println("removeScope() did not throw any exception " +
					"when called on empty SymTable().");
		} catch (EmptySymTableException esm) {
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown when " +
					"removeScope() called on empty SymTable.");
		}


		// test - confirm lookupLocal() throws EmptySymTableException
		// when SymTable is empty
		try {
			newTable.lookupLocal(newStr);
			System.out.println("lookupLocal() did not throw any exception " +
					"when called on empty SymTable().");
		} catch (EmptySymTableException esm) {
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown when " +
					"lookupLocal() called on empty SymTable.");
		}

		// test - confirm lookupGlobal() throws EmptySymTableException
		// when SymTable is empty
		try {
			newTable.lookupGlobal(newStr);
			System.out.println("lookupGlobal() did not throw any exception " +
					"when called on empty SymTable().");
		} catch (EmptySymTableException esm) {
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown when " +
					"lookupGlobal() called on empty SymTable.");
		}

		// add hashmap to SymTable() now
		newTable.addScope();

		// test - confirm EmptySymTableException is no longer thrown for 
		// any of the previously tested methods
		try {
			newTable.addDecl(newStr, newSym);
			newTable.lookupLocal(newStr);
			newTable.lookupGlobal(newStr);
			newTable.removeScope(); // re-add after this
		} catch (EmptySymTableException esm) {
			System.out.println("EmptySymTableException thrown " +
					"on a non-empty SymTable.");
		} catch (Exception e) {
			System.out.println("Unexpected exception thrown on a " +
					"non-empty SymTable.");
		}

		// re-add hashmap to SymTable() now
		newTable.addScope();

		// test - confirm addDecl() throws IllegalArgumentException when
		// name argument is null
		try {
			newTable.addDecl(null, newSym);
			System.out.println("SymTable's addDecl() did not throw " + 
					"any exception when addDecl() passed null name " +
					"argument.");
		} catch (IllegalArgumentException iae) {
		} catch (Exception e) {
			System.out.println("SymTable's addDecl() throws unexpected " +
					"exception when addDecl() passed null name argument.");
		}


		// test - confirm addDecl() throws IllegalArgumentException when
		// sym argument is null
		try {
			newTable.addDecl(newStr, null);
			System.out.println("SymTable's addDecl() did not throw " + 
					"any exception when addDecl() passed null sym " +
					"argument.");
		} catch (IllegalArgumentException iae) {
		} catch (Exception e) {
			System.out.println("SymTable's addDecl() throws unexpected " +
					"exception when addDecl() passed null sym argument.");
		}

		// test - confirm addDecl() throws IllegalArgumentException when
		// both name and sym argument null
		try {
			newTable.addDecl(null, null);
			System.out.println("SymTable's addDecl() did not throw " + 
					"any exception when addDecl() passed two null args.");
		} catch (IllegalArgumentException iae) {
		} catch (Exception e) {
			System.out.println("SymTable's addDecl() throws unexpected " +
					"exception when addDecl() passed two null args.");
		}

		// test - confirm addDecl() throws DuplicateSymNameException
		// when adding the same (name, Sym) two times to the same
		// HashMap
		try {
			newTable.addDecl(newStr, newSym);
			newTable.addDecl(newStr, newSym);
			System.out.println("SymTable's addDecl() did not throw " + 
					"any exception when addDecl() passed the same " +
					"string twice in the same scope.");
		} catch (DuplicateSymNameException e) {
		} catch (Exception e) {
			System.out.println("SymTable's addDecl() throws unexpected " +
					"exception when addDecl() passed the same string " +
					"twice in the same scope.");
		}


		// test - confirm print() works as expected
		System.out.println("Testing print...");
		System.out.println("Please confirm output contains the following: " +
				newStr.toString());
		newTable.print();

		System.out.println("Testing complete.");
	}
}
