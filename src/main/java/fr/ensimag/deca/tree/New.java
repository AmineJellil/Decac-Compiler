package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.NEW;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.STORE;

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
        //throw new UnsupportedOperationException("not yet implemented");
        Type t = this.Class.verifyType(compiler);
        if (!t.isClass()) {
            throw new ContextualError("L'operateur 'new' ne peut etre utilise qu'avec une classe. Type trouve: " + t.getName(),
                    Class.getLocation());
        }
        this.setType(t);
        return t;
    }



    @Override
    protected void iterChildren(TreeFunction f) {
        Class.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        Class.prettyPrint(s, prefix, true);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        s.print("new ");
        Class.decompile(s);
        s.print("()");
    }

    @Override
    String prettyPrintNode() {
        return "New";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
        int taille = 1 + Class.getClassDefinition().getNumberOfFields(); // A FAIRE : a revoire
        compiler.addInstruction(new NEW(taille, reg));
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new BOV(new Label("tas_plein")));
        }
        GPRegister R0 = Register.getR(0);
        DAddr addr = this.Class.getClassDefinition().getOperand();
        compiler.addInstruction(new LEA(addr, R0));
        DAddr addrInstance = new RegisterOffset(0, reg);
        compiler.addInstruction(new STORE(R0, addrInstance));
        compiler.addInstruction(new PUSH(reg));
        compiler.addInstruction(new BSR(new Label("init." + this.Class.getName())));
        compiler.addInstruction(new POP(reg)); // peut etre aussi ce POP
        // le store se fait dans le assign ou dans initialization
    }

}
