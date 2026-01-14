package fr.ensimag.deca.tree;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import  fr.ensimag.deca.tree.Visibility;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

public class Selection extends AbstractLValue {

    final private AbstractExpr instance;
    final private AbstractIdentifier fieldName;

    public Selection(AbstractExpr instance, AbstractIdentifier fieldName) {
        Validate.notNull(instance);
        Validate.notNull(fieldName);
        this.instance = instance;
        this.fieldName = fieldName;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        
        Type typeInstance = instance.verifyExpr(compiler, localEnv, currentClass);

        if (!typeInstance.isClass()) {
            throw new ContextualError("La partie gauche d'une selection doit etre de type classe",
                    instance.getLocation());
        }

        ClassType classType = (ClassType) typeInstance;
        ClassDefinition classDef = classType.getDefinition();

        ExpDefinition def = classDef.getMembers().get(fieldName.getName());

        if (def == null) {
            throw new ContextualError("L'identificateur " + fieldName.getName() + " n'est pas defini dans la classe " + classDef.getType().getName(),
                    fieldName.getLocation());
        }

        if (!def.isField()) {
            throw new ContextualError("L'identificateur " + fieldName.getName() + " n'est pas un attribut (field)",
                    fieldName.getLocation());
        }

        FieldDefinition fieldDef = (FieldDefinition) def;

        if (fieldDef.getVisibility() == Visibility.PROTECTED) {
            
            if (currentClass == null) {
                 throw new ContextualError("Impossible d'acceder a un attribut protected hors d'une classe",
                        fieldName.getLocation());
            }

            if (!compiler.environmentType.subtype(currentClass.getType(), fieldDef.getContainingClass().getType())) {
                 throw new ContextualError("L'attribut protected n'est pas accessible depuis ce contexte (pas une sous-classe)",
                        fieldName.getLocation());
            }

            if (!compiler.environmentType.subtype(classType, currentClass.getType())) {
                 throw new ContextualError("L'attribut protected n'est pas accessible (Type de l'objet incompatible)",
                        fieldName.getLocation());
            }
        }
        fieldName.setDefinition(fieldDef);
        this.setType(fieldDef.getType());
        return fieldDef.getType();
    }

    @Override
    public void decompile(IndentPrintStream s) {
        instance.decompile(s);
        s.print(".");
        fieldName.decompile(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        instance.iter(f);
        fieldName.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        instance.prettyPrint(s, prefix, false);
        fieldName.prettyPrint(s, prefix, true);
    }

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg) {
        throw new UnsupportedOperationException("not yet implemented");
    }

    @Override
    public DAddr codeGenAddr(DecacCompiler compiler){
        throw new UnsupportedOperationException("not yet implemented");
    }
}