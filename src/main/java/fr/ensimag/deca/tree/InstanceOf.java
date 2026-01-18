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
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BNE;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.LEA;

/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class InstanceOf extends AbstractExpr {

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
        //throw new UnsupportedOperationException("not yet implemented");
        expression.codeGenExpr(compiler, targetReg);
        Label L_loop = compiler.getLabelGestion().create("loop_instanceOf");
        Label L_vrai = compiler.getLabelGestion().create("vrai_instanceOf");
        Label L_end = compiler.getLabelGestion().create("end_instanceOf");
        Label L_faux= compiler.getLabelGestion().create("faux_instanceOf");

        compiler.addInstruction(new CMP(new NullOperand(), targetReg));
        compiler.addInstruction(new BEQ(L_end));

        GPRegister r = compiler.getRegistreGestion().getRegistre();

        compiler.addInstruction(new LOAD(new RegisterOffset(0, targetReg), r));
        ClassDefinition targetClassDef = (ClassDefinition) compiler.environmentType.defOfType(typeIdentifier.getName());
        DAddr targetClassAddr = targetClassDef.getOperand();

        compiler.addLabel(L_loop);
        compiler.addInstruction(new LEA(targetClassAddr, Register.R0));
        compiler.addInstruction(new CMP(Register.R0, r));
        compiler.addInstruction(new BEQ(L_vrai));
        compiler.addInstruction(new LOAD(new RegisterOffset(0, r), r));
        compiler.addInstruction(new CMP(new NullOperand(), r));

        compiler.addInstruction(new BNE(L_loop));

        compiler.addInstruction(new LOAD(0, targetReg));
        compiler.addInstruction(new BRA(L_end));

        compiler.addLabel(L_vrai);
        compiler.addInstruction(new LOAD(1, targetReg));

        compiler.addLabel(L_end);
        
        compiler.getRegistreGestion().freeRegistre(r);
    }

}
