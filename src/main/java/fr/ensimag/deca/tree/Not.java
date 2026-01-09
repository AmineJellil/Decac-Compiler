package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class Not extends AbstractUnaryExpr {

    public Not(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }


    @Override
    protected String getOperatorName() {
        return "!";
    }

        @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        Label lTrue = new Label("Vrai");
        Label lFaux = new Label("Faux");

        getOperand().codeGenExpr(compiler, targetReg);
        compiler.addInstruction(new CMP(0, targetReg));
        compiler.addInstruction(new BEQ(lTrue));

        compiler.addInstruction(new LOAD(0, targetReg));
        compiler.addInstruction(new BRA(lFaux));

        compiler.addLabel(lTrue);
        compiler.addInstruction(new LOAD(1, targetReg));

        compiler.addLabel(lFaux);
    }
}
