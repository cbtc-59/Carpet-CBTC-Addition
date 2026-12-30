/*
 * Copyright (c) 2026 cbtc-59
 * Released under the MIT License.
 */

package io.github.cbtc_59.carpetcbtcadditions.mixin;

import io.github.cbtc_59.carpetcbtcadditions.order.ClassInstanceMultiMapOrderAccess;
import io.github.cbtc_59.carpetcbtcadditions.order.LithiumEntityGroupSorter;
import net.minecraft.util.ClassInstanceMultiMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Mixin(ClassInstanceMultiMap.class)
public abstract class ClassInstanceMultiMapMixin<T> implements ClassInstanceMultiMapOrderAccess {
    @Shadow
    @Final
    private Map<Class<?>, List<T>> byClass;

    @Shadow
    @Final
    private List<T> allInstances;

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void cbtc$sortByCollectionOrder(final Comparator<Object> comparator) {
        if (this.allInstances.size() < 2) {
            return;
        }
        boolean sorted = true;
        for (int index = 1; index < this.allInstances.size(); index++) {
            if (comparator.compare(this.allInstances.get(index - 1), this.allInstances.get(index)) > 0) {
                sorted = false;
                break;
            }
        }
        if (sorted) {
            return;
        }
        final Comparator rawComparator = comparator;
        this.allInstances.sort(rawComparator);
        for (List<T> list : this.byClass.values()) {
            if (list != this.allInstances) {
                list.sort(rawComparator);
            }
        }
        LithiumEntityGroupSorter.sortGroups(this, this.allInstances);
    }
}
