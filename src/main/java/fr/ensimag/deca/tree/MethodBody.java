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
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.ima.pseudocode.InlinePortion;

public class MethodBody extends AbstractMethodBody {

    final private ListDeclVar declVariables;
    final private ListInst insts;

    public MethodBody(ListDeclVar declVariables, ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }
    @Override
    protected void verifyBody(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType) throws ContextualError {
        this.declVariables.verifyListDeclVariable(compiler, localEnv, currentClass);
        this.insts.verifyListInst(compiler, localEnv, currentClass, returnType);
    }

    @Override
    protected void codeGenMethodBody(DecacCompiler compiler,Symbol className, Symbol methodNameSm, boolean isVoid) {
        // throw new UnsupportedOperationException("not yet implemented");
        int nbLocalvars = declVariables.size();
        int stackSize = nbLocalvars + 10; //tmp
        compiler.addInstruction(new TSTO(stackSize));
        compiler.addInstruction(new BOV(new Label("pile_pleine")));
        compiler.addInstruction(new PUSH(Register.LB));
        //compiler.addInstruction(new LOAD(Register.SP, (GPRegister) Register.LB));
        compiler.add(new InlinePortion("	LOAD SP, LB"));

        if (nbLocalvars > 0) {
            compiler.addInstruction(new ADDSP(nbLocalvars));
        }
        declVariables.codeGenListDeclVar(compiler);

        insts.codeGenListInst(compiler);

        if (!isVoid) {
            compiler.addInstruction(new WSTR("Erreur : sortie de la methode " + className + "." + methodNameSm + " sans return"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }
        Label endLabel = new Label("fin." + className + "." + methodNameSm);
        compiler.addLabel(endLabel);
        if (nbLocalvars > 0) {
            compiler.addInstruction(new SUBSP(nbLocalvars));
        }
        //compiler.addInstruction(new POP((GPRegister) Register.LB));
        compiler.add(new InlinePortion("	POP LB"));
        compiler.addInstruction(new RTS());
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.print("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }
}