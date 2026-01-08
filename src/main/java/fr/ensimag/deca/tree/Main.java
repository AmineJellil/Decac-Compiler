package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * @author gl55
 * @date 01/01/2026
 */
public class Main extends AbstractMain {
    private static final Logger LOG = Logger.getLogger(Main.class);
    
    private ListDeclVar declVariables;
    private ListInst insts;
    public Main(ListDeclVar declVariables,
            ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }

    @Override
    protected void verifyMain(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify Main: start");
        EnvironmentExp localEnv = new EnvironmentExp(null);
        ClassDefinition localClass = null;
        // this.declVariables.verifyListDeclVariable(compiler);
        try {
            this.insts.verifyListInst(compiler, localEnv, localClass, compiler.environmentType.VOID);
        } catch (ContextualError ex) {
            LOG.fatal("verify Main: context error", ex);
        }
        // A FAIRE: Appeler méthodes "verify*" de ListDeclVarSet et ListInst.
        declVariables.verifyListDeclVarSet(compiler, localEnv, null);
        insts.verifyListInst(compiler, localEnv, null, compiler.environmentType.VOID);
        try {
            this.declVariables.verifyListDeclVariable(compiler, localEnv, localClass);
        } catch (ContextualError ex) {
            LOG.fatal("verify Main: context error", ex);
        }
        // Vous avez le droit de changer le profil fourni pour ces méthodes
        // (mais ce n'est à priori pas nécessaire).
        LOG.debug("verify Main: end");
        // throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected void codeGenMain(DecacCompiler compiler) {
        compiler.addComment("Variables declarations:");
        
        // A FAIRE: traiter les déclarations de variables.
        for( AbstractDeclVar dv : declVariables.getList()){
            dv.codeGenDeclVar(compiler);
        }
        declVariables.codeGenListDeclVar(compiler);
        compiler.addComment("Beginning of main instructions:");
        insts.codeGenListInst(compiler);
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.println("}");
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

    public int getNbVariables() {
        return declVariables.size();
    }
}
