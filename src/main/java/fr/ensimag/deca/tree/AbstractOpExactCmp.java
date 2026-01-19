package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;

/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public abstract class AbstractOpExactCmp extends AbstractOpCmp {

    public AbstractOpExactCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        if (!(leftType.isInt() || leftType.isFloat() || leftType.isBoolean() || leftType.isClassOrNull())
                || !(rightType.isInt() || rightType.isFloat() || rightType.isBoolean() || rightType.isClassOrNull())){
            throw new ContextualError("Comparaison invalide 1/3 : types incompatibles " +leftType+ " et " +rightType+  " (règle 3.33)", getLocation());
        }
        else if (((leftType.isBoolean() && !(rightType.isBoolean()) || (rightType.isBoolean() && !(leftType.isBoolean()))) && !(leftType.isClassOrNull() || rightType.isClassOrNull()))){
            throw new ContextualError("Comparaison invalide 2/3 : types incompatibles " +leftType+ " et " +rightType+  " (règle 3.33)", getLocation());
        }
        if (leftType.isInt() && rightType.isFloat()){
            ConvFloat conv = new ConvFloat(getLeftOperand());
            conv.verifyExpr(compiler, localEnv, currentClass);
            this.setLeftOperand(conv);
        }
        else if (leftType.isFloat() && rightType.isInt()){
            ConvFloat conv = new ConvFloat(getRightOperand());
            conv.verifyExpr(compiler, localEnv, currentClass);
            this.setRightOperand(conv);
        }
        //Dans les autres cas leftType et rightType sont les mêmes
        this.setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN;
    }


}
