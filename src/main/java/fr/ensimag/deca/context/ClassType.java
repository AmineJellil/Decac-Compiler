package fr.ensimag.deca.context;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;
import org.apache.commons.lang.Validate;

/**
 * Type defined by a class.
 *
 * @author gl55
 * @date 01/01/2026
 */
public class ClassType extends Type {
    
    protected ClassDefinition definition;
    
    public ClassDefinition getDefinition() {
        return this.definition;
    }
            
    @Override
    public ClassType asClassType(String errorMessage, Location l) {
        return this;
    }

    @Override
    public boolean isClass() {
        return true;
    }

    @Override
    public boolean isClassOrNull() {
        return true;
    }

    /**
     * Standard creation of a type class.
     */
    public ClassType(Symbol className, Location location, ClassDefinition superClass) {
        super(className);
        this.definition = new ClassDefinition(this, location, superClass);
    }

    /**
     * Creates a type representing a class className.
     * (To be used by subclasses only)
     */
    protected ClassType(Symbol className) {
        super(className);
    }
    

    @Override
    public boolean sameType(Type otherType) {
        //throw new UnsupportedOperationException("not yet implemented");
        return this.getName().equals(otherType.getName());
    }

    /**
     * Return true if potentialSuperClass is a superclass of this class.
     */
    public boolean isSubClassOf(ClassType potentialSuperClass) {
        //throw new UnsupportedOperationException("not yet implemented"); 
        if (this.sameType(potentialSuperClass)) {
            return true;
        }
        ClassDefinition classDef = this.getDefinition();
        while (classDef != null) {
            if (classDef.getType().sameType(potentialSuperClass)) {
                return true;
            }
            
            classDef = classDef.getSuperClass();
        }
        return false;
    }

    @Override
    public boolean assignCompatible(Type otherType) {
        if (this.sameType(otherType) || otherType.isNull()) {
            return true;
        }

        if (otherType.isClass()) {
            return this.isSubClassOf((ClassType) otherType);
        }


        return false;
    }

}
