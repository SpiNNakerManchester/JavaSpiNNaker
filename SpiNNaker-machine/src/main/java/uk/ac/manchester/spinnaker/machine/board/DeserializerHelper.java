/*
 * Copyright (c) 2022 The University of Manchester
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package uk.ac.manchester.spinnaker.machine.board;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;
import com.google.errorprone.annotations.ForOverride;
import com.google.errorprone.annotations.FormatMethod;

/**
 * A helper class for JSON deserializers.
 *
 * @param <T>
 *            The type of values the deserializer deserializes.
 */
abstract class DeserializerHelper<T> extends StdDeserializer<T> {
    private static final ThreadLocal<DeserializationContext> CONTEXT =
            new ThreadLocal<>();

    private static final ThreadLocal<JsonParser> PARSER = new ThreadLocal<>();

    protected DeserializerHelper(Class<T> cls) {
        super(cls);
    }

    @Override
    public final T deserialize(JsonParser p, DeserializationContext ctxt)
            throws JacksonException {
        try {
            CONTEXT.set(ctxt);
            PARSER.set(p);
            switch (p.currentToken()) {
            case START_ARRAY:
                return deserializeArray();
            case START_OBJECT:
                return deserializeObject();
            case VALUE_STRING:
                return deserializeString(p.getValueAsString());
            default:
                ctxt.handleUnexpectedToken(_valueClass, p);
                return null;
            }
        } finally {
            CONTEXT.remove();
            PARSER.remove();
        }
    }

    /**
     * Deserialize an array to an instance.
     *
     * @return The instance
     * @throws JacksonException
     *             On failure
     */
    @ForOverride
    abstract T deserializeArray() throws JacksonException;

    /**
     * Deserialize an object to an instance.
     *
     * @return The instance
     * @throws JacksonException
     *             On failure
     */
    @ForOverride
    abstract T deserializeObject() throws JacksonException;

    /**
     * Deserialize a string to an instance.
     *
     * @param string
     *            The string, already extracted.
     * @return The instance
     * @throws IllegalArgumentException
     *             On failure
     */
    @ForOverride
    abstract T deserializeString(String string);

    /**
     * Throw an exception because of an unexpected token.
     *
     * @param cls
     *            What we were trying to instantiate.
     * @throws JacksonException
     *             The exception <em>always</em> thrown.
     */
    private void unexpectedToken(Class<?> cls) throws JacksonException {
        CONTEXT.get().handleUnexpectedToken(cls, PARSER.get());
    }

    /**
     * Throw an exception because of an input mismatch.
     *
     * @param msg
     *            Used to describe the problem.
     * @param args
     *            Values to substitute in.
     * @throws JacksonException
     *             The exception <em>always</em> thrown.
     */
    @FormatMethod
    private void inputMismatch(String msg, Object... args)
            throws JacksonException {
        CONTEXT.get().reportInputMismatch(_valueClass, msg, args);
    }

    /**
     * Throw an exception because of an unknown property.
     *
     * @param name
     *            The unknown property name.
     * @throws JacksonException
     *             The exception <em>always</em> thrown.
     */
    void unknownProperty(String name) throws JacksonException {
        CONTEXT.get().handleUnknownProperty(PARSER.get(), this, _valueClass,
                name);
    }

    int getNextIntOfArray() throws JacksonException {
        var p = PARSER.get();
        if (!p.nextToken().isNumeric()) {
            unexpectedToken(int.class);
        }
        return p.getIntValue();
    }

    String getNextFieldName() throws JacksonException {
        var p = PARSER.get();
        var name = p.nextName();
        if (name == null) {
            if (!p.currentToken().isStructEnd()) {
                unexpectedToken(_valueClass);
            }
        }
        return name;
    }

    void requireEndOfArray() throws JacksonException {
        var p = PARSER.get();
        if (!p.nextToken().isStructEnd()) {
            unexpectedToken(_valueClass);
        }
    }

    int requireSetOnceInt(String name, Integer current)
            throws JacksonException {
        if (current != null) {
            inputMismatch("Duplicate property '%s'", name);
        }
        return PARSER.get().nextIntValue(0);
    }

    void missingProperty(String n1, Object v1) throws JacksonException {
        if (v1 == null) {
            inputMismatch("Missing required property '%s'", n1);
        }
    }

    void missingProperty(String n1, Object v1, String n2, Object v2)
            throws JacksonException {
        if (v1 == null) {
            inputMismatch("Missing required property '%s'", n1);
        } else if (v2 == null) {
            inputMismatch("Missing required property '%s'", n2);
        }
    }

    void missingProperty(String n1, Object v1, String n2, Object v2, String n3,
            Object v3) throws JacksonException {
        if (v1 == null) {
            inputMismatch("Missing required property '%s'", n1);
        } else if (v2 == null) {
            inputMismatch("Missing required property '%s'", n2);
        } else if (v3 == null) {
            inputMismatch("Missing required property '%s'", n3);
        }
    }

    @Override
    public final Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.FALSE;
    }
}
