/*
 * Copyright (c) 2014 The University of Manchester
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
package uk.ac.manchester.spinnaker.alloc;

import static tools.jackson.databind.PropertyNamingStrategies.KEBAB_CASE;
import static tools.jackson.databind.cfg.DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS;
import static java.lang.System.setProperty;
import static jakarta.ws.rs.core.MediaType.TEXT_PLAIN;
import static jakarta.ws.rs.core.Response.status;
import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static org.slf4j.LoggerFactory.getLogger;
import static org.springframework.beans.factory.config.BeanDefinition.ROLE_APPLICATION;
import static org.springframework.beans.factory.config.BeanDefinition.ROLE_INFRASTRUCTURE;
import static org.springframework.beans.factory.config.BeanDefinition.ROLE_SUPPORT;

import java.util.List;
import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.AbstractUrlBasedView;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import tools.jackson.databind.json.JsonMapper;

import uk.ac.manchester.spinnaker.alloc.SpallocProperties.AllocatorProperties;
import uk.ac.manchester.spinnaker.alloc.SpallocProperties.AuthProperties;
import uk.ac.manchester.spinnaker.alloc.SpallocProperties.HistoricalDataProperties;
import uk.ac.manchester.spinnaker.alloc.SpallocProperties.KeepaliveProperties;
import uk.ac.manchester.spinnaker.alloc.SpallocProperties.QuotaProperties;
import uk.ac.manchester.spinnaker.alloc.SpallocProperties.TxrxProperties;
import uk.ac.manchester.spinnaker.alloc.security.SecurityConfig;
import uk.ac.manchester.spinnaker.alloc.web.MvcConfig;

/**
 * Builds the Spring beans in the application that are not auto-detected. There
 * are no public methods in this class that can be called by non-framework code.
 *
 * @see SecurityConfig
 */
@Import({MvcConfig.class, SecurityConfig.class})
@PropertySource("classpath:service.properties")
@EnableScheduling
@EnableAsync
@SpringBootApplication
@ApplicationPath("spalloc")
@Role(ROLE_APPLICATION)
@EnableConfigurationProperties(SpallocProperties.class)
public class ServiceConfig extends Application {
	static {
		// DISABLE IPv6 SUPPORT; SpiNNaker can't use it and it's a pain
		setProperty("java.net.preferIPv4Stack", "false");
	}

	private static final Logger log = getLogger(ServiceConfig.class);

	@Bean(name = "mainDatasource")
	@Role(ROLE_INFRASTRUCTURE)
	@ConfigurationProperties(prefix = "spalloc.datasource")
	DataSource mainDatasource() {
		return DataSourceBuilder.create().build();
	}

	@Bean(name = "historicalDatasource")
	@Role(ROLE_INFRASTRUCTURE)
	@ConfigurationProperties(prefix = "spalloc.historical-data.datasource")
	DataSource historicalDatasource() {
		return DataSourceBuilder.create().build();
	}

	/**
	 * The access to the main database.
	 *
	 * @param ds
	 *            Information from application configuration. (Key:
	 *            {@code spalloc.datasource}).
	 * @return Database access API
	 */
	@Bean(name = "mainDatabase")
	@Role(ROLE_SUPPORT)
	public JdbcTemplate mainDatabase(
			@Qualifier("mainDatasource") DataSource ds) {
		return new JdbcTemplate(ds);
	}

	/**
	 * The access to the tombstone database.
	 *
	 * @param ds
	 *            Information from application configuration. (Key:
	 *            {@code spalloc.historical-data.datasource}).
	 * @return Database access API
	 */
	@Bean(name = "historicalDatabase")
	@Role(ROLE_SUPPORT)
	public JdbcTemplate historicalDatabase(
			@Qualifier("historicalDatasource") DataSource ds) {
		return new JdbcTemplate(ds);
	}

	/**
	 * The access to the main database's transaction manager.
	 *
	 * @param ds
	 *            Information from application configuration. (Key:
	 *            {@code spalloc.datasource}).
	 * @return Database transaction API
	 */
	@Bean(name = "mainTransactionManager")
	@Role(ROLE_SUPPORT)
	public PlatformTransactionManager mainTransactionManager(
			@Qualifier("mainDatasource") DataSource ds) {
		return new JdbcTransactionManager(ds);
	}

	/**
	 * The thread pool. The rest of the application expects there to be a single
	 * such pool.
	 *
	 * @param numThreads
	 *            The size of the pool. From
	 *            {@code spring.task.scheduling.pool.size} property.
	 * @return The set up thread pool bean.
	 */
	@Bean(name = "threadPoolTaskExecutor")
	@Primary
	public ThreadPoolTaskScheduler threadPoolTaskExecutor(
			@Value("${spring.task.scheduling.pool.size}") int numThreads) {
		ThreadPoolTaskScheduler threadPoolTaskScheduler
			= new ThreadPoolTaskScheduler();
		threadPoolTaskScheduler.setPoolSize(numThreads);
		threadPoolTaskScheduler.setThreadNamePrefix(
			"ThreadPoolTaskScheduler");
		return threadPoolTaskScheduler;
	}

