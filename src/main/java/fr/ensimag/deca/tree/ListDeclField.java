package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;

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

    void codeGenListDeclField(DecacCompiler compiler) {
         // throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclField df : getList()) {
            df.codeGenDeclField(compiler);
        }
    }

    void codeGenListDeclFieldZero(DecacCompiler compiler) {
        // throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclField df : getList()) {
            df.codeGenDeclFieldZero(compiler);
        }
    }
}
