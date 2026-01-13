package fr.ensimag.deca.tree;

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
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.FieldDefinition;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

/**
 * @author gl55
 * @date 13/01/2026
 */
public class DeclField extends AbstractDeclField {

    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;
    final private Visibility visibility;

    public DeclField(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization, Visibility visibility) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        Validate.notNull(visibility);
        this.type = type;
        this.varName = varName;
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

        if (superMembers.get(varName.getName()) != null && superMembers.get(varName.getName()).isMethod()) {
            throw new ContextualError("L'identificateur " + varName.getName() + " est deja utilise pour une methode dans la super classe",
                    varName.getLocation());
        }

        if (members.get(varName.getName()) != null) {
            throw new ContextualError("L'attribut " + varName.getName() + " est deja defini dans cette classe",
                    varName.getLocation());
        }


        int nb_field = currentClass.getNumberOfFields();

        FieldDefinition fieldDef = new FieldDefinition(fieldType, varName.getLocation(), visibility, currentClass, nb_field);

        try {
            members.declare(varName.getName(), fieldDef);
            currentClass.incNumberOfFields(); 
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Erreur de Double definition ", this.getLocation());
        }

        varName.setDefinition(fieldDef);
        varName.setType(fieldType);
    }

    @Override
    protected void verifyDeclFieldBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        if (this.visibility == Visibility.PROTECTED) {
            s.print("protected ");
        }
        
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        initialization.decompile(s);
        s.print(";");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclField(DecacCompiler compiler) {
        throw new UnsupportedOperationException("not yet implemented");
    }
}
