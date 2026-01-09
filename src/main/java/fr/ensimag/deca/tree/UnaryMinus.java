package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.OPP;

/**
 * @author gl55
 * @date 01/01/2026
 */
public class UnaryMinus extends AbstractUnaryExpr {

    public UnaryMinus(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type opType = getOperand().verifyExpr(compiler, localEnv, currentClass);
        if (!opType.isInt() && !opType.isFloat()){
            throw new ContextualError("Opération unaire invalide: l'opérande doit être de type int ou float (règle 3.37)", getLocation());
        }
        this.setType(opType);
        return opType;
    }


    @Override
    protected String getOperatorName() {
        return "-";
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        getOperand().codeGenExpr(compiler, targetReg);

        compiler.addInstruction(new OPP(targetReg, targetReg));
    }

}
