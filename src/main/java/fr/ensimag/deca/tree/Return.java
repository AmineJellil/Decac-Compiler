package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.instructions.BRA;
import org.apache.commons.lang.Validate;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;


/**
 * Return.
 *  
 * @author gl55
 * @date 13/01/2026
 */
public class Return extends AbstractInst {

    private AbstractExpr expression;

    public AbstractExpr getExpression() {
        return expression;
    }

    public Return(AbstractExpr expression) {
        Validate.notNull(expression);
        this.expression = expression;
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        
        if (returnType.isVoid()) {
            throw new ContextualError("Il est interdit d'avoir un return avec une valeur dans une methode de type void",
                    this.getLocation());
        }
        expression = expression.verifyRValue(compiler, localEnv, currentClass, returnType);
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("return ");
        getExpression().decompile(s);
        s.print(";");
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        //throw new UnsupportedOperationException("not yet implemented");
        expression.codeGenExpr(compiler, Register.R0);
        compiler.addInstruction(new BRA(compiler.getCurrentMethodEndLabel()));
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        expression.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expression.prettyPrint(s, prefix, true);
    }

}
