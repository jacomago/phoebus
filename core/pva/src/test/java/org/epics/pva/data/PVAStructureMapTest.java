/*******************************************************************************
 * Copyright (c) 2019-2020 Oak Ridge National Laboratory.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 ******************************************************************************/
package org.epics.pva.data;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PVAStructureMapTest
{
    @Test
    void decodeAndConvertNestedStructureToJavaValues() throws Exception
    {
        final PVAStructure original = new PVAStructure("root", "root_t",
                new PVAString("label", "sample"),
                new PVAIntArray("values", false, 10, 20, 30),
                new PVAStructure("details", "details_t", new PVABool("enabled", true)));
        final Map<String, Object> values = roundTrip(original).toMap();

        assertEquals("sample", values.get("label"));
        assertEquals(List.of(10, 20, 30), values.get("values"));
        assertEquals(Map.of("enabled", true), values.get("details"));
    }

    @Test
    void preservesVariantWrappersAndNullArrayEntries() throws Exception
    {
        final PVAStructure row = new PVAStructure("", "row_t", new PVAInt("id", 42));
        final PVAStructure original = new PVAStructure("root", "root_t",
                new PVAny("emptyAny"),
                new PVAUnion("emptyUnion", "choice_t", new PVAString("label")),
                new PVAUnion("selected", "choice_t", 0, new PVAString("label", "sample")),
                new PVAAnyArray("variants", new PVAny("", new PVABool("flag", true)), null, new PVAny("")),
                new PVAStructureArray("rows", row.cloneType(""), row, null));

        assertEquals(Map.of(
                "emptyAny", Collections.singletonMap("any", null),
                "emptyUnion", Collections.singletonMap("union", null),
                "selected", Map.of("union", "sample"),
                "variants", Arrays.asList(Map.of("any", true), null, Collections.singletonMap("any", null)),
                "rows", Arrays.asList(Map.of("id", 42), null)), roundTrip(original).toMap());
    }

    @Test
    void convertsUninitializedVariantArrayToEmptyList()
    {
        final PVAStructure structure = new PVAStructure("", "", new PVAAnyArray("variants"));
        assertEquals(Map.of("variants", List.of()), structure.toMap());
    }

    @Test
    void rejectsNonStructureEncoding() throws Exception
    {
        final ByteBuffer buffer = ByteBuffer.allocate(16);
        new PVABool("flag", true).encodeType(buffer, new BitSet());
        buffer.flip();
        assertThrows(IllegalArgumentException.class, () -> PVAStructure.decode(buffer));
    }

    private static PVAStructure roundTrip(final PVAStructure original) throws Exception
    {
        final ByteBuffer buffer = ByteBuffer.allocate(1024).order(ByteOrder.LITTLE_ENDIAN);
        original.encodeType(buffer, new BitSet());
        original.encode(buffer);
        buffer.flip();

        final PVAStructure decoded = PVAStructure.decode(buffer);
        assertEquals(0, buffer.remaining());
        return decoded;
    }
}
