/*
 * Copyright (c) 2026 The University of Manchester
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
package uk.ac.manchester.spinnaker.nmpi.rest.utils;

import java.util.List;

import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.json.JsonMapper;

/**
 * Creates JAX-RS clients with default settings.
 */
public abstract class JAXRSClientCreator {

	/**
	 * Creates a JAX-RS client for the given interface and URL.
	 *
	 * @param <T>
	 *            The type of the REST service interface.
	 * @param url
	 *            The base URL of the REST service.
	 * @param clazz
	 *            The interface class of the REST service.
	 * @param modules
	 * 		      Additional modules to register with the JSON mapper.
	 * @return A client proxy for the REST service.
	 */
	public static <T> T createClient(String url, Class<T> clazz,
			List<JacksonModule> modules) {
		var builder = RestClient.builder().baseUrl(url);
		if (!modules.isEmpty()) {
			builder.configureMessageConverters(c -> {
				c.addCustomConverter(new JacksonJsonHttpMessageConverter(
						JsonMapper.builder().addModules(modules)));
			});
		}
		var restClient = builder.build();
		var adapter = RestClientAdapter.create(restClient);
		var factory = HttpServiceProxyFactory.builderFor(adapter).build();
		return factory.createClient(clazz);
	}

	/**
	 * Creates a JAX-RS client for the given interface and URL, using a default
	 * JSON provider with snake_case naming strategy.
	 *
	 * @param <T>
	 *            The type of the REST service interface.
	 * @param url
	 *            The base URL of the REST service.
	 * @param clazz
	 *            The interface class of the REST service.
	 * @return A client proxy for the REST service.
	 */
	public static <T> T createClient(String url, Class<T> clazz) {
		return createClient(url, clazz, List.of());
	}
}
