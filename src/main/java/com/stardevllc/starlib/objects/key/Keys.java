package com.stardevllc.starlib.objects.key;

import com.stardevllc.starlib.collections.listmap.ArrayListTreeMap;
import com.stardevllc.starlib.collections.listmap.SortedListMap;
import com.stardevllc.starlib.objects.key.impl.*;
import com.stardevllc.starlib.tuple.pair.ImmutablePair;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Keys {
    
    private static final SortedListMap<Integer, ImmutablePair<Predicate<Object>, Function<Object, Key>>> handlers = new ArrayListTreeMap<>();
    
    public static void addHandler(int priority, Predicate<Object> predicate, Function<Object, Key> function) {
        handlers.add(priority, ImmutablePair.of(predicate, function));
    }
    
    public static void addHandler(Predicate<Object> predicate, Function<Object, Key> function) {
        addHandler(1000, predicate, function);
    }
    
    static {
        addHandler(object -> object instanceof String, object -> new StringKey((String) object));
        addHandler(object -> object instanceof Integer, object -> new IntKey((int) object));
        addHandler(object -> object instanceof Long, object -> new LongKey((long) object));
        addHandler(object -> object instanceof UUID, object -> new UUIDKey((UUID) object));
    }
    
    public static Key of(Object base, Object... objects) {
        StringBuilder sb = new StringBuilder(base.toString());
        if (objects != null) {
            for (Object object : objects) {
                sb.append(object.toString());
            }
        }
        
        return new StringKey(sb.toString());
    }
    
    public static Key of(Object object) {
        
        for (Map.Entry<Integer, List<ImmutablePair<Predicate<Object>, Function<Object, Key>>>> entry : handlers.entrySet()) {
            List<ImmutablePair<Predicate<Object>, Function<Object, Key>>> pairs = entry.getValue();
            for (ImmutablePair<Predicate<Object>, Function<Object, Key>> handler : pairs) {
                if (handler.getLeft().test(object)) {
                    try {
                        return handler.getRight().apply(object);
                    } catch (Throwable throwable) {}
                }
            }
        }
        
        return new Key() {
            @Override
            public int compareTo(@NotNull Key o) {
                return toString().compareTo(o.toString());
            }
            
            @Override
            public int hashCode() {
                return object.hashCode();
            }
            
            @Override
            public boolean equals(Object obj) {
                return Objects.equals(object, obj);
            }
            
            @Override
            public String toString() {
                return object.toString();
            }
        };
    }
}