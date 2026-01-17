package fr.ensimag.deca.tree;
import java.io.PrintStream;

import org.apache.commons.lang.Validate;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;

/**
 * Declaration of a class (<code>class name extends parentClass {members}<code>).
 * 
 * @author gl55
 * @date 01/01/2026
 */
public class DeclClass extends AbstractDeclClass {
    final private AbstractIdentifier className;
    final private AbstractIdentifier parentClass;
    final private ListDeclField declFields;
    final private ListDeclMethod declMethods;

    public DeclClass(AbstractIdentifier className, AbstractIdentifier parentClass, ListDeclField declFields, ListDeclMethod declMethods) {
        Validate.notNull(className);
        Validate.notNull(parentClass);
        Validate.notNull(declFields);
        Validate.notNull(declMethods);
        this.className = className;
        this.parentClass = parentClass;
        this.declFields = declFields;
        this.declMethods = declMethods;
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        //s.print("class { ... A FAIRE ... }");
        s.print("class ");
        className.decompile(s);
        s.print(" extends ");
        parentClass.decompile(s);
        s.print(" {");
        s.println();
        s.indent();
        declFields.decompile(s);
        declMethods.decompile(s);
        s.unindent();
        s.print("}");
    }

    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        TypeDefinition superDef = compiler.environmentType.defOfType(parentClass.getName());


        if (superDef == null) {
            throw new ContextualError("Erreur contextuele : La super classe " + parentClass.getName() + " n'existe pas.", parentClass.getLocation());
        }

        if (!superDef.isClass()) {
            throw new ContextualError("Erreur contextuele : La super classe " + parentClass.getName() + " n'est pas une classe.",
                    parentClass.getLocation());
        }

        ClassDefinition parentClassDef = (ClassDefinition) superDef;
        parentClass.setDefinition(parentClassDef);

        ClassType n_Type = new ClassType(className.getName(), this.getLocation(), parentClassDef);

        ClassDefinition n_Def = n_Type.getDefinition();

        try {
            compiler.environmentType.declare(className.getName(), n_Def);
            
            className.setDefinition(n_Def);
            className.setType(n_Type);
            
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Erreur contextuele : La classe " + className.getName() + " est deja definie.", className.getLocation());
        }

    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        ClassDefinition classDef = this.className.getClassDefinition();
        ClassDefinition superclassDef = this.parentClass.getClassDefinition();

        classDef.getMembers().setParent(superclassDef.getMembers());
        classDef.setNumberOfFields(superclassDef.getNumberOfFields());
        classDef.setNumberOfMethods(superclassDef.getNumberOfMethods());
        this.declFields.verifyListDeclField(compiler, classDef);
        this.declMethods.verifyListDeclMethod(compiler, classDef);
        int N1 = parentClass.getClassDefinition().getNumberOfMethods();
        //System.out.println("Nombre de methods pere : " + N1);
        int N2 = className.getClassDefinition().getNumberOfMethods();
        //System.out.println("Nombre de methods : " + N2);
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");

        ClassDefinition classDef = this.className.getClassDefinition();
        this.declFields.verifyListDeclFieldBody(compiler, classDef);
        this.declMethods.verifyListDeclMethodBody(compiler, classDef);
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("Not yet supported");
        className.prettyPrint(s, prefix, false);
        parentClass.prettyPrint(s, prefix, false);
        declFields.prettyPrint(s, prefix, false);
        declMethods.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("Not yet supported");
        className.iter(f);
        parentClass.iter(f);
        declFields.iter(f);
        declMethods.iter(f);
    }

    @Override
    protected void codeGenDeclClass(DecacCompiler compiler) {
        // throw new UnsupportedOperationException("Not yet supported");
        SymbolTable.Symbol className = this.className.getName();
        int classNameLength = className.toString().length();
        compiler.addComment("--------------------------------------------------");
        int centerClassName = (50-classNameLength-7)/2;
        compiler.addComment(" ".repeat(centerClassName) + className + " ".repeat(centerClassName));
        compiler.addComment("--------------------------------------------------");
        // init.Classe
        compiler.addComment("-".repeat(50-classNameLength-30) + " Initialisation des champs de " + className);
        Label initClassLabel = new Label("init." + className);
        this.className.getClassDefinition().setInitLabel(initClassLabel);
        compiler.addLabel(initClassLabel);
        this.declFields.codeGenListDeclFieldZero(compiler);
        if (!this.parentClass.getName().getName().equals("Object")){
            GPRegister r = compiler.getRegistreGestion().getRegistre();
            compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), r));
            compiler.addInstruction(new PUSH(r));
            compiler.getRegistreGestion().freeRegistre(r);
            compiler.addInstruction(new BSR(new Label("init." + parentClass.getName().getName())));
            compiler.addInstruction(new SUBSP(1));

        }
        this.declFields.codeGenListDeclField(compiler);
        compiler.addInstruction(new RTS());
        // code.Classe.Method
        this.declMethods.codeGenListDeclMethod(compiler, className);
    }

    @Override
    protected void codeGenDeclClassVTable(DecacCompiler compiler) {
        compiler.addComment("Construction de la table des methodes de " + className.getName());
        int offset = compiler.getPileGestion().getGb();
        //System.out.println(offset);
        className.getClassDefinition().setOperand(new RegisterOffset( offset, Register.GB));
        GPRegister R0 = Register.getR(0);
        //System.out.println(parentClass.getName());
        //System.out.println(parentClass.getClassDefinition().getOperand());
        //System.out.println(((ClassDefinition)compiler.environmentType.defOfType(parentClass.getName())).getOperand());
        compiler.addInstruction(new LEA(parentClass.getClassDefinition().getOperand(), R0));
        compiler.addInstruction(new STORE(R0, new RegisterOffset( offset, Register.GB)));
        GPRegister R1 = Register.getR(1);
        compiler.addInstruction(new LEA(parentClass.getClassDefinition().getOperand(), R1));
        int N1 = parentClass.getClassDefinition().getNumberOfMethods();
        //System.out.println("Nombre de methods pere : " + N1);
        int N2 = className.getClassDefinition().getNumberOfMethods();
        //System.out.println("Nombre de methods : " + N2);
        for (int i = 1; i<=N1; i++) {
            compiler.addInstruction(new LOAD(new RegisterOffset( i, R1), R0));
            compiler.addInstruction(new STORE(R0, new RegisterOffset( offset + i, Register.GB)));
        }

        for (AbstractDeclMethod method : declMethods.getList()) {
            DeclMethod methode = (DeclMethod) method;
            int index = methode.getName().getMethodDefinition().getIndex();
            String nomClasse = className.getName().getName();
            String nomMethode = methode.getName().getName().getName();
            String nomLabel = "code." + nomClasse + "." + nomMethode;
            Label label = new Label(nomLabel);
            methode.getName().getMethodDefinition().setLabel(label);
            compiler.addInstruction(new LOAD(new LabelOperand(label), R0));
            compiler.addInstruction(new STORE(R0, new RegisterOffset( offset + index, Register.GB)));

        }
        compiler.getPileGestion().incrementGb(1 + N2);
    }
}
