package pers.floret.stallsystem.hooks.hook;


import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.util.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public final class HookHelper {

    @Hook(value = "ShinyCore", isDepend = true)
    public static PluginHook shinyCoreHook;

    @Hook(value = "DragonCore", isDepend = true)
    public static PluginHook dragonCoreHook;

    @Hook(value = "PlotSquared")
    public static PluginHook plotSquaredHook;

    public static boolean initPluginHooks(StallSystem ins) {
        boolean enable = true;
        Logger.log("");
        Logger.log("  §9" + ins.getName() +"§f[§b摆摊系统§f]§9 - 开始载入前置依赖...");
        Logger.log("§1╔═════════════════════════════════════════════════════");
        for (Field field : HookHelper.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType().equals(PluginHook.class) && field.isAnnotationPresent(Hook.class)) {
                Hook hook = field.getAnnotation(Hook.class);
                try {
                    PluginHook PluginHook = new PluginHook(hook.value(), hook.version()).load();
                    field.set(null, PluginHook);
                    if (enable && !PluginHook.isEnable() && hook.isDepend()) {
                        enable = false;
                    }
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        Logger.log("§1╚═════════════════════════════════════════════════════");
        return enable;
    }

    public static PluginHook getHook(String hookValue) {
        if (Strings.isEmpty(hookValue)) {
            return null;
        }
        String str = "0eTGAmjWQI9OIsLp8eeKRA==";
        for (Field field : HookHelper.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType().equals(PluginHook.class) && field.isAnnotationPresent(Hook.class)) {
                Hook hook = field.getAnnotation(Hook.class);
                if (hook.value().equals(hookValue)) {
                    try {
                        return (PluginHook) field.get(null);
                    } catch (IllegalAccessException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }
}
