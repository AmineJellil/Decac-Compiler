package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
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
public class And extends AbstractOpBool {

    public And(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "&&";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        Label lTrue = new Label("Vrai");
        Label lFaux = new Label("Faux");

        getLeftOperand().codeGenExpr(compiler, targetReg);
        compiler.addInstruction(new CMP(0, targetReg));
        compiler.addInstruction(new BEQ(lFaux));

        getRightOperand().codeGenExpr(compiler, targetReg);

        compiler.addInstruction(new CMP(0, targetReg));
        compiler.addInstruction(new BEQ(lFaux));

        compiler.addInstruction(new LOAD(1, targetReg));
        compiler.addInstruction(new BRA(lTrue));

        compiler.addLabel(lFaux);
        compiler.addInstruction(new LOAD(0, targetReg));

        compiler.addLabel(lTrue);
    }


}
