package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;

/**
 * Class Field declaration
 *
 * @author gl55
 * @date 13/01/2026
 */
public abstract class AbstractDeclParam extends Tree {
    
    /**
     * Implements non-terminal "decl_param" of [SyntaxeContextuelle] in pass 2
     * @param compiler contains "env_types" attribute
     */    
    protected abstract Type verifyDeclParam(DecacCompiler compiler)
            throws ContextualError;
    
    protected abstract void codeGenDeclParam(DecacCompiler compiler, int index);

    protected abstract void verifyDeclParamBody(DecacCompiler compiler,EnvironmentExp localEnv) throws ContextualError;
}
