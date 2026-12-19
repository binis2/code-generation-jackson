package net.binis.codegen.jackson;

/*-
 * #%L
 * code-generator-jackson
 * %%
 * Copyright (C) 2021 - 2026 Binis Belev
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import lombok.Data;
import net.binis.codegen.factory.CodeFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JacksonPrimitiveTypesTest {

    @Test
    void testPrimitiveTypesAreNotBoxed() {
        var factory = CodeJackson.getMapper().getTypeFactory();

        for (var cls : new Class<?>[]{byte.class, short.class, int.class, long.class, float.class, double.class, char.class, boolean.class}) {
            assertEquals(cls, factory.constructType(cls).getRawClass(), cls.getName());
            var array = cls.arrayType();
            var type = factory.constructType(array);
            assertEquals(array, type.getRawClass(), array.getName());
            assertEquals(cls, type.getContentType().getRawClass(), array.getName());
        }
    }

    @Test
    void testArrayOfRegisteredInterfaceUsesImplementation() {
        CodeFactory.registerType(ArrayItem.class, ArrayItemImpl::new);
        var type = CodeJackson.getMapper().getTypeFactory().constructType(ArrayItem[].class);
        assertEquals(ArrayItemImpl.class, type.getContentType().getRawClass());
    }

    @Test
    void testPrimitiveArraysRoundTrip() {
        var mapper = CodeJackson.getMapper();
        var obj = new PrimitiveHolder();
        obj.setBytes(new byte[]{1, 2, 3, -1});
        obj.setShorts(new short[]{1, -2});
        obj.setInts(new int[]{1, 2, 3});
        obj.setLongs(new long[]{1L, Long.MAX_VALUE});
        obj.setFloats(new float[]{1.5f});
        obj.setDoubles(new double[]{2.5});
        obj.setChars(new char[]{'a', 'b'});
        obj.setBooleans(new boolean[]{true, false});
        obj.setCount(5);

        var json = mapper.writeValueAsString(obj);
        assertTrue(json.contains("\"bytes\":\"AQID/w==\""), json);
        assertTrue(json.contains("\"chars\":\"ab\""), json);

        var result = mapper.readValue(json, PrimitiveHolder.class);
        assertArrayEquals(obj.getBytes(), result.getBytes());
        assertArrayEquals(obj.getShorts(), result.getShorts());
        assertArrayEquals(obj.getInts(), result.getInts());
        assertArrayEquals(obj.getLongs(), result.getLongs());
        assertArrayEquals(obj.getFloats(), result.getFloats());
        assertArrayEquals(obj.getDoubles(), result.getDoubles());
        assertArrayEquals(obj.getChars(), result.getChars());
        assertArrayEquals(obj.getBooleans(), result.getBooleans());
        assertEquals(5, result.getCount());
    }

    @Data
    public static class PrimitiveHolder {
        private byte[] bytes;
        private short[] shorts;
        private int[] ints;
        private long[] longs;
        private float[] floats;
        private double[] doubles;
        private char[] chars;
        private boolean[] booleans;
        private int count;
    }

    public interface ArrayItem {
    }

    public static class ArrayItemImpl implements ArrayItem {
    }

}
