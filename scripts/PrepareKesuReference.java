// MonetSU LumaGlass library modification tool. MIT, see third_party/lumaglass/LICENSE-MIT.txt.
// Adjust only Kesu's pinned TabBar blur radii: keep its original lens, colour
// profile and geometry while making user tint=0 optically clear. The tiny
// positive minimum avoids Android RenderEffect's zero-radius edge cases.
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;

class PrepareKesuReference {
    private static final String ORIGINAL = "fb2e17e7efbbe6e11d9b898fc4c4f3f4fa7022e8c27b98ed58d5cc16683c6799";
    private static final String TARGET = "dev/lumaglass/FilterPlan$Companion.class";
    private static final String UI_ORIGINAL = "2207fd9af96507ad6a9b599c6eaf14f7a732897f3cea8ac016d6d8c7e5927b43";
    private static final String TRACK_BRIDGE = "com/monetcarlos/monetsu/manager/glass/KesuTrackBridge";
    private static boolean ui;
    private static int shadowPatches, switchColorPatches, sliderColorPatches;
    private static int patches = 0;
    private static byte[] patch(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, desc, signature, exceptions);
                if (!name.equals("from") || !desc.equals("(Ldev/lumaglass/GlassStyle;FF)Ldev/lumaglass/FilterPlan;")) return delegate;
                return new MethodVisitor(Opcodes.ASM9, delegate) {
                    private boolean tabBranch, changed;
                    @Override public void visitFieldInsn(int opcode, String owner, String field, String desc) {
                        super.visitFieldInsn(opcode, owner, field, desc);
                        if (opcode == Opcodes.GETSTATIC && owner.equals("dev/lumaglass/DiffusionSource") && field.equals("TabBar")) tabBranch = true;
                    }
                    @Override public void visitVarInsn(int opcode, int slot) {
                        if (tabBranch && !changed && opcode == Opcodes.FSTORE && slot == 6) {
                            super.visitVarInsn(Opcodes.ALOAD, 1);
                            super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "dev/lumaglass/GlassStyle", "getTint", "()F", false);
                            super.visitInsn(Opcodes.FCONST_2);
                            super.visitInsn(Opcodes.FMUL);
                            super.visitLdcInsn(.0001f);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Math", "max", "(FF)F", false);
                            super.visitInsn(Opcodes.FCONST_1);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Math", "min", "(FF)F", false);
                            super.visitInsn(Opcodes.FMUL);
                            changed = true;
                            patches++;
                        }
                        super.visitVarInsn(opcode, slot);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
    private static byte[] patchControls(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, desc, signature, exceptions);
                if (!name.equals("UISwitch") || !desc.contains("Ldev/lumaglass/uikit/UISwitchStyle;")) return delegate;
                return new MethodVisitor(Opcodes.ASM9, delegate) {
                    @Override public void visitLdcInsn(Object value) {
                        if (value instanceof Long color && (color == 0xff30d158L || color == 0xff34c759L)) {
                            super.visitInsn(color == 0xff30d158L ? Opcodes.ICONST_1 : Opcodes.ICONST_0);
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, TRACK_BRIDGE, "argb", "(Z)J", false);
                            switchColorPatches++;
                        } else super.visitLdcInsn(value);
                    }
                    @Override public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
                        if (opcode == Opcodes.INVOKESTATIC && owner.equals("androidx/compose/ui/draw/ShadowKt")) {
                            if (name.equals("dropShadow") && desc.equals("(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;Landroidx/compose/ui/graphics/shadow/Shadow;)Landroidx/compose/ui/Modifier;")) {
                                super.visitInsn(Opcodes.POP); super.visitInsn(Opcodes.POP);
                                shadowPatches++; return;
                            }
                            if (name.equals("shadow-s4CzXII$default") && desc.equals("(Landroidx/compose/ui/Modifier;FLandroidx/compose/ui/graphics/Shape;ZJJILjava/lang/Object;)Landroidx/compose/ui/Modifier;")) {
                                super.visitInsn(Opcodes.POP); super.visitInsn(Opcodes.POP);
                                super.visitInsn(Opcodes.POP2); super.visitInsn(Opcodes.POP2);
                                super.visitInsn(Opcodes.POP); super.visitInsn(Opcodes.POP); super.visitInsn(Opcodes.POP);
                                shadowPatches++; return;
                            }
                        }
                        super.visitMethodInsn(opcode, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
    private static byte[] patchFields(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, desc, signature, exceptions);
                if (!name.equals("ProgressTrack")) return delegate;
                return new MethodVisitor(Opcodes.ASM9, delegate) {
                    @Override public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
                        if (opcode == Opcodes.INVOKESTATIC && owner.equals("dev/lumaglass/uikit/FieldsKt") && name.equals("accentBlue") && desc.equals("(Z)J")) {
                            super.visitMethodInsn(opcode, TRACK_BRIDGE, "packed", desc, false);
                            sliderColorPatches++; return;
                        }
                        super.visitMethodInsn(opcode, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
    private static byte[] transformZip(byte[] input, boolean jar) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(input));
             ZipOutputStream out = new ZipOutputStream(bytes)) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                byte[] data = in.readAllBytes();
                if (jar && !ui && entry.getName().equals(TARGET)) data = patch(data);
                if (jar && ui && entry.getName().equals("dev/lumaglass/uikit/ControlsKt.class")) data = patchControls(data);
                if (jar && ui && entry.getName().equals("dev/lumaglass/uikit/FieldsKt.class")) data = patchFields(data);
                if (!jar && entry.getName().equals("classes.jar")) data = transformZip(data, true);
                ZipEntry clean = new ZipEntry(entry.getName());
                clean.setTime(0);
                out.putNextEntry(clean);
                out.write(data);
                out.closeEntry();
            }
        }
        return bytes.toByteArray();
    }
    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]), output = Path.of(args[1]);
        if (input.toAbsolutePath().normalize().equals(output.toAbsolutePath().normalize())) throw new IllegalArgumentException("Keep original AAR unchanged");
        byte[] source = Files.readAllBytes(input);
        String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source));
        ui = digest.equals(UI_ORIGINAL);
        if (!ui && !digest.equals(ORIGINAL)) throw new IllegalArgumentException("Unexpected local Kesu AAR");
        byte[] result = transformZip(source, false);
        if (ui) {
            if (shadowPatches != 2 || switchColorPatches != 2 || sliderColorPatches != 1)
                throw new IllegalStateException("Unexpected UI call sites: " + shadowPatches + "/" + switchColorPatches + "/" + sliderColorPatches);
        } else if (patches != 1) throw new IllegalStateException("Expected one TabBar profile patch; got " + patches);
        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.write(output, result);
        System.out.println((ui ? "Two switch shadows and three track-color call sites adjusted. SHA-256 " : "One tab-bar blur profile adjusted. SHA-256 ") +
            HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(result)));
    }
}
