package com.api.oneRemit.listener;

import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

@WebListener
public class AppInitializer implements ServletContextListener {
	private PropertiesLoader propertiesLoader;
	private PropertiesFileWatcher propertiesFileWatcher;

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		// String propertiesFilePath = "/path/to/your/properties/file.properties";
		String propertiesFilePath = Constants.configFilePath + "remit.properties";
		propertiesLoader = new PropertiesLoader(propertiesFilePath);
		propertiesFileWatcher = new PropertiesFileWatcher(propertiesFilePath, propertiesLoader);
		propertiesFileWatcher.startWatching();
		sce.getServletContext().setAttribute("propertiesLoader", propertiesLoader);
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		propertiesFileWatcher.stopWatching();
	}
}

class PropertiesFileWatcher {
	private final Path path;
	private final ExecutorService executorService;
	private final PropertiesLoader propertiesLoader;

	public PropertiesFileWatcher(String filePath, PropertiesLoader propertiesLoader) {
		this.path = Paths.get(filePath);
		this.executorService = Executors.newSingleThreadExecutor();
		this.propertiesLoader = propertiesLoader;
	}

	public void startWatching() {
		executorService.submit(() -> {
			try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
				path.getParent().register(watchService, ENTRY_MODIFY);
				while (true) {
					WatchKey key = watchService.take();
					for (WatchEvent<?> event : key.pollEvents()) {
						if (event.kind() == ENTRY_MODIFY) {
							Path changed = (Path) event.context();
							if (changed.endsWith(path.getFileName())) {
								System.out.println("Properties file has been modified: " + changed);
								propertiesLoader.loadProperties();
							}
						}
					}
					key.reset();
				}
			} catch (Exception e) {
				Logger.log( "Error in AppInitializer()", "AppInitializer.java","AppInitializer", e, Logger.CRITICAL);
			}
		});
	}

	public void stopWatching() {
		executorService.shutdownNow();
	}
}

class PropertiesLoader {

	private final Path propertiesFilePath;

	public PropertiesLoader(String filePath) {
		this.propertiesFilePath = Paths.get(filePath);
		loadProperties();
	}

	public synchronized void loadProperties() {
		try (InputStream inputStream = Files.newInputStream(propertiesFilePath)) {
			Properties properties = new Properties();
			properties.load(inputStream);
			// load properties once file update is done
 			EnvProperties.remitProperties = properties;
		} catch (IOException e) {
			Logger.log( "Error in AppInitializer() loadProperties", "AppInitializer.java","AppInitializer", e, Logger.CRITICAL);
		}
	}
}
