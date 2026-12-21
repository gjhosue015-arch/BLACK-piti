package com.blackclover.race;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Cliente: cuantas marcas de sangre tiene cada entidad (id de entidad -> cantidad). */
public final class MarkData {
    public static final Map<Integer, Integer> CLIENT = new ConcurrentHashMap<>();

    private MarkData() {}
}
