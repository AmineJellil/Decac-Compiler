package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.instructions.LOAD;


/**
 * Null
 *  
 * @author gl55
 * @date 13/01/2026
 */
public class Null extends AbstractExpr {
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("Not supported yet.");
        Type type = compiler.environmentType.NULL;
        this.setType(type);
        return type;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("null");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    }

    @Override
    String prettyPrintNode() {
        return "null";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
        //throw new UnsupportedOperationException("not yet implemented");
        compiler.addInstruction(new LOAD(new NullOperand(), reg));
    }
}