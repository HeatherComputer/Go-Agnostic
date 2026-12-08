package computer.heather.goagnostic.internal.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.net.URI;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import computer.heather.goagnostic.api.annotations.Mod;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.Name;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

public class ProcessorUtils {
    

    public static boolean extendsBaseClass(ProcessingEnvironment processingEnv, Element element, String baseClassName) {
        TypeElement baseClass = processingEnv
                .getElementUtils()
                .getTypeElement(baseClassName);
    
        if (baseClass == null) {
            return false;
        }
    
        Types types = processingEnv.getTypeUtils();
    
        return types.isSubtype(
                types.erasure(element.asType()),
                types.erasure(baseClass.asType())
        );
    }
    
    public static byte[] remapFile(byte[] bytes, Mod mod, String annotatedClass, HashMap<String, String> additionalReplacements) throws IOException {

        HashMap<String, String> toSwap = new HashMap<String, String>();
        
        toSwap.put("goagnosticmodgroup", StringUtils.lowerWithSlashes(mod.group()));
        toSwap.put("goagnosticmodid", mod.modid());
        toSwap.put("goagnosticmodname", mod.modName());
        toSwap.put("goagnosticmodversion", mod.version());

    

        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, 0);
        

        Remapper remapper = new Remapper() {
            
            @Override
            public String map(String internalName) {
                //System.out.println(internalName);

                if ("computer/heather/goagnostic/api/util/placeholders/GoAgnosticModPlaceholder".equals(internalName)) {
                    return StringUtils.standardWithSlashes(annotatedClass);
                }

                for (String toReplace : toSwap.keySet()) {
                    internalName = remapString(mod, internalName.replace(toReplace, toSwap.get(toReplace)));
                }
                
                for (String toReplace : additionalReplacements.keySet()) {
                    internalName = remapString(mod, internalName.replace(toReplace, additionalReplacements.get(toReplace)));
                }
                
                return internalName;
            };
        };


        ClassVisitor visitor = new ClassRemapper(writer, remapper) {
            @Override 
            public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                
                for (String toReplace : toSwap.keySet()) {
                    if (toReplace.equals(value)) {
                        value = toSwap.get(toReplace);
                    }
                }
                for (String toReplace : additionalReplacements.keySet()) {
                    if (toReplace.equals(value)) {
                        value = additionalReplacements.get(toReplace);
                    }
                }

                return super.visitField(access, name, descriptor, signature, value);

            }

            @Override 
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String) {
                            String text = (String) value;
                            for (String toReplace : toSwap.keySet()) {
                                text = text.replace(toReplace, toSwap.get(toReplace));
                            }
                            value = text;
                        }
                        for (String toReplace : additionalReplacements.keySet()) {
                            if (toReplace.equals(value)) {
                                value = additionalReplacements.get(toReplace);
                            }
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }

            @Override
            public AnnotationVisitor visitAnnotation(
                    String descriptor,
                    boolean visible) {

                AnnotationVisitor av =
                        super.visitAnnotation(descriptor, visible);

                return new AnnotationVisitor(Opcodes.ASM9, av) {

                    @Override
                    public void visit(String name, Object value) {

                        for (String toReplace : toSwap.keySet()) {
                            if (toReplace.equals(value)) {
                                value = toSwap.get(toReplace);
                            }
                        }
                        for (String toReplace : additionalReplacements.keySet()) {
                            if (toReplace.equals(value)) {
                                value = additionalReplacements.get(toReplace);
                            }
                        }

                        super.visit(name, value);
                    }
                };
            }


        };
        //ClassRemapper classRemapper = new ClassRemapper(writer, remapper);

        reader.accept(visitor, 0);
        
        byte[] remapped = writer.toByteArray();
        return remapped;


    }

    public static byte[] remapFile(InputStream file, Mod mod, String annotatedClass) throws IOException {

        byte[] bytes = readAllBytes(file);

        return remapFile(bytes, mod, annotatedClass, new HashMap<String, String>());


    }


    public static byte[] readAllBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read = 0;
        
        //System.out.println(in);

        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }


    public static File getBuildDir(ProcessingEnvironment env) throws IOException {
    

        //This doesn't actually give us the build dir, but we can fix this
        FileObject resource = env.getFiler().getResource(StandardLocation.CLASS_OUTPUT, "", "dummy");
        URI uri = resource.toUri();
        File file = new File(uri);

        return getBuildDir(file);
    }
    public static File getBuildDir(File file) throws IOException {

        while (!"build".equals(file.getName().toLowerCase())) {
            file = file.getParentFile();
        }
        return file;

        //This mod is a crime against humanity....

    }

    /*
    Helper method. 
    Checks if the provided type is a nested class, and if so returns its outer class.
    Otherwise, returns null.
    */
    public static TypeElement getOuterOrNull(TypeElement type) {
        Element enclosing = type.getEnclosingElement();
        if (enclosing instanceof TypeElement) return (TypeElement) enclosing;
        return null;
    }

    /*
    Helper method.
    Returns true if the class has a specific annotation. Otherwise, returns false.
    */
    public static <A extends Annotation> boolean hasAnnotation(Element element, Class<A> annotationClass) {
        A annotationInstance = element.getAnnotation(annotationClass);
        return annotationInstance != null;
    }



    public static String remapString(Mod mod, String input) {
        return input
            .replace("goagnosticmodgroup", StringUtils.lowerWithSlashes(mod.group()))
            .replace("goagnosticmodid", mod.modid())
            .replace("goagnosticmodname", mod.modName())
            .replace("goagnosticmodversion", mod.version())
            .replace("goagnosticmodauthors", String.join(", ", mod.authors()))
            .replace("goagnosticmoddescription", mod.description())
            .replace("goagnosticmodlicense", mod.license());
    }

    public static String remapStringWithPeriods(Mod mod, String input) {
        return input
            .replace("goagnosticmodgroup", StringUtils.lowerWithPeriods(mod.group()))
            .replace("goagnosticmodid", mod.modid())
            .replace("goagnosticmodname", mod.modName())
            .replace("goagnosticmodversion", mod.version())
            .replace("goagnosticmodauthors", String.join(", ", mod.authors()))
            .replace("goagnosticmoddescription", mod.description())
            .replace("goagnosticmodlicense", mod.license());
    }



}
