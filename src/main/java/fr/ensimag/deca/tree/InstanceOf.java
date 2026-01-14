package fr.ensimag.deca.tree;

import java.io.PrintStream;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import org.apache.commons.lang.Validate;
/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class InstanceOf extends AbstractReadExpr {

    private AbstractExpr expression;
    private AbstractIdentifier typeIdentifier;

    public InstanceOf(AbstractExpr expression, AbstractIdentifier typeIdentifier) {
        Validate.notNull(expression);
        Validate.notNull(typeIdentifier);
        this.expression = expression;
        this.typeIdentifier = typeIdentifier;
    }
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type typeD = typeIdentifier.verifyType(compiler);
        Type typeG = expression.verifyExpr(compiler, localEnv, currentClass);
        if (!typeD.isClass()) {
            throw new ContextualError("L'operateur instanceof attend un type de classe a droite", 
                    typeIdentifier.getLocation());
        }

        if (!typeG.isClass() && !typeG.isNull()) {
             throw new ContextualError("L'operateur instanceof attend une expression de type classe (ou null) a gauche", 
                    expression.getLocation());
        }

        Type resType = compiler.environmentType.BOOLEAN;
        this.setType(resType);
        return resType;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        expression.decompile(s);
        s.print(" instanceof ");
        typeIdentifier.decompile(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        expression.iter(f);
        typeIdentifier.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expression.prettyPrint(s, prefix, false);
        typeIdentifier.prettyPrint(s, prefix, true);
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister targetReg) {
        throw new UnsupportedOperationException("not yet implemented");
    }

}
