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
