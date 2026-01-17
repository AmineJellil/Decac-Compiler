package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * Class Field declaration
 *
 * @author gl55
 * @date 13/01/2026
 */
public abstract class AbstractDeclField extends Tree {
    
    /**
     * Implements non-terminal "decl_field" of [SyntaxeContextuelle] in pass 2
     * @param compiler contains "env_types" attribute
     * @param localEnv 
     *   in precondition, its "current" dictionary corresponds to
     *      the "env_exp" attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */    
    protected abstract void verifyDeclField(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError;
    
    protected abstract void codeGenDeclField(DecacCompiler compiler);

    protected abstract void codeGenDeclFieldZero(DecacCompiler compiler);

    protected abstract void verifyDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError;
}
