/*
 * cs532 project file header
 * project : p1 , part 2
 *
 * name : david owen
 * csl username : dowen
 * email : dhowen@wisc.edu
 */


import java.util.*;

/**
 * class to create an Symbol Table object and create relevant 
 * methods for that object
 *
 * @author david owen
 */
public class SymTable {
	// list of hashmaps, each mapping String key -> Sym value
	private List<HashMap<String, Sym>> table; 

	/**
	 * constructor for SymTable class. initializes the SymTable's 
	 * List field to contain a single, empty HashMap.
	 */
	public SymTable() {
		this.table = new LinkedList<HashMap<String, Sym>>();
		this.table.add(0, new HashMap<String,Sym>());
	}

	/**
	 * helper function, when called, checks if list is empty,
	 * throws EmptySymTableException if this is the case.
	 * otherwise, does nothing.
	 *
	 * @throws EmptySymTableException if table is empty
	 */
	private void throwEmptyExceptionIfEmpty() 
			throws EmptySymTableException {
		if (this.table.isEmpty()) {
			throw new EmptySymTableException();
		}
	}

	/**
	 * If this SymTable's list is empty, throw an EmptySymTableException.
	 * If either name or sym (or both) is null, throw an 
	 * IllegalArgumentException.
	 * If the first HashMap in the list already contains the given name 
	 * as a key, throw a DuplicateSymNameException. 
	 * Otherwise, add the given name and sym 
	 * to the first HashMap in the list.
	 *
	 * @param name name of Symbol to map to Sym object
	 * @param sym Sym object stored in SymTable
	 * @throws EmptySymTableException if table is empty
	 * @throws DuplicateSymNameException if first map in table contains
	 * passed name param
	 * @throws IllegalArgumentException if name or sym param null
	 */
	public void addDecl(String name, Sym sym) 
			throws DuplicateSymNameException, EmptySymTableException {
		if (name == null || sym == null) {
			throw new IllegalArgumentException();
		}
		throwEmptyExceptionIfEmpty();
		HashMap<String, Sym> frontMap = this.table.get(0);
		if (!frontMap.containsKey(name)) {
			frontMap.put(name, sym);
		} else {
			throw new DuplicateSymNameException(); 
		}
	}

	/**
	 * Add a new, empty HashMap to the front of the list.
	 */
	public void addScope() {
		this.table.add(0, new HashMap<String, Sym>());
	}

	/**
	 * If this SymTable's list is empty, throw an EmptySymTableException. 
	 * Otherwise, if the first HashMap in the list contains name as a key,
	 * return the associated Sym; otherwise, return null. 
	 *
	 * @param name key for Sym object to look for
	 * @throws EmptySymTableException if table is empty
	 * @return null if first map in table does not contain name param, else 
	 * returns Sym object mapped to name param in first map
	 */
	public Sym lookupLocal(String name) throws EmptySymTableException {
		throwEmptyExceptionIfEmpty();
		// will return null if not in specified map
		return this.table.get(0).get(name); 
	}

	/**
	 * If this SymTable's list is empty, throw an EmptySymTableException. 
	 * Otherwise, if any HashMap in the list contains name as a key, return 
	 * the first associated Sym
	 *
	 * @param name key for Sym object to look for
	 * @throws EmptySymTableException if table is empty
	 * @return null no map in table contains name param, else 
	 * returns Sym object mapped to name param in first map where found
	 */
	public Sym lookupGlobal(String name) throws EmptySymTableException {
		throwEmptyExceptionIfEmpty();
		Sym returnValue = null;
		for (HashMap<String, Sym> map : this.table) {
			Sym keyLookup = map.get(name);
			if (keyLookup != null) {
				returnValue = keyLookup;
				break;
			}
		}
		return returnValue;
	}

	/**
	 * If this SymTable's list is empty, throw an EmptySymTableException; 
	 * otherwise, remove the HashMap from the front of the list.
	 *
	 * @throws EmptySymTableException if table is empty
	 */
	public void removeScope() throws EmptySymTableException {
		throwEmptyExceptionIfEmpty();
		this.table.remove(0);
	}

	/**
	 * for each HashMap M in the list, print M.toString() followed by a 
	 * newline
	 */
	public void print() {
		System.out.println("\n++++ SYMBOL TABLE");
		for (HashMap<String, Sym> map : this.table) {
			System.out.println(map.toString());
		}
		System.out.println("\n++++ END TABLE");
	}

}
