/*******************************************************************************
 * Copyright (c) 2019-2020 Oak Ridge National Laboratory.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.epics.pva.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Converts PVA structures and fields to standard Java maps, lists, and scalar values. */
final class PVAStructureMap
{
    private PVAStructureMap()
    {
    }

    static Map<String, Object> toMap(final PVAStructure structure)
    {
        final Map<String, Object> result = new TreeMap<>();
        for (PVAData field : structure.get())
            result.put(field.getName(), toValue(field));
        return result;
    }

    private static Object toValue(final PVAData data)
    {
        return switch (data)
        {
            case null -> null;
            case PVAny any -> Collections.singletonMap("any", toValue(any.get()));
            case PVAUnion union -> Collections.singletonMap("union", toValue(union.get()));
            case PVAStructure structure -> toMap(structure);
            case PVAStructureArray array -> toList(array.get());
            case PVAAnyArray array -> toList(array.get());
            case PVABool scalar -> scalar.get();
            case PVAByte scalar -> scalar.get();
            case PVADouble scalar -> scalar.get();
            case PVAFloat scalar -> scalar.get();
            case PVAInt scalar -> scalar.get();
            case PVALong scalar -> scalar.get();
            case PVAShort scalar -> scalar.get();
            case PVAString scalar -> scalar.get();
            case PVABoolArray array -> {
                final boolean[] elements = array.get();
                final List<Boolean> values = new ArrayList<>(elements.length);
                for (boolean value : elements)
                    values.add(value);
                yield values;
            }
            case PVAByteArray array -> {
                final byte[] elements = array.get();
                final List<Byte> values = new ArrayList<>(elements.length);
                for (byte value : elements)
                    values.add(value);
                yield values;
            }
            case PVADoubleArray array -> {
                final double[] elements = array.get();
                final List<Double> values = new ArrayList<>(elements.length);
                for (double value : elements)
                    values.add(value);
                yield values;
            }
            case PVAFloatArray array -> {
                final float[] elements = array.get();
                final List<Float> values = new ArrayList<>(elements.length);
                for (float value : elements)
                    values.add(value);
                yield values;
            }
            case PVAIntArray array -> {
                final int[] elements = array.get();
                final List<Integer> values = new ArrayList<>(elements.length);
                for (int value : elements)
                    values.add(value);
                yield values;
            }
            case PVALongArray array -> {
                final long[] elements = array.get();
                final List<Long> values = new ArrayList<>(elements.length);
                for (long value : elements)
                    values.add(value);
                yield values;
            }
            case PVAShortArray array -> {
                final short[] elements = array.get();
                final List<Short> values = new ArrayList<>(elements.length);
                for (short value : elements)
                    values.add(value);
                yield values;
            }
            case PVAStringArray array -> new ArrayList<>(Arrays.asList(array.get()));
            default -> throw new IllegalArgumentException("Unsupported PVA data type: " + data.getClass().getName());
        };
    }

    private static List<Object> toList(final PVAData[] elements)
    {
        final List<Object> values = new ArrayList<>(elements == null ? 0 : elements.length);
        if (elements != null)
            for (PVAData element : elements)
                values.add(toValue(element));
        return values;
    }
}
