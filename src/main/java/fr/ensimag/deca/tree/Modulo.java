package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.REM;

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

        compiler.addInstruction(new REM(r, targetReg));
        compiler.getRegistreGestion().freeRegistre(r);
    }

}