	/**
	 * Set up mapping of java.util.Instant to/from JSON. Critical!
	 *
	 * @return a configured JSON mapper
	 * @see <a href="https://stackoverflow.com/q/38168507/301832">Stack
	 *      Overflow</a>
	 */
	@Bean("ObjectMapper")
	@Role(ROLE_INFRASTRUCTURE)
	JsonMapper mapper() {
		return JsonMapper.builder().findAndAddModules()
				.disable(WRITE_DATES_AS_TIMESTAMPS)
				.propertyNamingStrategy(KEBAB_CASE).build();
	}

	@Provider
	@Component
	@Role(ROLE_INFRASTRUCTURE)
	static class ValidationExceptionMapper
			implements ExceptionMapper<ValidationException> {
		@Override
		public Response toResponse(ValidationException exception) {
			var message = exception.getMessage().replaceAll(".*:\\s*", "");
			return status(BAD_REQUEST).type(TEXT_PLAIN).entity(message).build();
		}
	}

	/**
	 * Used for making paths to things in the service in contexts where we can't
	 * ask for the current request session to help. An example of such a context
	 * is in configuring the access control rules on the paths, which has to be
	 * done prior to any message session existing.
	 */
	@Component
	@Role(ROLE_SUPPORT)
	public static final class URLPathMaker {
		@Value("${spring.mvc.servlet.path}")
		private String mvcServletPath;

		@Value("${cxf.path}")
		private String cxfPath;

		/**
		 * Create a full local URL for the system components, bearing in mind
		 * the deployment configuration.
		 *
		 * @param suffix
		 *            The URL suffix; <em>should not</em> start with {@code /}
		 * @return The full local URL (absolute path, without protocol or host)
		 */
		public String systemUrl(String suffix) {
			var prefix = mvcServletPath;
			if (!prefix.endsWith("/")) {
				prefix += "/";
			}
			prefix += "system/";
			return prefix + suffix;
		}

		/**
		 * Provides the base url.
		 *
		 * @param suffix
		 *     End of the URL
		 * @return
		 *     Servlet path + "/" + the suffix
		 */
		public String baseUrl(String suffix) {
			var prefix = mvcServletPath;
			if (!prefix.endsWith("/")) {
				prefix += "/";
			}
			return prefix + suffix;
		}

		/**
		 * Create a full local URL for web service components, bearing in mind
		 * the deployment configuration.
		 *
		 * @param suffix
		 *            The URL suffix; <em>should not</em> start with {@code /}
		 * @return The full local URL (absolute path, without protocol or host)
		 */
		public String serviceUrl(String suffix) {
			var prefix = cxfPath;
			if (!prefix.endsWith("/")) {
				prefix += "/";
			}
			return prefix + suffix;
		}
	}

	@Autowired
	private ApplicationContext ctx;

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	AllocatorProperties allocatorProperties(SpallocProperties properties) {
		return properties.getAllocator();
	}

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	KeepaliveProperties keepaliveProperties(SpallocProperties properties) {
		return properties.getKeepalive();
	}

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	HistoricalDataProperties historyProperties(SpallocProperties properties) {
		return properties.getHistoricalData();
	}

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	QuotaProperties quotaProperties(SpallocProperties properties) {
		return properties.getQuota();
	}

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	TxrxProperties txrxProperties(SpallocProperties properties) {
		return properties.getTransceiver();
	}

	// Exported so we can use a short name in SpEL in @Scheduled annotations
	@Bean
	@Role(ROLE_SUPPORT)
	AuthProperties authProperties(SpallocProperties properties) {
		return properties.getAuth();
	}

	@Bean
	@Role(ROLE_SUPPORT)
	ViewResolver jspViewResolver() {
		var bean = new InternalResourceViewResolver() {
			@Override
			protected AbstractUrlBasedView buildView(String viewName)
					throws Exception {
				var v = super.buildView(viewName);
				var path = v.getUrl();
				if (path.startsWith("/WEB-INF/views/system")) {
					var path2 = path.replaceFirst("/system", "");
					log.debug("rewrote [{}] to [{}]", path, path2);
					v.setUrl(path2);
				}
				return v;
			}
		};
		bean.setPrefix("/WEB-INF/views/");
		bean.setSuffix(".jsp");
		return bean;
	}

	/**
	 * Log what beans are actually there, ignoring the bits and pieces of
	 * framework. Useful for debugging!
	 */
	private void logBeans() {
		if (log.isTraceEnabled()) {
			log.trace("beans defined: {}",
					List.of(ctx.getBeanDefinitionNames()));
		}
	}

	/**
	 * Sets up everything before we enter service.
	 */
	@PostConstruct
	private void readyForService() {
		logBeans();
	}

	/**
	 * Spring Boot entry point.
	 *
	 * @param args
	 *            Command line arguments.
	 */
	public static void main(String[] args) {
		SpringApplication.run(ServiceConfig.class, args);
	}
}
