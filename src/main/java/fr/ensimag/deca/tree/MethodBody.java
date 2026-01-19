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
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.deca.codegen.PileGestion;

/**
 * MethodBosy standard
 *  
 * @author gl55
 * @date 13/01/2026
 */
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
        Label endLabel = new Label("fin." + className.getName() + "." + methodNameSm.getName());
        compiler.setCurrentMethodEndLabel(endLabel);
        IMAProgram ancien = compiler.getProgram();
        IMAProgram tmp_prog = new IMAProgram();
        compiler.setProgram(tmp_prog);    

        PileGestion pg = compiler.getPileGestion();
        pg.init();
        compiler.getRegistreGestion().resetForMethod();

        int nbLocalvars = declVariables.size();

        if (nbLocalvars > 0) {
            compiler.addInstruction(new ADDSP(nbLocalvars));
        }
        declVariables.codeGenListDeclVar(compiler);

        insts.codeGenListInst(compiler);

        if (!isVoid && !compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new WSTR("Erreur : sortie de la methode " + className + "." + methodNameSm + " sans return"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }
        compiler.addLabel(endLabel);
        if (nbLocalvars > 0) {
            compiler.addInstruction(new SUBSP(nbLocalvars));
        }

        int nSaved = compiler.getRegistreGestion().getNbSavedUsed();
        for (int i = nSaved - 1; i >= 0; i--) {
            compiler.addInstruction(new POP(Register.getR(2 + i)));
        }
        compiler.addInstruction(new RTS());


        for (int i = nSaved - 1; i >= 0; i--) {
            tmp_prog.addFirst(new PUSH(Register.getR(2 + i)));
        }
        pg.add(nSaved);

        int d = pg.getMax()+nbLocalvars;
        if (!compiler.getCompilerOptions().getNoCheck()) {
            tmp_prog.addFirst(new BOV(new Label("pile_pleine")));
            tmp_prog.addFirst(new TSTO(d), "taille maximale de la pile");
        }
        
        compiler.setProgram(ancien);
        ancien.append(tmp_prog);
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