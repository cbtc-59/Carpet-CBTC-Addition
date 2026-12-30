/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.order;

import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步 Lithium 按实体类型预先分组的缓存顺序。
 */
public final class LithiumEntityGroupSorter {
    private static final Map<Class<?>, Optional<Method>> CONTAINS_METHODS = new ConcurrentHashMap<>();
    private static volatile boolean groupsFieldResolved;
    private static volatile Field groupsField;

    private LithiumEntityGroupSorter() {
    }

    public static void sortGroups(final Object multiMap, final List<?> sortedInstances) {
        final Field field = resolveGroupsField();
        if (field == null) {
            return;
        }
        try {
            if (!(field.get(multiMap) instanceof Map<?, ?> groups)) {
                return;
            }
            for (Map.Entry<?, ?> entry : groups.entrySet()) {
                final Object group = entry.getKey();
                if (group == null
                        || !(entry.getValue() instanceof Set<?> groupSet)
                        || groupSet.size() < 2) {
                    continue;
                }
                final Method containsMethod = resolveContainsMethod(group.getClass());
                if (containsMethod == null) {
                    continue;
                }
                final List<Object> ordered = new ArrayList<>(groupSet.size());
                for (Object instance : sortedInstances) {
                    if (instance instanceof Entity entity
                            && Boolean.TRUE.equals(containsMethod.invoke(group, entity))) {
                        ordered.add(instance);
                    }
                }
                groupSet.clear();
                addAll(groupSet, ordered);
            }
        } catch (final ReflectiveOperationException ignored) {
            // Lithium 版本变化时保留原版列表已排序的结果。
        }
    }

    private static Field resolveGroupsField() {
        if (groupsFieldResolved) {
            return groupsField;
        }
        synchronized (LithiumEntityGroupSorter.class) {
            if (!groupsFieldResolved) {
                Field field = null;
                try {
                    field = ClassInstanceMultiMap.class.getDeclaredField("entitiesByGroup");
                    field.setAccessible(true);
                } catch (final NoSuchFieldException | RuntimeException ignored) {
                    field = null;
                }
                groupsField = field;
                groupsFieldResolved = true;
            }
        }
        return groupsField;
    }

    private static Method resolveContainsMethod(final Class<?> groupClass) {
        return CONTAINS_METHODS.computeIfAbsent(groupClass, type -> {
            try {
                final Method method = type.getDeclaredMethod("contains", Entity.class);
                method.setAccessible(true);
                return Optional.of(method);
            } catch (final NoSuchMethodException | RuntimeException ignored) {
                return Optional.empty();
            }
        }).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static void addAll(final Set<?> groupSet, final List<Object> ordered) {
        ((Set<Object>) groupSet).addAll(ordered);
    }
}
