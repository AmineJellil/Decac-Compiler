package fr.ensimag.deca.tree;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.InlinePortion;

/**
 * MethodBody en assembleur
 *  
 * @author gl55
 * @date 13/01/2026
 */
public class MethodAsmBody extends AbstractMethodBody {

    private StringLiteral asmCode;

    public MethodAsmBody(StringLiteral asmCode) {
        Validate.notNull(asmCode);
        this.asmCode = asmCode;
    }

    @Override
    protected void verifyBody(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType) throws ContextualError {
        asmCode.verifyExpr(compiler, localEnv, currentClass);
    }

    @Override
    protected  void codeGenMethodBody(DecacCompiler compiler,Symbol className, Symbol methodNameSm, boolean isVoid) {
        //throw new UnsupportedOperationException("not yet implemented");
        String asm = asmCode.getValue(); 
        compiler.add(new InlinePortion(asm));
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("asm(");
        asmCode.decompile(s);
        s.print(");");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        asmCode.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        asmCode.prettyPrint(s, prefix, true);
    }
}