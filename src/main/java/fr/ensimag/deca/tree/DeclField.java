package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

/**
 * @author gl55
 * @date 13/01/2026
 */
public class DeclField extends AbstractDeclField {

    final private AbstractIdentifier type;
    final private AbstractIdentifier fieldName;
    final private AbstractInitialization initialization;
    final private Visibility visibility;

    public DeclField(AbstractIdentifier type, AbstractIdentifier fieldName, AbstractInitialization initialization, Visibility visibility) {
        Validate.notNull(type);
        Validate.notNull(fieldName);
        Validate.notNull(initialization);
        Validate.notNull(visibility);
        this.type = type;
        this.fieldName = fieldName;
        this.initialization = initialization;
        this.visibility = visibility;
    }

    @Override
    protected void verifyDeclField(DecacCompiler compiler,
                                   EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
         throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    public void decompile(IndentPrintStream s) {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        throw new UnsupportedOperationException("not yet implemented");
//        type.iter(f);
//        varName.iter(f);
//        initialization.iter(f);
    }

    @Override
    protected String prettyPrintNode() {
        return " [visibility=" + visibility + "] " + super.prettyPrintNode();
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.prettyPrint(s, prefix, false);
//        s.print("Protected");
        fieldName.prettyPrint(s, prefix, false);
//        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclField(DecacCompiler compiler) {
        // throw new UnsupportedOperationException("not yet implemented");
        FieldDefinition fieldDefinition = fieldName.getFieldDefinition();
        int index = fieldDefinition.getIndex();
        DAddr addrObject = new RegisterOffset(-2, Register.LB);
        DAddr addr = new RegisterOffset(index, Register.getR(0));
        compiler.addInstruction(new LOAD(addrObject, Register.getR(0)));
        fieldName.getFieldDefinition().setOperand(addr);

        if(initialization.isInitialization()){
            GPRegister r = compiler.getRegistreGestion().getRegistre();

            initialization.codeGenInitialization(compiler, r);
            compiler.addInstruction(new STORE(r, addr));

            compiler.getRegistreGestion().freeRegistre(r);
        } else {
            GPRegister r = Register.getR(0);
            compiler.addInstruction(new LOAD(0, r));
            compiler.addInstruction(new STORE(r, addr));
        }

    }
}
