package com.api.oneRemit.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.oneRemit.webapi.controller.TenantConfigurationController.ClientConfiguration;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TenantConfigurationService {

	private final SQLRepository repository;
	private final ObjectMapper mapper;

	public TenantConfigurationService() {
		this.repository = new SQLRepository();
		this.mapper = new ObjectMapper();
	}

	public ClientConfiguration getClientConfiguration(String url) {

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<>();

		String groupId = EnvProperties.getPropertyValue(url);

		if(null == groupId || "".equals(groupId))
		{
			Logger.log("Error in getClientConfiguration : invalid groupId : url : " + url, "TenantConfigurationService.java", "TenantConfigurationService", null, Logger.CRITICAL, groupId);
			return new ClientConfiguration();
		}
		
		StringBuffer sql = new StringBuffer();

		sql.append("SELECT					");
		sql.append("groupId,				");
		sql.append("clientId,				");
		sql.append("colors,					");
		sql.append("twofa					");
		sql.append("FROM groupConfiguration	");
		sql.append("WHERE 					");
		sql.append("groupId=?				");
		sql.append("AND url = ?				");

		params.add(groupId);
		paramTypes.add(0);

		params.add(url);
		paramTypes.add(0);

		try {
			result = this.repository.getRepositoryItems(sql, params, paramTypes, groupId);
			if (!result.isEmpty()) {
				String[] tuple = result.get(0);
				ClientConfiguration config = new ClientConfiguration();
				config.setGroupId(groupId);
				config.setClientId(tuple[1]);
				config.setTwofa("Y".equals(tuple[3]) ? true : false);

				Map<String, String> colors = new HashMap<>();
				
				/**
				 * Backward compatibility. 
				 * This if() conditions Should be removed 
				 * when all records are updated to JSON in groupConfiguartions table
				 * 
				 * this is all we need. 
				 * Map<String, String> colors = mapper.readValue(tuple[2], new TypeReference<Map<String, String>>() {
				 * config.setColors(colors);
				 *  
				 */
				if (tuple[2] != null && tuple[2].contains("~")) {
					for (String c : tuple[2].split("~")) {
						String[] color = c.split(":");
						colors.put(color[0], color[1]);
					}
				} else {
					colors = mapper.readValue(tuple[2], new TypeReference<Map<String, String>>() {
					});
				}

				config.setColors(colors);
				return config;
			}
		} catch (Throwable t) {
			Logger.log("Error in groupConfiguration", "TenantConfigurationService.java", "TenantConfigurationService", t, Logger.CRITICAL, groupId);
		} 
		return new ClientConfiguration();
	}

}
