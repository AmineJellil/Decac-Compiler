package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;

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
    protected void verifyDeclField(DecacCompiler compiler, ClassDefinition currentClass)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type fieldType = this.type.verifyType(compiler);

        if (fieldType.isVoid()) {
            throw new ContextualError("Un attribut ne peut pas etre de type void", this.type.getLocation());
        }

        EnvironmentExp members = currentClass.getMembers();
        EnvironmentExp superMembers = currentClass.getSuperClass().getMembers();

        if (superMembers.get(fieldName.getName()) != null && superMembers.get(fieldName.getName()).isMethod()) {
            throw new ContextualError("L'identificateur " + fieldName.getName() + " est deja utilise pour une methode dans la super classe",
                    fieldName.getLocation());
        }


        int nb_field = currentClass.getNumberOfFields() + 1;

        FieldDefinition fieldDef = new FieldDefinition(fieldType, fieldName.getLocation(), visibility, currentClass, nb_field);

        try {
            members.declare(fieldName.getName(), fieldDef);
            currentClass.incNumberOfFields();
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Erreur de Double definition ", this.getLocation());
        }

        fieldName.setDefinition(fieldDef);
        fieldName.setType(fieldType);
    }

    @Override
    protected void verifyDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type fieldType = type.getType();
        initialization.verifyInitialization(compiler, fieldType, currentClass.getMembers(), currentClass);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        if (this.visibility == Visibility.PROTECTED) {
            s.print("protected ");
        }

        type.decompile(s);
        s.print(" ");
        fieldName.decompile(s);
        initialization.decompile(s);
        s.print(";");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.iter(f);
        fieldName.iter(f);
        initialization.iter(f);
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

        if(initialization.isInitialization()) {
            FieldDefinition fieldDefinition = fieldName.getFieldDefinition();
            int index = fieldDefinition.getIndex();
            DAddr addrObject = new RegisterOffset(-2, Register.LB);
            DAddr addr = new RegisterOffset(index, Register.getR(1));
            compiler.addInstruction(new LOAD(addrObject, Register.getR(1)));
            fieldDefinition.setOperand(addr);
            GPRegister r = compiler.getRegistreGestion().getRegistre();

            initialization.codeGenInitialization(compiler, r);
            compiler.addInstruction(new STORE(r, addr));

            compiler.getRegistreGestion().freeRegistre(r);
        }

    }

    @Override
    protected void codeGenDeclFieldZero(DecacCompiler compiler) {
        // throw new UnsupportedOperationException("not yet implemented");
        FieldDefinition fieldDefinition = fieldName.getFieldDefinition();
        int index = fieldDefinition.getIndex();
        DAddr addrObject = new RegisterOffset(-2, Register.LB);
        DAddr addr = new RegisterOffset(index, Register.getR(1));
        compiler.addInstruction(new LOAD(addrObject, Register.getR(1)));
        fieldDefinition.setOperand(addr);

        GPRegister r = Register.getR(0);
        if (fieldName.getType().isFloat()) {
            compiler.addInstruction(new LOAD(new ImmediateFloat(0.0f), Register.getR(0)));
        } else {
            // Pour int, boolean et objets (null)
            compiler.addInstruction(new LOAD(new ImmediateInteger(0), Register.getR(0)));
        }
        compiler.addInstruction(new STORE(r, addr));

    }
}
