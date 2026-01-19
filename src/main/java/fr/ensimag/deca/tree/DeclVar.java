package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * @author gl55
 * @date 01/01/2026
 */
public class DeclVar extends AbstractDeclVar {

    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;

    public DeclVar(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
    }

    @Override
    protected void verifyDeclVar(DecacCompiler compiler,
                                 EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {

        type.verifyType(compiler);

        if (type.getType().isVoid()) {
            throw new ContextualError("Une variable ne peut pas être de type void (règle 3.17)", getLocation());
        }
        String name = varName.getName().getName();
        VariableDefinition varDef = new VariableDefinition(type.getType(), varName.getLocation());
        try {
            localEnv.declare(varName.getName(), varDef);
            this.varName.setDefinition(varDef);
        } catch (DoubleDefException d) {
            throw new ContextualError("Erreur contectuelle : variable " + name + " déjà déclarée.", getLocation());
        }
        initialization.verifyInitialization(compiler, type.getType(), localEnv, currentClass);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        initialization.decompile(s);
        s.print(";");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclVar(DecacCompiler compiler, int gb) {
        DAddr addr;
        if (compiler.getCurrentMethodEndLabel() != null) {
            addr = new RegisterOffset(gb, Register.LB);
        } else {
            addr = new RegisterOffset(gb, Register.GB);
        }

        varName.getExpDefinition().setOperand(addr);

        if(initialization.isInitialization()){
            GPRegister r = compiler.getRegistreGestion().getRegistre();

            initialization.codeGenInitialization(compiler, r);
            compiler.addInstruction(new STORE(r, addr));

            compiler.getRegistreGestion().freeRegistre(r);
        }
    }
}
