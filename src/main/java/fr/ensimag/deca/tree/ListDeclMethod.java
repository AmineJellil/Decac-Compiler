package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.instructions.RTS;

/**
 * List of class method declarations.
 *
 * @author gl55
 * @date 13/01/2026
 */
public class ListDeclMethod extends TreeList<AbstractDeclMethod> {

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("Not yet implemented");
        for (AbstractDeclMethod m : getList()) {
            m.decompile(s);
            s.println();
        }
    }

    /**
     * Commentaire a refaire
     * Implements non-terminal "list_decl_method" of [SyntaxeContextuelle] in pass
     * 2
     *
     * @param compiler contains the "env_types" attribute
     * @param currentClass corresponds to "class" attribute (null in the main
     * bloc).
     */
    void verifyListDeclMethod(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclMethod m : getList()) {
            m.verifyDeclMethod(compiler, currentClass);
        }

    }

    void verifyListDeclMethodBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclMethod m : getList()) {
            m.verifyDeclMethodBody(compiler, currentClass);
        }

    }

    void codeGenListDeclMethod(DecacCompiler compiler, Symbol className) {
         // throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclMethod dm : getList()) {
            dm.codeGenDeclMethod(compiler,className);
        }
    }

}
