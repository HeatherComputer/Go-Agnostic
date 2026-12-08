package computer.heather.goagnostic.internal.commandgen.misc;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic.Kind;

import computer.heather.goagnostic.api.annotations.Command.Argument;
import computer.heather.goagnostic.api.annotations.Command.Executes;
import computer.heather.goagnostic.api.annotations.Command.Require;
import computer.heather.goagnostic.api.annotations.Mod;
import computer.heather.goagnostic.api.annotations.Mod.Target;
import computer.heather.goagnostic.api.command.args.ArgumentType;
import computer.heather.goagnostic.internal.annotationprocessors.CommandProcessor;
import computer.heather.goagnostic.internal.annotationprocessors.ModProcessor;
import computer.heather.goagnostic.internal.annotationprocessors.ProcessorBase;
import computer.heather.goagnostic.internal.commandgen.CommandGen;
import computer.heather.goagnostic.internal.commandgen.legacy.ForgeCommandGens.FORGE_1_12;
import computer.heather.goagnostic.internal.util.ProcessorUtils;
import computer.heather.goagnostic.internal.util.StringUtils;

public class BrigadierCommandGens {
    
    public static class BASE extends CommandGen {

        int count = 3;

        public BASE(String implName) throws IOException {
            super(
                ProcessorUtils.readAllBytes(BASE.class.getResourceAsStream("/templates/GoAgnosticTemplate-" + implName + "/goagnosticmodgroup/goagnosticmodid/goagnosticcommandnamecommand.class.bin"))
            );
            //TODO Auto-generated constructor stub
        }

        @Override
        public void executes(ProcessingEnvironment processingEnv, Element element, Executes executesAnnotation,
                Target target, CommandGen commandGen, TypeElement type, String className) throws IOException {     
        
            Argument[] annotations = element.getAnnotationsByType(Argument.class);
            for (Argument argument : annotations) {
                argumentstart(target, commandGen, argument);
            }
                    
            //String className = type.getQualifiedName().toString().replace(".", "/");
                
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/executes" + (annotations.length > 0 ? "_args" : "_noargs"))))
                .replace("EXECUTEOWNER", className)
                .replace("EXECUTEFUNC", element.getSimpleName());


            //processingEnv.getMessager().printMessage(Kind.WARNING, toInject);

            injectIntoMethod(count, "register", toInject);
            count += (annotations.length > 0? 5 : 6);

            int i = 1;
            for (Argument argument : annotations) {
                argumentEnd(target, commandGen, argument, i==annotations.length);
                i++;
            }
        }

        @Override
        public void requires(ProcessingEnvironment processingEnv, Element element, Require requiresAnnotation,
                Target target, CommandGen commandGen, TypeElement type, String className) throws IOException {

            //String className = type.getQualifiedName().toString().replace(".", "/");
                
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/requires")))
                .replace("REQUIREOWNER", className)
                .replace("REQUIREFUNC", element.getSimpleName());


            //processingEnv.getMessager().printMessage(Kind.WARNING, toInject);

            injectIntoMethod(count, "register", toInject);
            count += 6;
        }

        @Override
        public void subcommandStart(String name, Target target, CommandGen commandGen, String className) throws IOException {
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/subcommandstart")))
                .replace("COMMANDNAME", name);
            injectIntoMethod(count, "register", toInject);
            count += 2;
        }

        @Override
        public void subcommandEnd(String name, Target target, CommandGen commandGen, String className, Mod mod, ProcessingEnvironment processingEnv) throws IOException {            
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/subcommandend")));
            injectIntoMethod(count, "register", toInject);
            count += 2;
        }

        @Override
        public void argumentstart(Target target, CommandGen commandGen, Argument argument) throws IOException {
            String argType = getArgFileFromArgType(argument.type());
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/args/" + argType + "start")))
                .replace("ARGNAME", argument.name());
            injectIntoMethod(count, "register", toInject);
            count += 3;
        }

        @Override
        public void argumentEnd(Target target, CommandGen commandGen, Argument argument, boolean lastArg) throws IOException {
            String toInject = new String(ProcessorUtils.readAllBytes(CommandProcessor.class.getResourceAsStream("/commandgen/" + target.getImplName() + "/args/" + "argend")))
                .replace("ARGNAME", argument.name());
            if (!lastArg) toInject = toInject.replace("LiteralArgumentBuilder", "RequiredArgumentBuilder");
            injectIntoMethod(count, "register", toInject);
            count += 2;
        }


        private String getArgFileFromArgType(ArgumentType type) {
            switch (type) {
                case GREEDY_STRING: return "greedystring";
                case WORD: return "word";
                case QUOTABLE_STRING: return "string";
                case PLAYER: return "player";
                case INTEGER: return "integer";
                case BOOLEAN: return "boolean";
            
                default: return "";
            }
        }

    }

    public static class FABRIC extends BASE {

        public static final List<String> generatedClasses = new ArrayList<String>();
        private final String implName;
        
        public FABRIC(String implName) throws IOException {
            super(implName);
            this.implName = implName;
        }
        
        @Override 
        public void finalise(Target target, String className) {
            generatedClasses.add(className);

            ProcessorBase.addFinaliseTask(target.getImplName() + "cmdfinalise", this::finaliseTask);

        }

        private void finaliseTask(File buildDir, Mod mod) {
            try {
                CommandGen dummyGen = new CommandGen.DUMMY(ProcessorUtils.readAllBytes(FORGE_1_12.class.getResourceAsStream
                    ("/templates/GoAgnosticTemplate-" + implName + "/goagnosticmodgroup/goagnosticmodid/util/CommandHandler$Registrar.class.bin")));
            
                //First up we pop the 0 array size marker, and replace it with the correct size
                int count = 1;
                dummyGen.injectIntoMethod(count++, "getCommands", "pop");
                dummyGen.injectIntoMethod(count++, "getCommands", "iconst " + generatedClasses.size());
                count++;

                //Next we populate the array
                int i = 0;
                for (String clasz : generatedClasses) {
                    dummyGen.injectIntoMethod(count++, "getCommands", "dup");
                    dummyGen.injectIntoMethod(count++, "getCommands", "iconst " + i);
                    i++;
                    dummyGen.injectIntoMethod(count++, "getCommands", "class L" + clasz.substring(0, clasz.length() - 6) + ";");
                    dummyGen.injectIntoMethod(count++, "getCommands", "aastore");
                }

                //Now write the class file
                
                File outputDir = new File(buildDir, "goagnostic/" + implName);

                byte[] remapped = ProcessorUtils.remapFile(dummyGen.getRemappedBytes(), mod, "", new HashMap<>());

                File outputFile = new File(outputDir, StringUtils.lowerWithSlashes(mod
                        .group() + "." + mod.modid() + ".") + "util/CommandHandler$Registrar.class");
                        
                    if (!outputFile.getParentFile().exists()) outputFile.getParentFile().mkdirs();
                        
                    FileOutputStream fileOutputStream = new FileOutputStream(outputFile);
                    fileOutputStream.write(remapped);
                    fileOutputStream.flush();
                    fileOutputStream.close();

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
                
        }
        
    }

}//.getQualifiedName().toString().replace(".", "/")
