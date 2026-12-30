package io.izzel.arclight.common.mod.util.remapper.patcher.integrated;

import io.izzel.arclight.api.PluginPatcher;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/*
 * This can be useful, so look at what I've found!
 */
public class IntegratedPatcher implements PluginPatcher {

    private static final Map<String, BiConsumer<ClassNode, ClassRepo>> SPECIFIC = new HashMap<>() {};
    private static final List<BiConsumer<ClassNode, ClassRepo>> GENERAL = new ArrayList<>();

    static {
        // Handle WorldEdit reflective using NMS
        // Their naming mapping is behind the version, syncing manually
        SPECIFIC.put("com/sk89q/worldedit/bukkit/adapter/impl/v1_21/StaticRefraction", WorldEdit::handleStaticRefraction);
        SPECIFIC.put("com/sk89q/worldedit/bukkit/adapter/impl/v1_21/PaperweightAdapter", WorldEdit::handleBukkitAdapter);
        SPECIFIC.put("com/earth2me/essentials/RandomTeleport", IntegratedPatcher::patchEssentialsRandomTeleport);
    }

    private static void patchEssentialsRandomTeleport(ClassNode node, ClassRepo classRepo) {
        // EssentialsX targets the newer Biome interface; Bukkit 1.21.1 still uses an enum.
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call
                    && call.getOpcode() == Opcodes.INVOKEINTERFACE
                    && call.owner.equals("org/bukkit/block/Biome")
                    && call.name.equals("getKey")
                    && call.desc.equals("()Lorg/bukkit/NamespacedKey;")) {
                    call.setOpcode(Opcodes.INVOKEVIRTUAL);
                    call.itf = false;
                }
            }
        }
    }

    @Override
    public String version() {
        String implVersion = this.getClass().getPackage().getImplementationVersion();
        StringBuilder sb = new StringBuilder();
        if (implVersion != null) {
            sb.append("version=").append(implVersion);
        }
        sb.append(" patchers=[");
        sb.append("WorldEdit 1.21.1 4");
        sb.append(", EssentialsX Biome 1");
        sb.append("]");
        return sb.toString();
    }

    @Override
    public void handleClass(ClassNode node, ClassRepo classRepo) {
        BiConsumer<ClassNode, ClassRepo> consumer = SPECIFIC.get(node.name);
        if (consumer != null) {
            consumer.accept(node, classRepo);
        } else {
            for (BiConsumer<ClassNode, ClassRepo> general : GENERAL) {
                general.accept(node, classRepo);
            }
        }
    }
}
