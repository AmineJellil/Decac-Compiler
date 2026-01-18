package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.HALT;
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;

/**
 * Deca complete program (class definition plus main block)
 *
 * @author gl55
 * @date 01/01/2026
 */
public class Program extends AbstractProgram {
    private static final Logger LOG = Logger.getLogger(Program.class);
    
    public Program(ListDeclClass classes, AbstractMain main) {
        Validate.notNull(classes);
        Validate.notNull(main);
        this.classes = classes;
        this.main = main;
    }
    public ListDeclClass getClasses() {
        return classes;
    }
    public AbstractMain getMain() {
        return main;
    }
    private ListDeclClass classes;
    private AbstractMain main;

    @Override
    public void verifyProgram(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify program: start");
        // throw new UnsupportedOperationException("not yet implemented");
        LOG.debug("verify program: passe 1 start");
        this.classes.verifyListClass(compiler);
        LOG.debug("verify program: passe 1 end");
        LOG.debug("verify program: passe 2 start");
        this.classes.verifyListClassMembers(compiler);
        LOG.debug("verify program: passe 2 end");
        LOG.debug("verify program: passe 3 start");
        this.classes.verifyListClassBody(compiler);
        
        LOG.debug("verify program: passe 3 end");
        //this.classes.verifyListClass(compiler); a faire pour les classes
        this.main.verifyMain(compiler);
        LOG.debug("verify program: end");
    }

    @Override
    public void codeGenProgram(DecacCompiler compiler) {
        // A FAIRE: compléter ce squelette très rudimentaire de code
        //AJoute debut de prpgram principal TSTO #d1 ; taille maximale de la pile BOV pile_pleine ADDSP #d2 ; variables globales
        compiler.getPileGestion().incrementGb(main.getNbVariables());
        // en plus des variables globales ajout des classes
        
        compiler.addComment("Construction des tables des methodes");
        classes.codeGenVTable(compiler);
        int d2 = compiler.getPileGestion().getGb() - 1;
        compiler.addComment("Code du programme principal");
        main.codeGenMain(compiler);
        compiler.addInstruction(new HALT());
        compiler.addComment("Code des classes");
        classes.codeGenListDeclClass(compiler);

        int d1 = compiler.getPileGestion().getMax() + d2;

        compiler.addFirst(new ADDSP(d2), "variables globales");
        if (!compiler.getCompilerOptions().getNoCheck()){
            compiler.addFirst(new BOV(new Label("pile_pleine")));
        }
        compiler.addFirst(new TSTO(d1), "taille maximale de la pile");
        compiler.addFirstComment("Debut du programme principal");

        compiler.addComment("end main program");
        
        compiler.addComment("Messages d'erreurs");
        if (!compiler.getCompilerOptions().getNoCheck()) {
            Label tasPlein = new Label("tas_plein");
            compiler.addLabel(tasPlein);
            compiler.addInstruction(new WSTR("Erreur : allocation impossible, tas plein"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
            Label pilePleine = new Label("pile_pleine");
            compiler.addLabel(pilePleine);
            compiler.addInstruction(new WSTR("Erreur : pile pleine"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
            Label divZero = new Label("division_zero");
            compiler.addLabel(divZero);
            compiler.addInstruction(new WSTR("Erreur : division zero"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
            Label overflow = new Label("overflow_error");
            compiler.addLabel(overflow);
            compiler.addInstruction(new WSTR("Erreur : débordement arithmétique sur les flottants"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
            Label deref_null = new Label("deref_null");
            compiler.addLabel(deref_null);
            compiler.addInstruction(new WSTR("Erreur : dereferencement de null"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }
        Label io_error = new Label("io_error");
        compiler.addLabel(io_error);
        compiler.addInstruction(new WSTR("Erreur : lecture (valeur entrée pas dans le type attendu)"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());


    }


    @Override
    public void decompile(IndentPrintStream s) {
        getClasses().decompile(s);
        getMain().decompile(s);
    }
    
    @Override
    protected void iterChildren(TreeFunction f) {
        classes.iter(f);
        main.iter(f);
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        classes.prettyPrint(s, prefix, false);
        main.prettyPrint(s, prefix, true);
    }
}
