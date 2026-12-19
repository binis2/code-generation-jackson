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

import net.binis.codegen.factory.CodeFactory;
import net.binis.codegen.tools.Reflection;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.type.ClassStack;
import tools.jackson.databind.type.TypeBindings;
import tools.jackson.databind.type.TypeFactory;

import java.util.*;

import static java.util.Objects.nonNull;
import static net.binis.codegen.tools.Reflection.loadClass;
import static net.binis.codegen.tools.Tools.with;

public class CodeProxyTypeFactory extends TypeFactory {

    protected static Set<Class<?>> collections = initCollections();

    private TypeFactory parent;

    protected static Set<Class<?>> initCollections() {
        var result = new HashSet<Class<?>>();
        result.add(Map.class);
        result.add(List.class);
        result.add(Set.class);
        result.add(Collection.class);
        with(loadClass("java.util.SequencedCollection"), result::add);
        with(loadClass("java.util.ImmutableCollections$SubList"), result::add);
        with(loadClass("java.util.ImmutableCollections$List12"), result::add);
        with(loadClass("java.util.ImmutableCollections$ListN"), result::add);
        with(loadClass("java.util.ImmutableCollections$Set12"), result::add);
        with(loadClass("java.util.ImmutableCollections$SetN"), result::add);
        with(loadClass("java.util.ImmutableCollections$Map1"), result::add);
        with(loadClass("java.util.ImmutableCollections$MapN"), result::add);

        return result;
    }

    public CodeProxyTypeFactory(TypeFactory parent) {
        super(Reflection.getFieldValue(parent, "_typeCache"));
        this.parent = parent;
    }

    @Override
    protected JavaType _fromClass(ClassStack context, Class<?> rawType, TypeBindings bindings) {
        if (rawType.isPrimitive() || rawType.isArray()) {
            //CodeFactory.lookup boxes primitives (byte -> Byte), which turns byte[] into Byte[].
            //Array component types are resolved through this method again, so arrays of code types are still mapped.
            return super._fromClass(context, rawType, bindings);
        }
        var type = collections.contains(rawType) ? null : CodeFactory.lookup(rawType);
        if (nonNull(type)) {
            return super._fromClass(context, type, bindings);
        }
        if (List.class.isAssignableFrom(rawType)) {
            rawType = List.class;
        } else if (Set.class.isAssignableFrom(rawType)) {
            rawType = Set.class;
        } else if (Map.class.isAssignableFrom(rawType)) {
            rawType = Map.class;
        }
        return super._fromClass(context, rawType, bindings);
    }

    @Override
    public TypeFactory snapshot() {
        return new CodeProxyTypeFactory(parent.snapshot());
    }



}
