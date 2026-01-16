package fr.ensimag.deca.context;

import fr.ensimag.deca.DecacCompiler;
import java.util.HashMap;
import java.util.Map;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;

// A FAIRE: étendre cette classe pour traiter la partie "avec objet" de Déca
/**
 * Environment containing types. Initially contains predefined identifiers, more
 * classes can be added with declareClass().
 *
 * @author gl55
 * @date 01/01/2026
 */
public class EnvironmentType {
    public EnvironmentType(DecacCompiler compiler) {
        
        envTypes = new HashMap<Symbol, TypeDefinition>();
        
        Symbol intSymb = compiler.createSymbol("int");
        INT = new IntType(intSymb);
        envTypes.put(intSymb, new TypeDefinition(INT, Location.BUILTIN));

        Symbol floatSymb = compiler.createSymbol("float");
        FLOAT = new FloatType(floatSymb);
        envTypes.put(floatSymb, new TypeDefinition(FLOAT, Location.BUILTIN));

        Symbol voidSymb = compiler.createSymbol("void");
        VOID = new VoidType(voidSymb);
        envTypes.put(voidSymb, new TypeDefinition(VOID, Location.BUILTIN));

        Symbol booleanSymb = compiler.createSymbol("boolean");
        BOOLEAN = new BooleanType(booleanSymb);
        envTypes.put(booleanSymb, new TypeDefinition(BOOLEAN, Location.BUILTIN));

        Symbol stringSymb = compiler.createSymbol("string");
        STRING = new StringType(stringSymb);
        // not added to envTypes, it's not visible for the user.

        Symbol objectSymb = compiler.createSymbol("Object");
        OBJECT = new ClassType(objectSymb, Location.BUILTIN, null);
        ClassDefinition objectDef = new ClassDefinition(OBJECT, Location.BUILTIN, null);
        try {
            Symbol equalsSymb = compiler.createSymbol("equals");
            Signature sig = new Signature();
            sig.add(OBJECT);
            MethodDefinition equalsDef = new MethodDefinition(
                new BooleanType(booleanSymb),
                Location.BUILTIN,
                sig, 
                0
            );
            objectDef.getMembers().declare(equalsSymb, equalsDef);
            objectDef.setNumberOfMethods(1);
        }catch(EnvironmentExp.DoubleDefException e){

        }

        envTypes.put(objectSymb, objectDef);
        System.out.println(objectDef.getNumberOfMethods());
        System.out.println(((ClassDefinition)envTypes.get(objectSymb)).getNumberOfMethods());
        System.out.println(OBJECT.getDefinition().getNumberOfMethods());
        System.out.println(((ClassDefinition)envTypes.get(OBJECT.getName())).getNumberOfMethods());


        
        Symbol nullSymb = compiler.createSymbol("null");
        NULL = new NullType(nullSymb);
        envTypes.put(nullSymb, new TypeDefinition(NULL, Location.BUILTIN));

    }

    private final Map<Symbol, TypeDefinition> envTypes;

    public final ClassType OBJECT;

    public TypeDefinition defOfType(Symbol s) {
        return envTypes.get(s);
    }

    public void declare(Symbol name, TypeDefinition def) throws EnvironmentExp.DoubleDefException {
        if (envTypes.containsKey(name)) {
            throw new EnvironmentExp.DoubleDefException();
        }
        envTypes.put(name, def);
    }

    public boolean assign_compatible(Type t1, Type t2) {
        if (t1.sameType(t2)) {
            return true;
        }

        if (t1.isFloat() && t2.isInt()) {
            return true;
        }

        if (!t1.isClass()) {
            return false;
        }
        
        if (t2.isNull()) {
            return true;
        }

        if (t2.isClass()) {
            return subtype((ClassType) t2, (ClassType) t1);
        }

        return false;
    }

    public boolean subtype(ClassType t1, ClassType t2) {
        if (t1.sameType(t2)) {
            return true;
        }

        ClassDefinition currentDef = t1.getDefinition();
        
        while (currentDef != null && currentDef.getSuperClass() != null) {
            Type parentType = currentDef.getSuperClass().getType();
            
            if (parentType.sameType(t2)) {
                return true;
            }
            
            if (parentType.isClass()) {
                currentDef = ((ClassType) parentType).getDefinition();
            } else {
                break;
            }
        }
        
        return false;
    }

    public boolean cast_compatible(Type sourceType, Type targetType) {
        if (sourceType.isVoid() || targetType.isVoid()) {
            return false;
        }
        if (sourceType.sameType(targetType)) {
            return true;
        }
        if ((sourceType.isInt() && targetType.isFloat()) || 
            (sourceType.isFloat() && targetType.isInt())) {
            return true;
        }
        if (sourceType.isClass() && targetType.isClass()) {
            if (subtype( (ClassType) sourceType, (ClassType) targetType)) {
                return true;
            }
            if (subtype((ClassType) targetType, (ClassType) sourceType)) {
                return true;
            }
            return false;
        }

        if (sourceType.isNull() && targetType.isClass()) {
            return true;
        }

        return false;
    }

    public final VoidType    VOID;
    public final IntType     INT;
    public final FloatType   FLOAT;
    public final StringType  STRING;
    public final BooleanType BOOLEAN;
    public final NullType NULL;
}
