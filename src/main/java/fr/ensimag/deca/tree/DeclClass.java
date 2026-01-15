package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.Label;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl55
 * @date 01/01/2026
 */
public class DeclClass extends AbstractDeclClass {

    final private AbstractIdentifier currentClass;
    final private AbstractIdentifier parentClass;
    final private ListDeclField declFields;
    final private ListDeclMethod declMethods;

    public DeclClass(AbstractIdentifier currentClass, AbstractIdentifier parentClass, ListDeclField declFields,  ListDeclMethod declMethods
    ) {
        Validate.notNull(currentClass);
        // parentClass peut etre null, si null alors classe mere c'est Object
        Validate.notNull(declFields);
        Validate.notNull(declMethods);
        this.currentClass = currentClass;
        this.parentClass = parentClass;
        this.declFields = declFields;
        this.declMethods = declMethods;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class { ... A FAIRE ... }");
    }

    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("Not yet supported");
        currentClass.prettyPrint(s,prefix,false);
        parentClass.prettyPrint(s,prefix,false);
        declFields.prettyPrint(s,prefix,false);
        declMethods.prettyPrint(s,prefix,false);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("Not yet supported");
    }

    @Override
    protected void codeGenDeclClass(DecacCompiler compiler) {
        // throw new UnsupportedOperationException("Not yet supported");
        SymbolTable.Symbol className = this.currentClass.getName();
        int classNameLength = className.toString().length();
        compiler.addComment("--------------------------------------------------");
        int centerClassName = (50-classNameLength-7)/2;
        compiler.addComment(" ".repeat(centerClassName) + className + " ".repeat(centerClassName));
        compiler.addComment("--------------------------------------------------");
        compiler.addComment("-".repeat(50-classNameLength-30) + " Initialisation des champs de " + className);
        Label initClass = new Label("init." + className);
        compiler.addLabel(initClass);
        this.declFields.codeGenListDeclField(compiler);
        this.declMethods.codeGenListDeclMethod(compiler);
    }
}
