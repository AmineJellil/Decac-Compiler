package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

/**
 * Deca New
 *
 * @author gl55
 * @date 14/01/2026
 */
public class New extends AbstractExpr {

    final private AbstractIdentifier Class;

    public New(AbstractIdentifier Class) {
        Validate.notNull(Class);
        this.Class = Class;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }


    private Definition definition;


    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    String prettyPrintNode() {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
        int taille = 2; // A FAIRE : a revoire
        GPRegister register = compiler.getRegistreGestion().getRegistre();
        compiler.addInstruction(new NEW(taille, register));
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new BOV(new Label("tas_plein")));
        }
        GPRegister R0 = Register.getR(0);
        DAddr addr = this.Class.getClassDefinition().getOperand();
        compiler.addInstruction(new LEA(addr, R0));
        DAddr addrInstance = new RegisterOffset(0, register);
        compiler.addInstruction(new STORE(R0, addrInstance));
        compiler.addInstruction(new PUSH(register));
        compiler.addInstruction(new BSR(new Label("init." + this.Class.getName())));
        compiler.addInstruction(new POP(register)); // peut etre aussi ce POP
        // le store ce fait dans le assign ou dans initialization
    }

}
