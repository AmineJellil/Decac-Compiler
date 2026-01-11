package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.REM;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BOV;

/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type leftType = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        if (!leftType.isInt() || !rightType.isInt()){
            throw new ContextualError("Opération arithmétique invalide: les deux opérandes doivent être de type int (règle 3.33)", getLocation());
        }
        this.setType(compiler.environmentType.INT);
        return compiler.environmentType.INT;
    }


    @Override
    protected String getOperatorName() {
        return "%";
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
            compiler.addInstruction(new REM(Register.getR(0), targetReg));
            
        } else {
            compiler.addInstruction(new REM(r, targetReg));
            compiler.getRegistreGestion().freeRegistre(r);
        }
        if (!compiler.getCompilerOptions().getNoCheck()) {
            if (getType().isFloat()) {
                compiler.addInstruction(new BOV(new Label("overflow_error")));
            }
        }
    }

}
