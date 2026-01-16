package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.EnvironmentType;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.Label;
import org.apache.commons.lang.Validate;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import java.io.PrintStream;

/**
 * @author gl55
 * @date 13/01/2026
 */
public class DeclMethod extends AbstractDeclMethod {

    final private AbstractIdentifier type;
    final private AbstractIdentifier methodName;
    final private ListDeclParam params;
    final private AbstractMethodBody body;

    public DeclMethod(AbstractIdentifier type, AbstractIdentifier methodName,ListDeclParam params, AbstractMethodBody body) {
        Validate.notNull(type);
        Validate.notNull(methodName);
        Validate.notNull(params);
        Validate.notNull(body);
        this.type = type;
        this.methodName = methodName;
        this.params = params;
        this.body = body;
    }

    public AbstractIdentifier getName() {
        return this.methodName;
    }
    @Override
    protected void verifyDeclMethod(DecacCompiler compiler,ClassDefinition currentClass)
            throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type returnType = this.type.verifyType(compiler);
        Signature signature = this.params.verifyListDeclParam(compiler);
        EnvironmentExp members = currentClass.getMembers();
        EnvironmentExp superMembers = currentClass.getSuperClass().getMembers();
        Symbol name = methodName.getName();
        int methodIndex;
        ExpDefinition superDef = superMembers.get(name);

        if (superDef != null) {
            if (superDef.isField()) {
                throw new ContextualError("L'identificateur " + name + " est deja utilise pour un attribut dans la super classe",
                        methodName.getLocation());
            }
            
            MethodDefinition superMethodDef = (MethodDefinition) superDef;

            if (!signature.equals(superMethodDef.getSignature())) {
                throw new ContextualError("La signature de la methode " + name + " ne correspond pas a celle de la super classe",
                        methodName.getLocation());
            }

            if (!compiler.environmentType.assign_compatible(superMethodDef.getType(), returnType)) {
                throw new ContextualError("Le type de retour de la methode " + name + " n'est pas compatible avec celui de la super classe",
                        methodName.getLocation());
            }

            methodIndex = superMethodDef.getIndex();
            
        } else {
            methodIndex = currentClass.getNumberOfMethods();
            currentClass.incNumberOfMethods();
        }

        MethodDefinition methodDef = new MethodDefinition(returnType, methodName.getLocation(), signature, methodIndex);

        try {
            members.declare(name, methodDef);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("La methode " + name + " est deja definie dans cette classe",
                    methodName.getLocation());
        }

        methodName.setDefinition(methodDef);
        methodName.setType(returnType);
    }

    @Override
    protected void verifyDeclMethodBody(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        //throw new UnsupportedOperationException("not yet implemented");
        Type returnType = this.type.getType();
        EnvironmentExp methodEnv = new EnvironmentExp(currentClass.getMembers());
        params.verifyListDeclParamBody(compiler, methodEnv);
        body.verifyBody(compiler, methodEnv, currentClass, returnType);

    }

    @Override
    public void decompile(IndentPrintStream s) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.decompile(s);
        s.print(" ");
        methodName.decompile(s);
        s.print("(");
        params.decompile(s);
        s.print(") ");
        body.decompile(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.iter(f);
        methodName.iter(f);
        params.iter(f);
        body.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        //throw new UnsupportedOperationException("not yet implemented");
        type.prettyPrint(s, prefix, false);
        methodName.prettyPrint(s, prefix, false);
        params.prettyPrint(s, prefix, false);
        body.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclMethod(DecacCompiler compiler, Symbol className) {
        // throw new UnsupportedOperationException("not yet implemented");
        SymbolTable.Symbol methodNameSm = this.methodName.getName();
        Label methodLabel = new Label("code." + className + "." + methodNameSm);
        // code.Classe.Method
        // TSTO #d1
        // BOV pile_pleine
        //Label methodLabel = this.methodName.getMethodDefinition().getLabel();
        params.codeGenListDeclParam(compiler);
        this.methodName.getMethodDefinition().setLabel(methodLabel);
        compiler.addLabel(methodLabel);
        boolean isVoid = this.type.getType().isVoid();
        this.body.codeGenMethodBody(compiler, className,methodNameSm,isVoid);


    }
}
