/*
 * Copyright (c) 2018 The University of Manchester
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
package uk.ac.manchester.spinnaker.spalloc;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * A deserialiser which deserialises classes based on unique properties that
 * they have. The classes to be deserialised need to be registered with a unique
 * property using the "register" function.
 *
 * @param <T>
 *            The type of values being deserialised.
 */
public class PropertyBasedDeserialiser<T> extends StdDeserializer<T> {

	private final Map<String, Class<? extends T>> registry = new HashMap<>();

	/**
	 * Creates a new deserialiser.
	 *
	 * @param type
	 *            The (super)class of the values that will be produced.
	 */
	public PropertyBasedDeserialiser(Class<T> type) {
		super(type);
	}

	/**
	 * Registers a type against a property in the deserialiser.
	 *
	 * @param propertyName
	 *            The name of the unique property that identifies the class.
	 *            This is the JSON name.
	 * @param type
	 *            The class to register against the property.
	 * @throws IllegalArgumentException
	 *             if given bad arguments
	 */
	protected void register(String propertyName, Class<? extends T> type) {
		if (propertyName == null) {
			throw new IllegalArgumentException("propertyName must be non-null");
		}
		if (type == null) {
			throw new IllegalArgumentException("type must be non-null");
		}
		registry.put(propertyName, type);
	}

	/**
	 * Look up what class we might deserialize as.
	 *
	 * @param elementNames
	 *            The element names available to us.
	 * @return The class, or {@code null} if nothing matches (i.e., if we've
	 *         gone through the iterator and had no matches).
	 */
	private Class<? extends T> getTargetClass(Collection<String> elementNames) {
		for (var elementName : elementNames) {
			var cls = registry.get(elementName);
			if (cls != null) {
				return cls;
			}
		}
		return null;
	}

	/**
	 * Deserialize a JSON object as a Java object, using the names of the
	 * properties of the JSON object to work out what sort of Java object to
	 * return.
	 *
	 * @param parser
	 *            The parser to get the JSON object from.
	 * @param context
	 *            ignored
	 * @return A Java object (probably a POJO), or {@code null} if the
	 *         properties of the JSON object don't identify which Java class we
	 *         should use for deserialization.
	 * @throws IOException
	 *             If the deserialization fails.
	 */
	@Override
	public T deserialize(JsonParser parser, DeserializationContext context)
			throws JacksonException {
		var rootTree = parser.readValueAsTree();
		if (!(rootTree instanceof JsonNode)) {
			throw DatabindException.from(parser, "Not a JsonNode: " + rootTree);
		}
		var root = (JsonNode) rootTree;
		var cls = getTargetClass(root.propertyNames());
		if (cls == null) {
			return null;
		}
		return context.readTreeAsValue(root, cls);
	}
}
