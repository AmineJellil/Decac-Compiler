package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.FLOAT;
import fr.ensimag.ima.pseudocode.instructions.INT;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.WSTR;

/**
 * Cast
 *  
 * @author gl55
 * @date 13/01/2026
 */
public class Cast extends AbstractExpr {

    private AbstractIdentifier type;
    private AbstractExpr expr;

    public Cast(AbstractIdentifier type, AbstractExpr expr) {
        Validate.notNull(type);
        Validate.notNull(expr);
        this.type = type;
        this.expr = expr;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type targetType = this.type.verifyType(compiler);
        Type sourceType = this.expr.verifyExpr(compiler, localEnv, currentClass);
        if (targetType.isVoid()) {
            throw new ContextualError("Impossible de caster vers le type void",
                    this.getLocation());
        }
        if (!compiler.environmentType.cast_compatible(sourceType, targetType)) {
            throw new ContextualError("Cast incompatible de " + sourceType.getName() + " vers " + targetType.getName(),
                    this.getLocation());
        }
        this.setType(targetType);
        return targetType;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        type.decompile(s);
        s.print(") (");
        expr.decompile(s);
        s.print(")");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
        expr.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        expr.prettyPrint(s, prefix, true);
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
    //throw new UnsupportedOperationException("not yet implemented");
    expr.codeGenExpr(compiler, reg);
    Type exprType = expr.getType();
    Type t = type.getType();
    if (exprType.sameType(t) || (t.isClass() && exprType.isClass() && compiler.environmentType.assign_compatible(t, exprType))) {
        return;
    }
    else if (exprType.isInt() && t.isFloat()) {
        compiler.addInstruction(new FLOAT(reg, reg));
    }
    else if (exprType.isFloat() && t.isInt()) {
        compiler.addInstruction(new INT(reg, reg));
    }
    else if (exprType.isClass() && t.isClass()) {
        Label loop_label =compiler.getLabelGestion().create("loop_label");
        Label error_label =compiler.getLabelGestion().create("error_label");
        Label end_label =compiler.getLabelGestion().create("end_label");
        compiler.addInstruction(new CMP(new NullOperand(), reg));
        compiler.addInstruction(new BEQ(end_label));
        compiler.addInstruction(new LEA(type.getClassDefinition().getOperand(), Register.R0));
        compiler.addInstruction(new LOAD(new RegisterOffset(0, reg), Register.R1));
        compiler.addLabel(loop_label);
        compiler.addInstruction(new CMP(Register.R0, Register.R1));
        compiler.addInstruction(new BEQ(end_label));
        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.R1), Register.R1));
        compiler.addInstruction(new CMP(new NullOperand(), Register.R1));
        compiler.addInstruction(new BEQ(error_label));
        compiler.addInstruction(new BRA(loop_label));
        compiler.addLabel(error_label);
        if(!compiler.getCompilerOptions().getNoCheck()){
            compiler.addInstruction(new WSTR("ERREUR: Cast invalide"));
            compiler.addInstruction(new ERROR());
        }   
        compiler.addLabel(end_label);
    }
}
}