package com.figurean_creations.byt3.mixin.docs;

import com.figurean_creations.byt3.Byt3Enums;
import com.figurean_creations.byt3.Byt3Util;
import org.figuramc.figura.lua.docs.FiguraListDocs;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sun.misc.Unsafe;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;

@Mixin(targets = {"org.figuramc.figura.lua.docs.FiguraListDocs$ListDoc"}, remap = false)
@Unique
public class FiguraListDocsMixin {
    @Unique private static sun.misc.Unsafe byt3$unsafe;
    static {
        // Source - https://stackoverflow.com/a/54030092
        // Posted by user3408531, modified by community. See post 'Timeline' for change history
        // Retrieved 2026-07-04, License - CC BY-SA 4.0

        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            byt3$unsafe = (Unsafe) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    // doesnt work; mixin says it cant find $VALUES
//    @Shadow
//    @Final
//    @Mutable
//    private static Object $VALUES;

    @Unique
    private static List<Object> byt3$fakeValues = new ArrayList<>();
    @Unique
    private static HashMap<String, Object> byt3$quickFakeValuesLookup = new HashMap<>();
    @Unique
    private static Class<?> byt3$class = null;

    // kill me please this is hell
    @Unique
    private static void byt3$addToDocs(String $NAME, Supplier<Object> supplier, String name, String id, int split) throws Throwable {
        if (byt3$class == null) {
            for (Class<?> maybe : FiguraListDocs.class.getDeclaredClasses()) {
                if (maybe.getSimpleName().equals("ListDoc")) {
                    byt3$class = maybe;
                }
            }
        }
        if (byt3$class == null) throw new AssertionError("Could not find ListDoc enum class!");

        Field f = byt3$class.getDeclaredField("$VALUES");
        Byt3Util.Devlog("Get got");
        f.setAccessible(true);
        Byt3Util.Devlog("Accessible");

        Object base = byt3$unsafe.staticFieldBase(f);
        Byt3Util.Devlog("Base {}", base);
        long offset = byt3$unsafe.staticFieldOffset(f);
        Byt3Util.Devlog("Offset {}", offset);

        f.setAccessible(true);
        // errors HERE lmao VVVV
        // Caused by: java.lang.IllegalArgumentException: Can not get static final [Lorg.figuramc.figura.lua.docs.FiguraListDocs$ListDoc; field org.figuramc.figura.lua.docs.FiguraListDocs$ListDoc.$VALUES
        // curiously, only happens on the second pass
        Object values = f.get(null); // Object -> ListDoc[]
        Byt3Util.Devlog("Values");

        Object[] values2 = (Object[])values; // Object[] -> ListDoc[]
        ArrayList<Object> list = new ArrayList<>(Arrays.stream(values2).toList());
        var last = list.get(list.size() - 1);
        var castedLast = byt3$class.cast(last);
        var ordinal = (int)byt3$class.getMethod("ordinal").invoke(castedLast);
        int nextOrdinal = ordinal + byt3$fakeValues.size() + 1;
        var constr = MethodHandles.lookup().unreflectConstructor(
                byt3$class.getDeclaredConstructor(String.class, int.class,
                        Supplier.class, String.class, String.class, int.class));
        var instance = constr.invoke($NAME, nextOrdinal, supplier, name, id, split);
        list.add(instance);

        var arr = Array.newInstance(byt3$class, list.size());
        for (int i = 0; i < list.size(); i++) {
            Array.set(arr, i, list.get(i));
        }

        byt3$unsafe.putObject(base, offset, arr);
//        byt3$fakeValues.add(instance);
//        byt3$quickFakeValuesLookup.put($NAME.toLowerCase(), instance);
    }

//    @Inject(method = "values", at = @At("RETURN"), cancellable = true)
//    private static void byt3$ihatethis(CallbackInfoReturnable<Object[]> cir) {
//        ArrayList<Object> list = new ArrayList<>(Arrays.asList(cir.getReturnValue()));
//        for (var value : byt3$fakeValues) {
//            list.add(byt3$class.cast(value));
//        }
//        Object[] ret = (Object[])Array.newInstance(byt3$class, list.size());
//        System.arraycopy(list.toArray(), 0, ret, 0, list.size());
//        cir.setReturnValue(ret);
//    }
//
//    @Inject(method = "valueOf", at = @At("HEAD"), cancellable = true)
//    private static void byt3$ihatethis2(String name, CallbackInfoReturnable<Object> cir) {
//        if (byt3$quickFakeValuesLookup.containsKey(name.toLowerCase(Locale.ROOT)))
//            cir.setReturnValue(byt3$quickFakeValuesLookup.get(name.toLowerCase(Locale.ROOT)));
//    }

    static {
        try {
            byt3$addToDocs("BYT3_GUI_ELEMENT", () -> {
                var ret = new LinkedHashSet<String>();
                for (var value : Byt3Enums.GUI_ELEMENT.values())
                    ret.add(value.name());
                return ret;
            }, "Byt3GUIElement", "byt3_gui_element", 1);
            byt3$addToDocs("BYT3_FORMAT_LEVEL", () -> {
                var ret = new LinkedHashSet<String>();
                for (var value : Byt3Enums.FORMAT_LEVEL.values())
                    ret.add(value.name());
                return ret;
            }, "Byt3FormatLevel", "byt3_format_level", 1);
            byt3$addToDocs("BYT3_VR_BODY_PART", () -> {
                var ret = new LinkedHashSet<String>();
                for (var value : Byt3Enums.VR_BODY_PART.values())
                    ret.add(value.name());
                return ret;
            }, "Byt3VRBodyPart", "byt3_vr_body_part", 1);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
