
package fr.ensimag.deca.syntax;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tree.AbstractProgram;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestBasicSynth {

    @Test
    public void testSimpleClass() throws Exception {
        String source =
    "class Coord {\n" +
    "    protected int x;\n" +
    "\n" +
    "    void setX(int y) {\n" +
    "        this.x = y;\n" +
    "    }\n" +
    "\n" +
    "    int getX() {\n" +
    "        return x;\n" +
    "    }\n" +
    "}\n" +
    "\n" +
    "class Coord2D extends Coord {\n" +
    "    protected int y;\n" +
    "\n" +
    "    void set(int a, int b) {\n" +
    "        x = a;\n" +
    "        y = b;\n" +
    "    }\n" +
    "\n" +
    "    int sum() {\n" +
    "        return x + y;\n" +
    "    }\n" +
    "}\n" +
    "\n" +
    "class Util {\n" +
    "    int inc(int v) {\n" +
    "        return v + 1;\n" +
    "    }\n" +
    "}\n" +
    "\n" +
    "{\n" +
    "    Coord2D p;\n" +
    "    Util u;\n" +
    "    int r;\n" +
    "\n" +
    "    p = new Coord2D();\n" +
    "    u = new Util();\n" +
    "\n" +
    "    p.set(2, 3);\n" +
    "    r = p.sum();\n" +
    "\n" +
    "    r = u.inc(r);\n" +
    "\n" +
    "    if (r > 4) {\n" +
    "        print(r);\n" +
    "    } else {\n" +
    "        println();\n" +
    "    }\n" +
    "}\n";



        DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), null);
        DecaLexer lexer = new DecaLexer(CharStreams.fromString(source));
        lexer.setDecacCompiler(compiler);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        DecaParser parser = new DecaParser(tokens);
        parser.setDecacCompiler(compiler);
        AbstractProgram program = parser.parseProgramAndManageErrors(System.err);
        assertNotNull(program);
    }
}
