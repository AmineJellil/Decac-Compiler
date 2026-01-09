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
public class Equals extends AbstractOpExactCmp {

    public Equals(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "==";
    }    
    
        @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        Label lTrue = new Label("Vrai");
        Label lFaux = new Label("Faux");

        getLeftOperand().codeGenExpr(compiler, targetReg);
        GPRegister r = targetReg ;// tmp il faut changer
        getRightOperand().codeGenExpr(compiler, r);
        compiler.addInstruction(new CMP(r, targetReg));
        compiler.addInstruction(new BEQ(lTrue));

        compiler.addInstruction(new LOAD(0, targetReg));
        compiler.addInstruction(new BRA(lFaux));

        compiler.addLabel(lTrue);
        compiler.addInstruction(new LOAD(1, targetReg));

        compiler.addLabel(lFaux);
    }
}
