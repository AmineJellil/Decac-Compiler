package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;


/**
 * This
 *  
 * @author gl55
 * @date 13/01/2026
 */
public class This extends AbstractExpr {
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {

        if (currentClass == null) {
            throw new ContextualError("'this' ne peut pas etre utilise dans le programme principal (Main)",
                    this.getLocation());
        }

        Type t = currentClass.getType();
        
        this.setType(t);
        return t;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("this");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
        //throw new UnsupportedOperationException("not yet implemented");
        RegisterOffset op = new RegisterOffset(-2, Register.LB);
        compiler.addInstruction(new LOAD(op, reg), "chargement de l'adresse de l'objet this");
    }
}