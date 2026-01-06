package fr.ensimag.deca;

import java.io.File;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Main class for the command-line Deca compiler.
 *
 * @author gl55
 * @date 01/01/2026
 */
public class DecacMain {
    private static Logger LOG = Logger.getLogger(DecacMain.class);
    
    public static void main(String[] args) {
        // example log4j message.
        LOG.info("Decac compiler started");
        boolean error = false;
        final CompilerOptions options = new CompilerOptions();
        try {
            options.parseArgs(args);
        } catch (CLIException e) {
            System.err.println("Error during option parsing:\n"
                    + e.getMessage());
            options.displayUsage();
            System.exit(1);
        }
        if (options.getPrintBanner()) {
            //throw new UnsupportedOperationException("decac -b not yet implemented");
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.println("                                    Equipe gl55");                                            
            System.out.println("CHAGH Othamne - OZGUR Bora - BLGRIM Oussama - EL BARKANY Mohammed - JELLIL Mohamed-Amine");
            System.out.println("----------------------------------------------------------------------------------------");
            System.exit(0);
        }
        if (options.getSourceFiles().isEmpty()) {
            throw new UnsupportedOperationException("decac without argument not yet implemented");
        }
        if(options.getParse()){ //-p
            throw new UnsupportedOperationException("decac -p not yet implemented");
        }
        if(options.getNoCheck()){ //-n
            throw new UnsupportedOperationException("decac -n not yet implemented");
        }
        if(options.getRegisters()>0){ //-r X
            throw new UnsupportedOperationException("decac -r X not yet implemented");
        }
        if(options.getWarnings()){ //-w
            throw new UnsupportedOperationException("decac -w not yet implemented");
        }
        if (options.getParallel()) {
            // A FAIRE : instancier DecacCompiler pour chaque fichier à
            // compiler, et lancer l'exécution des méthodes compile() de chaque
            // instance en parallèle. Il est conseillé d'utiliser
            // java.util.concurrent de la bibliothèque standard Java.
            int nbThreads = Runtime.getRuntime().availableProcessors();
            ExecutorService t_pool = Executors.newFixedThreadPool(nbThreads);
            List<Future<Boolean>> futures = new ArrayList<>();

            try{
                for(File source : options.getSourceFiles()){
                    futures.add(t_pool.submit(()->{
                        DecacCompiler compiler = new DecacCompiler(options, source);
                        return compiler.compile();
                    }));
                }
                for(Future<Boolean> f : futures){
                    try{
                        if(f.get()){
                            error = true;
                        }
                    }catch (ExecutionException e){
                        error = true;
                        System.err.println("Erraur dans compilation parallel");
                    }
                }
            } catch (InterruptedException e){
                error = true;
                Thread.currentThread().interrupt();
                System.err.println("Interruption de compilation parallel");

            }finally{
                t_pool.shutdown();
                try{
                    if (!t_pool.awaitTermination(45, TimeUnit.SECONDS)) {
                        t_pool.shutdownNow();
                    }
                }catch (InterruptedException e) {
                    t_pool.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            //throw new UnsupportedOperationException("Parallel build not yet implemented");
        } else {
            for (File source : options.getSourceFiles()) {
                DecacCompiler compiler = new DecacCompiler(options, source);
                if (compiler.compile()) {
                    error = true;
                }
            }
        }
        System.exit(error ? 1 : 0);
    }
}
