package fr.ensimag.deca.tree;
import fr.ensimag.deca.context.ClassDefinition;
import org.apache.log4j.Logger;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.RTS;
/**
 *
 * @author gl55
 * @date 01/01/2026
 */
public class ListDeclClass extends TreeList<AbstractDeclClass> {
    private static final Logger LOG = Logger.getLogger(ListDeclClass.class);
    
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclClass c : getList()) {
            c.decompile(s);
            s.println();
        }
    }
    /**
     * Pass 1 of [SyntaxeContextuelle]
     */
    void verifyListClass(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        // throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclClass c : getList()) {
            c.verifyClass(compiler);
        }
        LOG.debug("verify listClass: end");
    }
    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    public void verifyListClassMembers(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClassMembers start");
        //throw new UnsupportedOperationException("not yet implemented");
        for (AbstractDeclClass c : getList()) {
            c.verifyClassMembers(compiler);
        }
        LOG.debug("verify listClassMembers end");
    }
    
    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    public void verifyListClassBody(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClassBody start");
       //throw new UnsupportedOperationException("not yet implemented");
       for (AbstractDeclClass c : getList()) {
            c.verifyClassBody(compiler);
        }
        LOG.debug("verify listClassBody end");
    }

    public int getSize() {
        int size = 0;
        for (AbstractDeclClass dc: this.getList()) {
            size += 1;
        }
        return size;
    }

    public void codeGenVTable(DecacCompiler compiler) {
        compiler.addComment("Construction de la table des methodes de Object");
        GPRegister R0 = Register.getR(0);
        compiler.addInstruction(new LOAD(new NullOperand(), R0));
        compiler.addInstruction(new STORE(R0, new RegisterOffset(1, Register.GB)));
        compiler.environmentType.OBJECT.getDefinition().setOperand(new RegisterOffset(1, Register.GB));
        System.out.println(compiler.environmentType.OBJECT.getDefinition().getOperand());
        ((ClassDefinition)compiler.environmentType.defOfType(compiler.environmentType.OBJECT.getName())).setOperand(new RegisterOffset(1, Register.GB));
        System.out.println(((ClassDefinition)compiler.environmentType.defOfType(compiler.environmentType.OBJECT.getName())).getOperand());
        Label equalsLabel = new Label("code.Object.equals");
        compiler.addInstruction(new LOAD(new LabelOperand(equalsLabel), R0));
        compiler.addInstruction(new STORE(R0, new RegisterOffset( 2, Register.GB)));
        compiler.getPileGestion().incrementGb(2);
        for (AbstractDeclClass Class : getList()){
            Class.codeGenDeclClassVTable(compiler);
        }
    }

    public void codeGenListDeclClass(DecacCompiler compiler) {
        compiler.addComment("Code de Object.equals (builtin)");
        compiler.addLabel(new Label("code.Object.equals"));
        compiler.addInstruction(new LOAD(0, Register.R0));
        compiler.addInstruction(new RTS());
        for (AbstractDeclClass Class : getList()){
            Class.codeGenDeclClass(compiler);
        }
    }
}

