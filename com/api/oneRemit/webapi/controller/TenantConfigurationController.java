package com.api.oneRemit.webapi.controller;

import java.util.Map;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import com.api.oneRemit.webapi.service.TenantConfigurationService;
import com.api.remitGuru.webapi.filter.PermitAll;

@Path("/group-config")
@Provider
public class TenantConfigurationController {

	private final TenantConfigurationService configService;
	
	public TenantConfigurationController() {
		this.configService = new TenantConfigurationService();
	}
	
	@POST
	@PermitAll
	@Produces(MediaType.APPLICATION_JSON)
	public Response clientConfig(ClientRequest request) {
		ClientConfiguration config = this.configService.getClientConfiguration(request.getUrl());
		return Response.ok().entity(config).build();
	}


	static class ClientRequest{
		private String url;

		public String getUrl() {
			return url;
		}

		public void setUrl(String url) {
			this.url = url;
		}

		@Override
		public String toString() {
			return "ClientRequest [url=" + url + "]";
		}
		
	}
	
 	public static class ClientConfiguration {
		private String clientId;
		private String groupId;
		private Map<String, String> colors;
		private boolean twofa;

		public String getClientId() {
			return clientId;
		}

		public String getGroupId() {
			return groupId;
		}

		public Map<String, String> getColors() {
			return colors;
		}

		public boolean isTwofa() {
			return twofa;
		}

		public void setClientId(String clientId) {
			this.clientId = clientId;
		}

		public void setGroupId(String groupId) {
			this.groupId = groupId;
		}

		public void setColors(Map<String, String> colors) {
			this.colors = colors;
		}

		public void setTwofa(boolean twofa) {
			this.twofa = twofa;
		}

		@Override
		public String toString() {
			return "ClientConfiguration [clientId=" + clientId + ", groupId=" + groupId + ", colors=" + colors
					+ ", twofa=" + twofa + "]";
		}
	}
}
