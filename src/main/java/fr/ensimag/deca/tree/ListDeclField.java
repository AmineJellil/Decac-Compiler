package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

/**
 * List of class field declarations.
 *
 * @author gl55
 * @date 13/01/2026
 */
public class ListDeclField extends TreeList<AbstractDeclField> {

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("Not yet implemented");
         for (AbstractDeclField f : getList()) {
            f.decompile(s);
            s.println();
        }
    }

    /**
     * Commentaire a refaire
     * Implements non-terminal "list_decl_field" of [SyntaxeContextuelle] in pass
     * 2
     *
     * @param compiler contains the "env_types" attribute
     * @param currentClass corresponds to "class" attribute (null in the main
     * bloc).
     */
    void verifyListDeclField(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclField f : getList()) {
            f.verifyDeclField(compiler, currentClass);
        }

    }

    void verifyListDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclField f : getList()) {
            f.verifyDeclFieldBody(compiler, currentClass);
        }

    }

    void codeGenListDeclField(DecacCompiler compiler, AbstractIdentifier parentClass) {
         // throw new UnsupportedOperationException("not yet implemented");

        // initialisation par zero
        for (AbstractDeclField df : getList()) {
            df.codeGenDeclFieldZero(compiler);
        }

        if(!parentClass.getName().getName().equals("Object")) {
            DAddr addrObject = new RegisterOffset(-2, Register.LB);
            compiler.addInstruction(new LOAD(addrObject, Register.getR(1)));
            compiler.addInstruction(new PUSH(Register.getR(0)));
            Label parentInitLabel = parentClass.getClassDefinition().getInitClass();
            compiler.addInstruction(new BSR(new LabelOperand(parentInitLabel))); // appel a init.Super
            compiler.addInstruction(new SUBSP(1));
        }

        for (AbstractDeclField df : getList()) {
            df.codeGenDeclField(compiler);
        }
        compiler.addInstruction(new RTS());
    }

}
