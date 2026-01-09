package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.DIV;

/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class Divide extends AbstractOpArith {
    public Divide(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "/";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        getLeftOperand().codeGenExpr(compiler, targetReg);
        GPRegister r = compiler.getRegistreGestion().getRegistre();

        getRightOperand().codeGenExpr(compiler, r);

        compiler.addInstruction(new DIV(r, targetReg));
        compiler.getRegistreGestion().freeRegistre(r);
    }
}
