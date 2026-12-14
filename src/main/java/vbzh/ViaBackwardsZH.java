package vbzh;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viabackwards.api.BackwardsProtocol;
import com.viaversion.viabackwards.api.data.BackwardsMappingData;
import com.viaversion.viabackwards.api.data.MappedItem;
import com.viaversion.viabackwards.api.data.MappedLegacyBlockItem;
import com.viaversion.viabackwards.api.data.TranslatableMappings;
import com.viaversion.viabackwards.api.entities.storage.EntityReplacement;
import com.viaversion.viabackwards.api.rewriters.EnchantmentRewriter;
import com.viaversion.viabackwards.api.rewriters.EntityRewriterBase;
import com.viaversion.viabackwards.api.rewriters.LegacyBlockItemRewriter;
import com.viaversion.viabackwards.api.rewriters.LegacyEnchantmentRewriter;
import com.viaversion.viabackwards.protocol.v1_12to1_11_1.data.BlockColors1_11_1;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.libs.gson.JsonObject;
import com.viaversion.viaversion.libs.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.bukkit.plugin.java.JavaPlugin;

public final class ViaBackwardsZH extends JavaPlugin {
    @Override
    public void onEnable() {
        try {
            getLogger().info(apply());
        } catch (IOException | ReflectiveOperationException e) {
            throw new IllegalStateException("无法加载简体中文映射，请检查 ViaBackwards 版本", e);
        }
    }

    static String apply() throws IOException, ReflectiveOperationException {
        JsonObject lang;
        try (var reader = new InputStreamReader(ViaBackwardsZH.class.getResourceAsStream("/vbzh/zh_cn.json"), StandardCharsets.UTF_8)) {
            lang = JsonParser.parseReader(reader).getAsJsonObject();
        }
        var manager = Via.getManager().getProtocolManager();
        var protocols = manager.getProtocols().stream().filter(p -> p instanceof BackwardsProtocol).toList();
        if (protocols.isEmpty()) throw new IllegalStateException("ViaBackwards 协议尚未注册");
        for (var protocol : protocols) manager.completeMappingDataLoading(protocol.getClass());

        var entities = field(EntityRewriterBase.class, "entityDataMappings");
        var key = field(EntityReplacement.class, "translateKey");
        var fallback = field(EntityReplacement.class, "fallbackName");
        var legacyItems = field(LegacyBlockItemRewriter.class, "itemReplacements");
        var legacyName = field(MappedLegacyBlockItem.class, "name");
        var colors = (String[]) field(BlockColors1_11_1.class, "COLORS").get(null);
        var enchants = field(BackwardsMappingData.class, "enchantmentNames");
        var names = lang.getAsJsonObject("names");
        var legacy = lang.getAsJsonObject("legacy");
        var enchantNames = lang.getAsJsonObject("enchants");
        int messages = 0, items = 0, mobs = 0, enchantments = 0;
        for (var section : lang.getAsJsonObject("messages").entrySet()) {
            var map = TranslatableMappings.getTranslatableMappings(section.getKey());
            if (map == null) continue;
            for (var text : section.getValue().getAsJsonObject().entrySet()) {
                map.put(text.getKey(), text.getValue().getAsString());
                messages++;
            }
        }
        for (var protocol : protocols) {
            var data = ((BackwardsProtocol<?, ?, ?, ?>) protocol).getMappingData();
            if (data != null) {
                enchantments += translateEnchantments(enchants.get(data), enchantNames);
                var mapped = data.getBackwardsItemMappings();
                if (mapped != null) {
                    for (var entry : mapped.int2ObjectEntrySet()) {
                        var old = entry.getValue();
                        String id = ((CompoundTag) old.tagName()).getString("translate");
                        if (!names.has(id)) continue;
                        String cn = names.get(id).getAsString();
                        entry.setValue(new MappedItem(old.id(), id.substring("vb.item.".length()), cn, old.customModelData()));
                        items++;
                    }
                }
            }
            if (protocol.getEntityRewriter() instanceof EntityRewriterBase<?, ?> rewriter) {
                for (Object mob : ((Map<?, ?>) entities.get(rewriter)).values()) {
                    var text = names.get((String) key.get(mob));
                    if (text == null) continue;
                    fallback.set(mob, text.getAsString());
                    mobs++;
                }
            }
            var rewriter = protocol.getItemRewriter();
            if (rewriter == null) continue;
            if (rewriter instanceof LegacyBlockItemRewriter<?, ?, ?>) {
                for (Object item : ((Map<?, ?>) legacyItems.get(rewriter)).values()) {
                    var text = legacy.get(((MappedLegacyBlockItem) item).getName());
                    if (text == null) continue;
                    legacyName.set(item, text.getAsString());
                    items++;
                }
            }
            for (Field f : rewriter.getClass().getDeclaredFields()) {
                if (f.getType() == EnchantmentRewriter.class || f.getType() == LegacyEnchantmentRewriter.class) {
                    f.setAccessible(true);
                    enchantments += translateEnchantments(field(f.getType(), "enchantmentMappings").get(f.get(rewriter)), enchantNames);
                } else if (f.getName().equals("enchantmentMappings") && f.getType() == Map.class) {
                    f.setAccessible(true);
                    enchantments += translateEnchantments(f.get(rewriter), enchantNames);
                }
            }
        }
        for (int i = 0; i < colors.length; i++) colors[i] = lang.getAsJsonArray("colors").get(i).getAsString();
        return "简体中文已启用：%d 条文本，%d 项物品，%d 项实体，%d 项附魔。".formatted(messages, items, mobs, enchantments);
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    @SuppressWarnings("unchecked")
    private static int translateEnchantments(Object table, JsonObject names) {
        if (table == null) return 0;
        int count = 0;
        for (var entry : ((Map<?, String>) table).entrySet()) {
            var name = names.get(entry.getValue());
            if (name == null) continue;
            entry.setValue(name.getAsString());
            count++;
        }
        return count;
    }
}
