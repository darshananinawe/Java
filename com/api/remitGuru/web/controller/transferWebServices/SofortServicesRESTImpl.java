package com.api.remitGuru.web.controller.transferWebServices;

import java.util.ArrayList;
import java.util.HashMap;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.SofortIntegration;
import com.api.remitGuru.webapi.filter.PermitAll;

@Path("/")
public class SofortServicesRESTImpl {
	
	@POST
	@Path("/sofortTransaction")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response TransferRequest(@Valid SofortRequestDTO sofortRequestDTO) {
		
		SofortIntegration sofortIntegration = new SofortIntegration();
		ArrayList txnDetails=new ArrayList();
		
		txnDetails.add(sofortRequestDTO.getGroupId());
		txnDetails.add(sofortRequestDTO.getLoginId());
		txnDetails.add(sofortRequestDTO.getRgtn());
		
		HashMap<String,String> sendPaymentSofortDetails=(HashMap<String,String>)sofortIntegration.sendPaymentSofort(txnDetails);
		Logger.log(" sendPaymentSofortDetails :: "+sendPaymentSofortDetails, "SofortServicesRESTImpl.java", "SofortServicesRESTImpl", null, Logger.INFO);
	

		return Response.status(200).entity(sendPaymentSofortDetails).build();
	}
	
	@POST
	@Path("/{groupId}/sofortNotificationCallback")
	@PermitAll
	@Produces(MediaType.TEXT_PLAIN) //Remove this. test only
//	@Produces(MediaType.APPLICATION_JSON) 
	@Consumes(MediaType.WILDCARD)
	public Response getSofortNotificationCallback( @PathParam("groupId") String  groupId,@Context UriInfo uriInfo, String request ) {
	
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.GROUPID, groupId);
		});
		
		MultivaluedMap<String,String> queryParameters = uriInfo.getQueryParameters();
		
		Logger.log("request query parameter : "+queryParameters, "API_CallBack.java", "getSofortNotificationCallback", null, Logger.INFO,groupId);

		
		/*queryParameters.forEach((key, value) -> {
			// TODO Auto-generated method stub
			
			Logger.log("key : "+key +" value :"+value.get(0), "API_CallBack.java", "getSofortNotificationCallback", null, Logger.INFO,groupId);
			
		});*/
		
        
		// QueryParam (comma separated)  ?test=123
		// request is request body in string
		
		//ObjectMapper mapper = new ObjectMapper();
//		MyObject obj = mapper.readValue(request, MyObject.class);
		
		Logger.log("request : "+request, "API_CallBack.java", "getSofortNotificationCallback", null, Logger.INFO,groupId);
		
		SofortIntegration sofortIntegration=new SofortIntegration();
		
		try 
		{
			HashMap getNotification=sofortIntegration.getNotifications(request,groupId);
			Logger.log("getNotification : "+getNotification, "API_CallBack.java", "getSofortNotificationCallback", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in sofortIntegration", "API_CallBack.java", "getSofortNotificationCallback", t, Logger.CRITICAL);
		}
		
		return Response.ok("Found param with body\n"+request).build();

	}

}
