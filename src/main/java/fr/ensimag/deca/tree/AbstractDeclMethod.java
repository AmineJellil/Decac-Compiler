package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.SymbolTable.Symbol;

/**
 * Variable declaration
 *
 * @author gl55
 * @date 01/01/2026
 */
public abstract class AbstractDeclMethod extends Tree {
    
    /**
     * Implements non-terminal "decl_method" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param localEnv 
     *   its "parentEnvironment" corresponds to the "env_exp_sup" attribute
     *   in precondition, its "current" dictionary corresponds to 
     *      the "env_exp" attribute
     *   in postcondition, its "current" dictionary corresponds to 
     *      the synthetized attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */

    public abstract AbstractIdentifier getName();
    protected abstract void verifyDeclMethod(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError;
    
    protected abstract void codeGenDeclMethod(DecacCompiler compiler, Symbol className);

    protected abstract void verifyDeclMethodBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError ;
}
