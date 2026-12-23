package com.ivomens.mcheli.golden.content;

import com.ivomens.mcheli.compat.Stacks;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Writes every field of a content object, recursively, as sorted {@code path = value} lines.
 * <p>
 * The dump survived the rewrite of the info classes: the content types they adapted are dumped through
 * {@link LegacyViews}, which lists today's values under the old field names, and the run-time part classes
 * that moved are written under their old class names ({@link #LEGACY_CLASS_NAMES}). Any value that changed
 * shows up as a one-line diff. Floats and doubles use {@link Float#toString}/{@link Double#toString}, so the
 * text round-trips exactly. Collections without an order (hash sets and maps) are sorted.
 * <p>
 * Objects of our own classes are walked field by field; Minecraft and JDK value types are written
 * with a stable text form. Anything else is written as its class name, so an identity hash never
 * makes a dump differ between runs.
 */
public final class InfoDump {

    private static final String OWN_PACKAGE = "com.ivomens.mcheli.";
    private static final String AIRCRAFT_INFO = "com.ivomens.mcheli.aircraft.AircraftInfo$";
    /** Run-time classes of the content rewrite, by the class they were before it. */
    private static final Map<String, String> LEGACY_CLASS_NAMES = legacyClassNames();
    /** Enums renamed by the content rewrite, by their old simple name. */
    private static final Map<String, String> LEGACY_ENUM_NAMES = Map.of("HitBoxType", "EnumBoundingBoxType");

    private final Map<String, String> lines = new TreeMap<>(InfoDump::comparePaths);
    /** Objects on the path being written, to cut reference cycles (a part pointing back at its info). */
    private final Set<Object> path = Collections.newSetFromMap(new IdentityHashMap<>());

    private InfoDump() {
    }

    /** The dump of one object: one {@code path = value} line per leaf, sorted by path. */
    public static String of(Object root) {
        InfoDump dump = new InfoDump();
        dump.write("", root);
        StringBuilder text = new StringBuilder();
        dump.lines.forEach((key, value) -> text.append(key).append(" = ").append(value).append('\n'));
        return text.toString();
    }

    private void write(String name, Object value) {
        if (value == null) {
            this.lines.put(name, "null");
            return;
        }
        String simple = simpleValue(value);
        if (simple != null) {
            this.lines.put(name, simple);
            return;
        }
        if (!this.path.add(value)) {
            this.lines.put(name, "<cycle " + value.getClass().getSimpleName() + ">");
            return;
        }
        try {
            writeComposite(name, value);
        } finally {
            this.path.remove(value);
        }
    }

    private void writeComposite(String name, Object value) {
        if (value.getClass().isArray()) {
            writeElements(name, arrayElements(value));
        } else if (value instanceof List<?> list) {
            writeElements(name, list);
        } else if (value instanceof Collection<?> collection) {
            writeElements(name, sortedByText(collection));
        } else if (value instanceof Map<?, ?> map) {
            writeMap(name, map);
        } else if (value instanceof LegacyObject legacy) {
            writeLegacy(name, legacy);
        } else if (value.getClass().getName().startsWith(OWN_PACKAGE)) {
            writeFields(name, value);
        } else {
            this.lines.put(name, "<" + value.getClass().getName() + ">");
        }
    }

    private void writeElements(String name, List<?> elements) {
        this.lines.put(name + ".size", Integer.toString(elements.size()));
        for (int i = 0; i < elements.size(); i++) {
            write(name + "[" + i + "]", elements.get(i));
        }
    }

    private void writeMap(String name, Map<?, ?> map) {
        this.lines.put(name + ".size", Integer.toString(map.size()));
        Map<String, Object> sorted = new TreeMap<>();
        map.forEach((key, value) -> sorted.put(String.valueOf(simpleOrClass(key)), value));
        sorted.forEach((key, value) -> write(name + "{" + key + "}", value));
    }

    private void writeFields(String name, Object value) {
        String prefix = name.isEmpty() ? "" : name + ".";
        String className = value.getClass().getName();
        this.lines.put(prefix + "@class", LEGACY_CLASS_NAMES.getOrDefault(className, className));
        for (Field field : instanceFields(value.getClass())) {
            write(prefix + field.getName(), read(field, value));
        }
    }

    private void writeLegacy(String name, LegacyObject legacy) {
        String prefix = name.isEmpty() ? "" : name + ".";
        this.lines.put(prefix + "@class", legacy.className());
        legacy.fields().forEach((field, value) -> write(prefix + field, value));
        if (legacy.rawLines() != null) {
            legacy.rawLines().write(prefix, this.lines::put);
        }
    }

    private static Map<String, String> legacyClassNames() {
        Map<String, String> names = new TreeMap<>();
        for (String part : List.of("Camera", "CameraPosition", "Canopy", "Chaff", "CrawlerTrack", "CrawlerTrackPrm",
                "DrawnPart", "Flare", "Hatch", "LandingGear", "PartWeapon", "PartWeaponChild", "PartWheel",
                "ParticleSplash", "RepellingHook", "RideRack", "RotPart", "SearchLight", "Throttle", "TrackRoller",
                "Weapon", "WeaponBay", "WeaponSet", "Wheel")) {
            names.put("com.ivomens.mcheli.aircraft.VehicleParts$" + part, AIRCRAFT_INFO + part);
        }
        names.put("com.ivomens.mcheli.aircraft.VehicleParts$HeliRotor", "com.ivomens.mcheli.helicopter.HelicopterInfo$Rotor");
        names.put("com.ivomens.mcheli.aircraft.VehicleParts$Propeller", "com.ivomens.mcheli.plane.AbstractPlaneInfo$Rotor");
        for (String part : List.of("Blade", "Pylon", "Wing")) {
            names.put("com.ivomens.mcheli.aircraft.VehicleParts$" + part, "com.ivomens.mcheli.plane.AbstractPlaneInfo$" + part);
        }
        names.put("com.ivomens.mcheli.aircraft.VehicleParts$ExhaustFlame", "com.ivomens.mcheli.plane.PlaneInfo$ExhaustFlame");
        names.put("com.ivomens.mcheli.aircraft.VehicleParts$VPart", "com.ivomens.mcheli.vehicle.VehicleInfo$VPart");
        names.put("com.ivomens.mcheli.combat.weapon.WeaponSpec$MuzzleFlash", "com.ivomens.mcheli.combat.weapon.WeaponInfo$MuzzleFlash");
        return Map.copyOf(names);
    }

    /**
     * Non-static, non-synthetic fields of the class and its superclasses. Transient fields are run-time
     * plumbing (listeners), not content, and are left out.
     */
    private static List<Field> instanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && !Modifier.isTransient(field.getModifiers())
                        && !field.isSynthetic()) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
        }
        // A field hidden by a subclass field of the same name keeps both; the owner tells them apart.
        fields.sort(Comparator.comparing(Field::getName));
        return fields;
    }

    private static Object read(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A stable one-line form for value types, or null for objects that need walking. */
    private static String simpleValue(Object value) {
        if (value instanceof String s) {
            return quote(s);
        } else if (value instanceof Float f) {
            return Float.toString(f);
        } else if (value instanceof Double d) {
            return Double.toString(d);
        } else if (value instanceof Number n) {
            return n.toString();
        } else if (value instanceof Boolean b) {
            return b.toString();
        } else if (value instanceof Character c) {
            return quote(c.toString());
        } else if (value instanceof Enum<?> e) {
            return LEGACY_ENUM_NAMES.getOrDefault(e.getDeclaringClass().getSimpleName(),
                    e.getDeclaringClass().getSimpleName()) + "." + e.name();
        } else if (value instanceof LegacyObject.Text text) {
            return text.text();
        } else if (value instanceof Class<?> c) {
            return "class " + c.getName();
        } else if (value instanceof ResourceLocation location) {
            return location.toString();
        } else if (value instanceof ResourceKey<?> key) {
            return key.location().toString();
        } else if (value instanceof Holder<?> holder) {
            return holder.unwrapKey().map(key -> key.location().toString()).orElse("<direct holder>");
        } else if (value instanceof SoundEvent sound) {
            return "sound " + sound.getLocation();
        } else if (value instanceof Item item) {
            return "item " + BuiltInRegistries.ITEM.getKey(item);
        } else if (value instanceof Block block) {
            return "block " + BuiltInRegistries.BLOCK.getKey(block);
        } else if (value instanceof MobEffectInstance effect) {
            return effect.toString();
        } else if (value instanceof Vec3 v) {
            return "(" + v.x + ", " + v.y + ", " + v.z + ")";
        } else if (value instanceof Vec2 v) {
            return "(" + v.x + ", " + v.y + ")";
        } else if (value instanceof Vec3i v) {
            return "(" + v.getX() + ", " + v.getY() + ", " + v.getZ() + ")";
        } else if (value instanceof Vector3f v) {
            return "(" + v.x + ", " + v.y + ", " + v.z + ")";
        } else if (value instanceof ItemStack stack) {
            String item = stack.getCount() + " " + BuiltInRegistries.ITEM.getKey(stack.getItem());
            // a stack with more than its item and count (components on 1.21.1, a tag on 1.20.1) as it is saved
            return ItemStack.matches(stack, new ItemStack(stack.getItem(), stack.getCount())) ? item : item + " "
                    + Stacks.save(stack, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY),
                            new CompoundTag());
        } else if (value instanceof Quaternionf q) {
            return "(" + q.x + ", " + q.y + ", " + q.z + ", " + q.w + ")";
        } else if (value instanceof AABB box) {
            return "[" + box.minX + ", " + box.minY + ", " + box.minZ + " -> "
                    + box.maxX + ", " + box.maxY + ", " + box.maxZ + "]";
        }
        return null;
    }

    private static Object simpleOrClass(Object value) {
        String simple = value == null ? "null" : simpleValue(value);
        return simple != null ? simple : value.getClass().getName();
    }

    static String quote(String s) {
        return '"' + s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t") + '"';
    }

    private static List<Object> arrayElements(Object array) {
        int length = Array.getLength(array);
        List<Object> elements = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            elements.add(Array.get(array, i));
        }
        return elements;
    }

    private static List<Object> sortedByText(Collection<?> collection) {
        List<Object> elements = new ArrayList<>(collection);
        elements.sort(Comparator.comparing(element -> String.valueOf(simpleOrClass(element))));
        return elements;
    }

    /** Orders paths so that list indices sort numerically ({@code [2]} before {@code [10]}). */
    private static int comparePaths(String a, String b) {
        int i = 0;
        int j = 0;
        while (i < a.length() && j < b.length()) {
            char ca = a.charAt(i);
            char cb = b.charAt(j);
            if (Character.isDigit(ca) && Character.isDigit(cb)) {
                int endA = digitsEnd(a, i);
                int endB = digitsEnd(b, j);
                int byNumber = Long.compare(Long.parseLong(a.substring(i, endA)), Long.parseLong(b.substring(j, endB)));
                if (byNumber != 0) {
                    return byNumber;
                }
                i = endA;
                j = endB;
            } else {
                if (ca != cb) {
                    return Character.compare(ca, cb);
                }
                i++;
                j++;
            }
        }
        int byLength = Integer.compare(a.length() - i, b.length() - j);
        return byLength != 0 ? byLength : a.compareTo(b);
    }

    private static int digitsEnd(String s, int start) {
        int end = start;
        while (end < s.length() && Character.isDigit(s.charAt(end)) && end - start < 18) {
            end++;
        }
        return end;
    }
}
