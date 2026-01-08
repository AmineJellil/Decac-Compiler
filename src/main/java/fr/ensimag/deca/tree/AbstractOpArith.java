package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;

/**
 * Arithmetic binary operations (+, -, /, ...)
 * 
 * @author gl55
 * @date 01/01/2026
 */
public abstract class AbstractOpArith extends AbstractBinaryExpr {

    public AbstractOpArith(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        if (!(leftType.isInt() || leftType.isFloat()) || !(rightType.isInt() || rightType.isFloat())){
            throw new ContextualError("Opération arithmétique invalide: les opérandes doivent être de type int ou float (règle 3.33)", getLocation());
        }
        if (leftType.isInt() && rightType.isFloat()){
            ConvFloat conv = new ConvFloat(getLeftOperand());
            conv.verifyExpr(compiler, localEnv, currentClass);
            this.setLeftOperand(conv);
            this.setType(compiler.environmentType.FLOAT);
            return compiler.environmentType.FLOAT;
        }
        else if (leftType.isFloat() && rightType.isInt()){
            ConvFloat conv = new ConvFloat(getRightOperand());
            conv.verifyExpr(compiler, localEnv, currentClass);
            this.setRightOperand(conv);
            this.setType(compiler.environmentType.FLOAT);
            return compiler.environmentType.FLOAT;
        }
        //Dans les autres cas leftType et rightType sont les mêmes
        this.setType(leftType);
        return leftType;
    }
}
