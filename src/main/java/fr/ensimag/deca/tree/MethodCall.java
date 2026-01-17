package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.*;

import org.apache.commons.lang.Validate;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.Signature;
import java.util.Iterator;
import java.io.PrintStream;
import fr.ensimag.deca.codegen.PileGestion;
/**
 * Method Call
 *
 * @author gl55
 * @date 13/01/2026
 */
public class MethodCall extends AbstractExpr {
    private AbstractExpr instance;
    private AbstractIdentifier methodName;
    private ListExpr arguments;

    public MethodCall(AbstractExpr instance, AbstractIdentifier methodName, ListExpr arguments) {
        Validate.notNull(instance);
        Validate.notNull(methodName);
        Validate.notNull(arguments);
        this.instance = instance;
        this.methodName = methodName;
        this.arguments = arguments;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type instanceType = instance.verifyExpr(compiler, localEnv, currentClass);

        if (!instanceType.isClass()) {
            throw new ContextualError("L'appel de methode doit se faire sur un objet (type classe)",
                    instance.getLocation());
        }

        ClassDefinition classDef = ((ClassType) instanceType).getDefinition();
        ExpDefinition def = classDef.getMembers().get(methodName.getName());
        if (def == null) {
            throw new ContextualError("La methode " + methodName.getName() + " n'est pas definie dans la classe " + instanceType.getName(),
                    methodName.getLocation());
        }
        if (!def.isMethod()) {
            throw new ContextualError("L'identificateur " + methodName.getName() + " n'est pas une methode",
                    methodName.getLocation());
        }
        MethodDefinition methodDef = (MethodDefinition) def;
        Signature signature = methodDef.getSignature();
        if (arguments.size() != signature.size()) {
            throw new ContextualError("Nombre d'arguments incorrect pour la methode " + methodName.getName() 
                    + ". Attendu: " + signature.size() + ", Recu: " + arguments.size(),
                    methodName.getLocation());
        }

        for (int i = 0; i < arguments.size(); i++) {
            Type expectedType = signature.paramNumber(i);
            AbstractExpr currentArg = arguments.getList().get(i);

            AbstractExpr validatedArg = currentArg.verifyRValue(compiler, localEnv, currentClass, expectedType);

            if (validatedArg != currentArg) {
                arguments.set(i, validatedArg);
            }
        }
        methodName.setDefinition(methodDef);
        Type resType = methodDef.getType();
        this.setType(resType);
        
        return resType;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        instance.decompile(s);
        s.print(".");
        methodName.decompile(s);
        s.print("(");
        arguments.decompile(s);
        s.print(")");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        instance.iter(f);
        methodName.iter(f);
        arguments.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        instance.prettyPrint(s, prefix, false);
        methodName.prettyPrint(s, prefix, false);
        arguments.prettyPrint(s, prefix, true);
    }

    
    public void codeGenExpr(DecacCompiler compiler, GPRegister reg){
        //throw new UnsupportedOperationException("not yet implemented");
        int taille = 1 + arguments.size();
        compiler.addInstruction(new ADDSP(new ImmediateInteger(taille))); // test
        PileGestion pg = compiler.getPileGestion();
        instance.codeGenExpr(compiler, reg);
        // compiler.addInstruction(new PUSH(reg), "empilement de l'objet");
        compiler.addInstruction(new STORE(reg, new RegisterOffset(0, Register.SP)), "empilement de l'objet");
        pg.pushpile();
        if(!compiler.getCompilerOptions().getNoCheck()){
            compiler.addInstruction(new CMP(new NullOperand(), reg), "test si l'objet n'est pas null");
            compiler.addInstruction(new BEQ(new Label("deref_null")), "saut vers erreur déréférencement null");
        }
        int spIndex = 1;
        for(AbstractExpr arg: arguments.getList()) {
            arg.codeGenExpr(compiler, reg);
            // compiler.addInstruction(new PUSH(reg), "empilement d'un argument");
            compiler.addInstruction(new STORE(reg, new RegisterOffset(-spIndex, Register.SP)), "empilement d'un argument");
            pg.pushpile();
            spIndex++;
        }
        // compiler.addInstruction(new LOAD(new RegisterOffset(arguments.size(), Register.SP), reg), "adresse de l'objet");
        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.SP), reg), "adresse de l'objet");
        compiler.addInstruction(new LOAD(new RegisterOffset(0, reg), reg), "accès à la VTable");
        int index = methodName.getMethodDefinition().getIndex();
        compiler.addInstruction(new LOAD(new RegisterOffset(index, reg), reg), "accès à la méthode");
        pg.add(2);
        //compiler.addInstruction(new BSR(new RegisterOffset(0, reg)));
        compiler.addInstruction(new BSR(reg));
        pg.sub(2);
        compiler.addInstruction(new SUBSP(new ImmediateInteger(taille)));
        for (int i = 0; i < taille; i++) {
            pg.poppile();
        }
            
        if (!reg.equals(Register.R0)){
            compiler.addInstruction(new LOAD(Register.R0, reg));
        }
    }

}
