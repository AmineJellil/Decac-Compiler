package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.MUL;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BOV;

/**
 * @author gl55
 * @date 01/01/2026
 */
public class Multiply extends AbstractOpArith {
    public Multiply(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "*";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        getLeftOperand().codeGenExpr(compiler, targetReg);
        GPRegister r = compiler.getRegistreGestion().getRegistre();

        getRightOperand().codeGenExpr(compiler, r);

        if (r.getNumber() == targetReg.getNumber()) {
            compiler.addInstruction(new LOAD(targetReg, Register.getR(0)));
            compiler.getRegistreGestion().freeRegistre(r);
            compiler.addInstruction(new MUL(Register.getR(0), targetReg));
            
        } else {
            compiler.addInstruction(new MUL(r, targetReg));
            compiler.getRegistreGestion().freeRegistre(r);
        }
        if (!compiler.getCompilerOptions().getNoCheck()) {
            if (getType().isFloat()) {
                compiler.addInstruction(new BOV(new Label("overflow_error")));
            }
        }
    }

}
