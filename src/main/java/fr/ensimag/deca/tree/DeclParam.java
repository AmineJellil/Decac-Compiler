package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import org.apache.commons.lang.Validate;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ParamDefinition;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.Register;


import java.io.PrintStream;

/**
 * @author gl55
 * @date 13/01/2026
 */
public class DeclParam extends AbstractDeclParam {

    final private AbstractIdentifier type;
    final private AbstractIdentifier pName;

    public DeclParam(AbstractIdentifier type, AbstractIdentifier pName) {
        Validate.notNull(type);
        Validate.notNull(pName);
        this.type = type;
        this.pName = pName;
    }

    @Override
    protected void verifyDeclParamBody(DecacCompiler compiler,EnvironmentExp localEnv)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type t = this.type.getType();
        ParamDefinition paramDef = new ParamDefinition(t, this.getLocation());
        try {
            localEnv.declare(pName.getName(), paramDef);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Le parametre " + pName.getName() + " est deja defini",
                    this.getLocation());
        }
        pName.setDefinition(paramDef);
        pName.setType(t);
    }

    @Override
    protected Type verifyDeclParam(DecacCompiler compiler)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type t = this.type.verifyType(compiler);

        if (t.isVoid()) {
            throw new ContextualError("Un parametre ne peut pas etre de type void", this.type.getLocation());
        }

        this.type.setType(t);

        return t;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.decompile(s);
        s.print(" ");
        pName.decompile(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.iter(f);
        pName.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.prettyPrint(s, prefix, false);
        pName.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclParam(DecacCompiler compiler, int index) {
        RegisterOffset operand = new RegisterOffset(-2 - index, Register.LB);
        
        this.pName.getExpDefinition().setOperand(operand);
    }
}
