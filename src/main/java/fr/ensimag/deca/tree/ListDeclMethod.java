package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

/**
 * List of class method declarations.
 *
 * @author gl55
 * @date 13/01/2026
 */
public class ListDeclMethod extends TreeList<AbstractDeclMethod> {

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    /**
     * Commentaire a refaire
     * Implements non-terminal "list_decl_method" of [SyntaxeContextuelle] in pass
     * 2
     *
     * @param compiler contains the "env_types" attribute
     * @param localEnv
     * attribute in precondition, its "current" dictionary corresponds to the
     * @param currentClass corresponds to "class" attribute (null in the main
     * bloc).
     */
    void verifyListDeclMethod(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
         throw new UnsupportedOperationException("not yet implemented");

    }

    void codeGenListDeclMethod(DecacCompiler compiler) {
         throw new UnsupportedOperationException("not yet implemented");
    }

}
