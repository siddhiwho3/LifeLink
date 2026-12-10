package com.lifelink.utilities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * GENERIC helper methods used across services.
 * The type parameters let the same code work for Donors, BloodUnits, Requests ...
 */
public final class CollectionUtils {

    private CollectionUtils() { }

    /** Returns a new list with only the items matching the predicate (uses an Iterator). */
    public static <T> List<T> filter(Collection<T> items, Predicate<? super T> condition) {
        List<T> result = new ArrayList<>();
        Iterator<T> it = items.iterator();
        while (it.hasNext()) {
            T item = it.next();
            if (condition.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /** Removes matching items in-place using Iterator.remove() (safe during traversal). */
    public static <T> int removeIf(Collection<T> items, Predicate<? super T> condition) {
        int removed = 0;
        Iterator<T> it = items.iterator();
        while (it.hasNext()) {
            if (condition.test(it.next())) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    /** Counts items per key, preserving first-seen key order. */
    public static <T, K> Map<K, Integer> countBy(Collection<T> items, Function<? super T, ? extends K> keyFn) {
        Map<K, Integer> counts = new LinkedHashMap<>();
        for (T item : items) {
            counts.merge(keyFn.apply(item), 1, Integer::sum);
        }
        return counts;
    }

    public static <T> T firstOrNull(List<T> list) {
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }
}
