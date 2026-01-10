package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BGE;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.Register;

/**
 * Operator "x >= y"
 * 
 * @author gl55
 * @date 01/01/2026
 */
public class GreaterOrEqual extends AbstractOpIneq {

    public GreaterOrEqual(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return ">=";
    }

        @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        Label lTrue = compiler.getLabelGestion().create("Vrai");
        Label lFin = compiler.getLabelGestion().create("Fin");

        getLeftOperand().codeGenExpr(compiler, targetReg);
        GPRegister r = compiler.getRegistreGestion().getRegistre();
        getRightOperand().codeGenExpr(compiler, r);

        if (r.getNumber() == targetReg.getNumber()) {
            compiler.addInstruction(new LOAD(targetReg, Register.getR(0)));
            
            compiler.getRegistreGestion().freeRegistre(r); 

            compiler.addInstruction(new CMP(Register.getR(0), targetReg));
            
        } else {
            compiler.addInstruction(new CMP(r, targetReg));
            
            compiler.getRegistreGestion().freeRegistre(r);
        }
        compiler.addInstruction(new BGE(lTrue)); 

        compiler.addInstruction(new LOAD(0, targetReg));
        compiler.addInstruction(new BRA(lFin));

        compiler.addLabel(lTrue);
        compiler.addInstruction(new LOAD(1, targetReg));

        compiler.addLabel(lFin);

    }
}
