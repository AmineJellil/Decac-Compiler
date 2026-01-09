package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.DAddr;
/**
 * Left-hand side value of an assignment.
 * 
 * @author gl55
 * @date 01/01/2026
 */
public abstract class AbstractLValue extends AbstractExpr {
    public abstract DAddr codeGenAddr(DecacCompiler compiler);
}
