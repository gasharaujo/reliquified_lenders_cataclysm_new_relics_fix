package dev.codex.rlcnrf.legacy;

import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.AbilityStatData;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Bridges individual ability levels on older Relics and automatic progression on current Relics. */
final class LegacyAbilityProgression {
    private static final Method LEVEL = find(AbilityData.class, "getLevel");
    private static final Method MAX_LEVEL = find(AbilityData.class, "isMaxLevel");
    private static final Method MAY_UPGRADE = find(AbilityData.class, "mayUpgrade");
    private static final Method MAY_RESET = find(AbilityData.class, "mayReset");
    private static final Method UPGRADE_ENABLED = find(AbilityData.class, "isUpgradeEnabled");
    private static final Method RESET_ENABLED = find(AbilityData.class, "isResetEnabled");
    private static final Method STAT_FOR_LEVEL = find(AbilityStatData.class, "getValueForLevel", int.class);

    private LegacyAbilityProgression() {
    }

    static int level(AbilityData data) {
        if (LEVEL != null) {
            return (int) invoke(LEVEL, data);
        }
        return (int) Math.floor(data.getOverallProgress() * data.getTemplate().getInitialMaxLevel());
    }

    static boolean isMaxLevel(AbilityData data) {
        if (MAX_LEVEL != null) {
            return (boolean) invoke(MAX_LEVEL, data);
        }
        return data.getOverallProgress() >= 1;
    }

    // Relics 0.12.13 removed the independent ability upgrades and resets.
    static boolean mayUpgrade(AbilityData data) {
        return MAY_UPGRADE != null && (boolean) invoke(MAY_UPGRADE, data);
    }

    static boolean mayReset(AbilityData data) {
        return MAY_RESET != null && (boolean) invoke(MAY_RESET, data);
    }

    static boolean isUpgradeEnabled(AbilityData data) {
        return UPGRADE_ENABLED != null && (boolean) invoke(UPGRADE_ENABLED, data);
    }

    static boolean isResetEnabled(AbilityData data) {
        return RESET_ENABLED != null && (boolean) invoke(RESET_ENABLED, data);
    }

    static double statValue(AbilityStatData stat, int level) {
        if (STAT_FOR_LEVEL != null) {
            return (double) invoke(STAT_FOR_LEVEL, stat, level);
        }
        int maxLevel = stat.getAbilityData().getTemplate().getInitialMaxLevel();
        double progress = maxLevel > 0 ? Math.clamp((double) level / maxLevel, 0, 1) : 0;
        return stat.getValueForOverallProgress(progress);
    }

    private static Method find(Class<?> owner, String name, Class<?>... arguments) {
        try {
            return owner.getMethod(name, arguments);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static Object invoke(Method method, Object target, Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException error) {
            if (error.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (error.getCause() instanceof Error failure) {
                throw failure;
            }
            throw new IllegalStateException(method.toString(), error.getCause());
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(method.toString(), error);
        }
    }
}
