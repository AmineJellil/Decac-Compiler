package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.DIV;
import fr.ensimag.ima.pseudocode.instructions.QUO;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BOV;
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

        if (!compiler.getCompilerOptions().getNoCheck()) {
            if (getType().isInt()) {
                compiler.addInstruction(new CMP(0, r));
                compiler.addInstruction(new BEQ(new Label("division_zero")));
            }
        }
        if (r.getNumber() == targetReg.getNumber()) {
            compiler.addInstruction(new LOAD(targetReg, Register.getR(0)));
            
            compiler.getRegistreGestion().freeRegistre(r);

            if (getType().isInt()) {
                compiler.addInstruction(new QUO(Register.getR(0), targetReg));
            } else {
                compiler.addInstruction(new DIV(Register.getR(0), targetReg));
            }
            
        } else {
            if (getType().isInt()) {
                compiler.addInstruction(new QUO(r, targetReg));
            } else {
                compiler.addInstruction(new DIV(r, targetReg));
            }
            compiler.getRegistreGestion().freeRegistre(r);
        }
        if (!compiler.getCompilerOptions().getNoCheck()) {
            if (getType().isFloat()) {
                compiler.addInstruction(new BOV(new Label("overflow_error")));
            }
        }
    }
}
