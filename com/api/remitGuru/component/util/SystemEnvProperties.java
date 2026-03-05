package com.api.remitGuru.component.util;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SystemEnvProperties {

	private Map<String, String> systemProperties = new HashMap<>();
	AtomicBoolean initialized = new AtomicBoolean(false);
	
	/**
	 * Returns System Env property by {@code name}
	 * 
	 * @param name name of the property. Should be UpperCased, underscore ( _ )
	 *             separated. Ex. GROUP_NAME, JAVAX_DATASOURCE_URL etc.
	 * @return property value if found else null
	 */
	public String getSystemProperty(String name) {
		if (!this.isInitialied()) {
			this.initialize();
		}
		return this.systemProperties.get(toProperty(name));
	}

	/**
	 * Returns all System Env properties. <br/>
	 * Properties are UpperCased, Underscore ( _ ) separated. Ex. GROUP_NAME,
	 * JAVAX_DATASOURCE_URL etc.
	 * 
	 * @return {@link java.util.Map<String,String>} List of all System Env
	 *         properties
	 */
	public Map<String, String> getSystemProperties() {
		if (!this.isInitialied()) {
			this.initialize();
		}
		return this.systemProperties;
	}

	private void initialize() {
		
		this.systemProperties = System.getenv();
		this.initialized.set(true);
	}

	/**
	 * Returns {@code true} if System Env properties are read, {@code false}
	 * otherwise
	 * 
	 * @return boolean
	 */
	public boolean isInitialied() {
		return this.initialized.get();
	}

	/**
	 * Check if property exists.
	 * 
	 * @param name
	 * @return
	 */
	public boolean isPropertyFound(String name) {
		if (!this.isInitialied()) {
			this.initialize();
		}
		if (null != name) {
			return this.systemProperties.containsKey(name.toUpperCase().replace(".", "_"));
		}
		return false;
	}

	private String toProperty(String name) {
		return name.toUpperCase().replace(".", "_");
	}

}