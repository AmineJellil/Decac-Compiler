package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import java.io.PrintStream;

/**
 * Class MethodBody
 *
 * @author gl55
 * @date 13/01/2026
 */
public abstract class AbstractMethodBody extends Tree {

    protected abstract void verifyBody(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType) throws ContextualError;

    protected abstract void codeGenMethodBody(DecacCompiler compiler,Symbol className, Symbol methodNameSm, boolean isVoid);
}