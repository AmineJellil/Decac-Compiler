package fr.ensimag.deca;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl55
 * @date 01/01/2026
 */
public class CompilerOptions {
    public static final int QUIET = 0;
    public static final int INFO  = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    public int getDebug() {
        return debug;
    }

    public boolean getParallel() {
        return parallel;
    }

    public boolean getPrintBanner() {
        return printBanner;
    }
    
    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }

    public boolean getParse(){
        return parse;
    }

    public boolean getVerification(){
        return verification;
    }

    public boolean getNoCheck(){
        return noCheck;
    }

    public int getRegisters(){
        return registers;
    }

    public boolean getWarnings(){
        return warnings;
    }

    private int debug = 0;
    private boolean parallel = false;
    private boolean printBanner = false;
    private boolean parse = false; // -p
    private boolean verification = false; // -v
    private boolean noCheck = false; // -n
    private int registers = 0; // -r X
    private boolean warnings = false; // -w

    private List<File> sourceFiles = new ArrayList<File>();

    
    public void parseArgs(String[] args) throws CLIException {
        // A FAIRE : parcourir args pour positionner les options correctement.
        for(int i =0; i< args.length; i++){
            String arg = args[i];

            if(arg.charAt(0)!='-'){
                if (!arg.endsWith(".deca")) {
                    throw new CLIException("Erreur: fichier doit etre .deca " + arg);
                }
                if(!sourceFiles.contains(new File(arg))){
                    sourceFiles.add(new File(arg));
                }
            }else{
                switch (arg){
                    case "-b": printBanner = true; break;

                    case "-P": parallel = true; break;
                    
                    case "-p": parse = true; break;

                    case "-v": verification = true; break;

                    case "-n": noCheck = true; break;

                    case "-r":
                        if(i+1>=args.length){
                            throw new CLIException("Erreur usage: -r X (4 <= X <= 16");
                        }
                        i++;
                        String rX = args[i];
                        int x;
                        try{
                            x = Integer.parseInt(rX);
                        }catch (NumberFormatException e) {
                            throw new CLIException("Erreur usage: -r X (4 <= X <= 16");
                        }

                        if (x < 4 || x > 16) {
                            throw new CLIException("Erreur usage: -r X (4 <= X <= 16");
                        }
                        registers = x;
                        break;
                    
                    case "-d": debug++; break;

                    case "-w": warnings = true; break;

                    default:
                        throw new CLIException("Erreur: Option inconnu "+arg);
                }
            }
        }

        if(printBanner){ //Option -b doit etre seul
            if((debug >0) || parallel || parse || verification || noCheck || (registers>0) || warnings || (sourceFiles.size()>0)){
                throw new CLIException("Erreur: l'option -b doit etre seul");
            }
        }
        if(parse && verification){
            throw new CLIException("Erreur: Les options'-p' et '-v' sont incompatibles");
        }
        
        Logger logger = Logger.getRootLogger();
        // map command-line debug option to log4j's level.
        switch (getDebug()) {
        case QUIET: break; // keep default
        case INFO:
            logger.setLevel(Level.INFO); break;
        case DEBUG:
            logger.setLevel(Level.DEBUG); break;
        case TRACE:
            logger.setLevel(Level.TRACE); break;
        default:
            logger.setLevel(Level.ALL); break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());

        boolean assertsEnabled = false;
        assert assertsEnabled = true; // Intentional side effect!!!
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }

        //throw new UnsupportedOperationException("not yet implemented");
    }

    protected void displayUsage() {
        //throw new UnsupportedOperationException("not yet implemented");
        System.out.println("Usage:");
        System.out.println("decac [[-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...] | [-b]");

        System.out.println("-b (banner) :       affiche une bannière indiquant le nom de l'équipe");

        System.out.println("-p (parse) :        arrête decac après l'étape de construction de\n" +
                           "                    l'arbre, et affiche la décompilation de ce dernier\n" +
                           "                    (i.e. s'il n'y a qu'un fichier source à\n" +
                           "                    compiler, la sortie doit être un programme\n" + 
                           "                    deca syntaxiquement correct)");

        System.out.println("-v (verification) : arrête decac après l'étape de vérifications\n" +
                           "                    (ne produit aucune sortie en l'absence d'erreur)");

        System.out.println("-n (no check) :     supprime les tests à l'exécution spécifiés dans\n" + 
                           "                    les points 11.1 et 11.3 de la sémantique de Deca.");

        System.out.println("-r X (registers) :  limite les registres banalisés disponibles à\n" + 
                           "                    R0 ... R{X-1}, avec 4 <= X <= 16");

        System.out.println("-d (debug) :        active les traces de debug. Répéter\n" +
                           "                    l'option plusieurs fois pour avoir plus de\n" + 
                           "                    traces.");

        System.out.println("-P (parallel) :     s'il y a plusieurs fichiers sources,\n" + 
                           "                    lance la compilation des fichiers en\n" + 
                           "                    parallèle (pour accélérer la compilation)");
    }
}
