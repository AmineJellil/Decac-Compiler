package fr.ensimag.deca.tree;
import org.apache.commons.lang.Validate;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.context.EnvironmentType;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl55
 * @date 01/01/2026
 */
public class DeclClass extends AbstractDeclClass {
    final private AbstractIdentifier className;
    final private AbstractIdentifier superClass;
    final private ListDeclField fields;
    final private ListDeclMethod methods;

    public DeclClass(AbstractIdentifier className, AbstractIdentifier superClass, ListDeclField fields, ListDeclMethod methods) {
        Validate.notNull(className);
        Validate.notNull(superClass);
        Validate.notNull(fields);
        Validate.notNull(methods);
        this.className = className;
        this.superClass = superClass;
        this.fields = fields;
        this.methods = methods;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //s.print("class { ... A FAIRE ... }");
        s.print("class ");
        className.decompile(s);
        s.print(" extends ");
        superClass.decompile(s);
        s.print(" {");
        s.println();
        s.indent();
        fields.decompile(s);
        methods.decompile(s);
        s.unindent();
        s.print("}");
    }

    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        TypeDefinition superDef = compiler.environmentType.defOfType(superClass.getName());

        if (superDef == null) {
            throw new ContextualError("Erreur contextuele : La super classe " + superClass.getName() + " n'existe pas.", superClass.getLocation());
        }

        if (!superDef.isClass()) {
            throw new ContextualError("Erreur contextuele : La super classe " + superClass.getName() + " n'est pas une classe.",
                    superClass.getLocation());
        }

        ClassDefinition superClassDef = (ClassDefinition) superDef;
        superClass.setDefinition(superClassDef);

        ClassType n_Type = new ClassType(className.getName(), this.getLocation(), superClassDef);

        ClassDefinition n_Def = new ClassDefinition(n_Type, this.getLocation(), superClassDef);

        try {
            compiler.environmentType.declare(className.getName(), n_Def);
            
            className.setDefinition(n_Def);
            className.setType(n_Type);
            
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Erreur contextuele : La classe " + className.getName() + " est deja definie.", className.getLocation());
        }

    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        ClassDefinition classDef = this.className.getClassDefinition();
        ClassDefinition superclassDef = this.superClass.getClassDefinition();

        classDef.getMembers().setParent(superclassDef.getMembers());
        classDef.setNumberOfFields(superclassDef.getNumberOfFields());
        classDef.setNumberOfMethods(superclassDef.getNumberOfMethods());

        this.fields.verifyListDeclField(compiler, classDef);
        this.methods.verifyListDeclMethod(compiler, classDef);
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");

        ClassDefinition classDef = this.className.getClassDefinition();
        this.fields.verifyListDeclFieldBody(compiler, classDef);
        this.methods.verifyListDeclMethodBody(compiler, classDef);
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("Not yet supported");
        className.prettyPrint(s, prefix, false);
        superClass.prettyPrint(s, prefix, false);
        fields.prettyPrint(s, prefix, false);
        methods.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("Not yet supported");
        className.iter(f);
        superClass.iter(f);
        fields.iter(f);
        methods.iter(f);
    }

}
