package com.api.remitGuru.web.controller.transferWebServices;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONObject;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;

//import net.sf.json.JSONException;

@Path("/")
public class TransferServicesRESTImpl
{
	@GET
	@Path("/json")
	//@Consumes(MediaType.APPLICATION_JSON)
	//@Produces(MediaType.APPLICATION_JSON)
	public Response TransferRequest() {
		

		return Response.status(200).entity("Invalid Format").build();
	}
	
	@POST
	@Path("/json1")
	//@Consumes(MediaType.APPLICATION_JSON)
	//@Produces(MediaType.APPLICATION_JSON)
	public Response TransferRequest( @QueryParam("requestData") String requestData) {
		

		String output = "Customer name - "+requestData;

		return Response.status(200).entity(output).build();
	}
	
	@POST
	@Path("/json")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response TransferRequest(InputStream incomingData) {
		

		StringBuilder crunchifyBuilder = new StringBuilder();
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
			String line = null;
			while ((line = in.readLine()) != null) {
				crunchifyBuilder.append(line);
			}
		} catch (Exception e) {
		}


		String requestData = crunchifyBuilder.toString();

		Logger.log("requestData :" + requestData, "TransferServicesImpl.java", "transferServicesImpl", null, Logger.INFO);

		String webName		= EnvProperties.getValue("WEB_NAME");
		String ipAddress	= "127.0.0.0";
		
		ArrayList reqData = new ArrayList();
		String responseData = "";

		reqData.add(requestData);
		reqData.add("JSON");
		reqData.add(webName);
		reqData.add(ipAddress);
		reqData.add("RG");
		
		try
	 	{
			TransferRequestHandler trh = new TransferRequestHandler();
			responseData = trh.transferRequestHandler(reqData);
	 	}
	 	catch(Exception e)
		{
	 		responseData = "Invalid Request";
	 		Logger.log("Error in transferRequestHandler :" + reqData, "TransferServicesImpl.java", "transferServicesImpl", e, Logger.CRITICAL);
		}	

	 	Logger.log("responseData :" + responseData , "TransferServicesImpl.java", "transferServicesImpl", null, Logger.INFO);
        

		// return HTTP response 200 in case of success
		return Response.status(200).entity(responseData.toString()).build();
	}


	@POST
	@Path("/json2")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.TEXT_PLAIN})
    public String postMessage(TransferRequestHandlerDataObj trh) throws Exception{
        
        
        return "ok";
    }


	@POST
	@Path("/json3")
	@Consumes("application/json")
	public Response createProductInJSON(TransferRequestHandlerDataObj product) {
		
		String result = "Product created : " + product;
		return Response.status(201).entity(result).build();
		
	}
	
	@POST
	@Path("/getExchangeRate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
	public Response getCurrentExchangeRate(InputStream incomingData,@Context HttpServletRequest request)
	{

		StringBuilder crunchifyBuilder = new StringBuilder();
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
			String line = null;
			while ((line = in.readLine()) != null) {
				crunchifyBuilder.append(line);
			}
		} catch (Exception e) {
			Logger.log("Error Parsing: - ", "ExchangeRateRestService.java", "ExchangeRateRestService", e, Logger.CRITICAL);
		}

		String requestData = crunchifyBuilder.toString();

		Logger.log("requestData :" + requestData, "ExchangeRateRestService.java", "ExchangeRateRestService", null, Logger.INFO);

		String webName		= EnvProperties.getValue("WEB_NAME");
		String ipAddress	= "127.0.0.0";
		
		ArrayList reqData = new ArrayList();
		String responseData = "";

		reqData.add(requestData);
		reqData.add("JSON");
		reqData.add(webName);
		reqData.add(ipAddress);
		reqData.add("RXM");
		
		try
	 	{
			ExchangeRateRequestHandler exRateHandler = new ExchangeRateRequestHandler();
			responseData = exRateHandler.transferRequestHandler(reqData,request);
	 	}
	 	catch(Exception e)
		{
	 		responseData = "Invalid Request";
	 		Logger.log("Error in transferRequestHandler :" + reqData, "ExchangeRateRestService.java", "ExchangeRateRestService", e, Logger.CRITICAL, (String)reqData.get(4));
		}	

	 	Logger.log("responseData :" + responseData , "ExchangeRateRestService.java", "ExchangeRateRestService", null, Logger.INFO, (String)reqData.get(4));

		// return HTTP response 200 in case of success
		return Response.status(200).entity(responseData.toString()).build();
	}
	
	/*@POST
	@Path("/remitAPI")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
	//public Response getRXMRemitAPI(InputStream incomingData,@Context HttpServletRequest request)
	//public String FetchAccountName(@HeaderParam("sig") String sig, @FormParam("body") String body)
	public Response getRXMRemitAPI(@HeaderParam("token") String token, InputStream incomingData, @Context HttpServletRequest request)
	{
		StringBuilder crunchifyBuilder = new StringBuilder();
		try 
		{
			BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
			String line = null;
			while ((line = in.readLine()) != null) {
				crunchifyBuilder.append(line);
			}
		} catch (Exception e) {
			Logger.log("Error Parsing remitAPI : - ", "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", e, Logger.CRITICAL);
		}

		String requestData = crunchifyBuilder.toString();

		Logger.log(" encrypt requestData :: " + requestData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
	      String lsData = "";

		try 
		{
			JSONObject obj = new JSONObject(requestData);
 			lsData = obj.getString("data");
		} catch (Throwable e1) {
			Logger.log(" Error in JSONObject read ", "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", e1, Logger.CRITICAL);
		}
		
		Logger.log(" encrypt requestData :: " + lsData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
				
		EncryptDecryptRXMAPI tp = new EncryptDecryptRXMAPI();
		String asVenodrToken = "7474";
		
		byte[] lsEncryptedTokenBytes = null;
		
		try
		{
			lsEncryptedTokenBytes = Base64.decodeBase64(token.getBytes());
		}
		catch(Throwable t)
		{
			Logger.log(" Error in decodeBase64 token : " + lsEncryptedTokenBytes, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL);
		}
		
		Logger.log(" lsEncryptedTokenBytes : " + lsEncryptedTokenBytes, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
		
		byte[] lsEncryptedBodyByte = null;
		
		try
		{
			lsEncryptedBodyByte = Base64.decodeBase64(lsData.getBytes());

			Logger.log(" lsEncryptedBodyByte : " + lsEncryptedBodyByte, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in decodeBase64 requestData : "  , "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL);
		}
		
		byte[] lsDecryptedTokenByte = null;
		
		try
		{
			lsDecryptedTokenByte = tp.doDecryptWithPrvtKey(lsEncryptedTokenBytes);

			Logger.log(" lsDecryptedTokenByte : " + lsDecryptedTokenByte, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in doDecryptWithPrvtKey lsEncryptedTokenBytes : " , "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL);
		}
		
		String lsFinalToken = "";
		
		try
		{
			lsFinalToken = new String(lsDecryptedTokenByte);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in lsDecryptedTokenByte : " + lsDecryptedTokenByte, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL);
		}
		
		Logger.log(" lsFinalToken : " + lsFinalToken, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
		
		String lsFinalRequest = "";
		
		try
		{
			lsFinalRequest = tp.doDecryptWithKey(lsFinalToken, lsEncryptedBodyByte);
		}
		catch(Throwable t)
		{
			Logger.log(" Error in doDecryptWithKey : " + lsFinalToken, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL);
		}
		
		Logger.log(" lsFinalRequest : " + lsFinalRequest + "\n lsEncryptedBodyByte : " + lsEncryptedBodyByte, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
		
		requestData =  lsFinalRequest;
		Logger.log(" Decrypt received requestData : " + requestData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);

		String webName		= EnvProperties.getValue("WEB_NAME");
		String ipAddress	= "127.0.0.0";
		String hostAddress	= request.getHeader("True-Client-IP") == null ? (request.getRemoteAddr() == null ? "" : request.getRemoteAddr()) : request.getHeader("True-Client-IP");
		
		Logger.log(" remitAPI hostAddress : " + hostAddress, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);

		ArrayList reqData = new ArrayList();
		String responseData = "";

		reqData.add(requestData);
		reqData.add("JSON");
		reqData.add(webName);
		reqData.add(hostAddress);
		reqData.add("RXM");
		
		long startAPITime = System.currentTimeMillis();
		
		try
	 	{
			RXMAPPRequestHandler rxmAppReqHandler = new RXMAPPRequestHandler();
			responseData = rxmAppReqHandler.transferRequestHandler(reqData);
	 	}
	 	catch(Exception e)
		{
	 		responseData = "Invalid Request";
	 		Logger.log("Error in transferRequestHandler remitAPI :" + reqData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", e, Logger.CRITICAL, (String)reqData.get(4));
		}	

		long stopAPITime 	= System.currentTimeMillis();
		double timeRequired = ((stopAPITime - startAPITime)/1000.0);
		
		Logger.log(" Simple remitAPI responseData :: " + responseData , "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));
		
		byte[] lsEncryptedRequestBodyWithKey = null;

		try
		{
			lsEncryptedRequestBodyWithKey = tp.doEncyptWithKey(asVenodrToken, responseData,(String)reqData.get(4));
		}
		catch(Throwable t)
		{
			Logger.log(" Error in doEncyptWithKey responseData : " + lsEncryptedRequestBodyWithKey, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL, (String)reqData.get(4));
		}
		
		Logger.log(" lsEncryptedRequestBodyWithKey : " + lsEncryptedRequestBodyWithKey, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));
		
		byte[] lsEncryptedToken = null;

		try
		{
			lsEncryptedToken = tp.doEncyptWithPubKey(asVenodrToken.getBytes(),(String)reqData.get(4));
		}
		catch(Throwable t)
		{
			Logger.log(" Error in doEncyptWithPubKey asVenodrToken : " + asVenodrToken, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL, (String)reqData.get(4));
		}
		
		Logger.log(" lsEncryptedToken : " + lsEncryptedToken, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));
		
		String lsVendorsEncryptedToken1 = "";
		
		try
		{
			lsVendorsEncryptedToken1 = new String (Base64.encodeBase64(lsEncryptedToken));
		}
		catch(Throwable t)
		{
			Logger.log(" Error in encodeBase64 lsEncryptedToken : " + lsEncryptedToken, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL, (String)reqData.get(4));
		}
		
		Logger.log(" lsVendorsEncryptedToken1 : " + lsVendorsEncryptedToken1, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));
		

		String lsEncryptedData= "";
		
		try
		{
			lsEncryptedData = new String (Base64.encodeBase64(lsEncryptedRequestBodyWithKey));
		}
		catch(Throwable t)
		{
			Logger.log(" Error in encodeBase64 lsEncryptedRequestBodyWithKey : " + lsEncryptedRequestBodyWithKey, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", t, Logger.CRITICAL, (String)reqData.get(4));
		}
		
		Logger.log(" lsEncryptedData : " + lsEncryptedData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));
		
		
		responseData = lsEncryptedData;
		
		responseData = "{\"responseData\":\""+responseData+"\"}";
		
	 	Logger.log(" Encrypted remitAPI responseData : " + responseData + "\n timeRequired (in seconds) : " + timeRequired + " \n\n *********************************************  END ********************************************* ", "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));

		// return HTTP response 200 in case of success
		//return Response.status(200).entity(responseData.toString()).build();
		return Response.status(200).header("token", lsVendorsEncryptedToken1).entity(responseData.toString()).build();
	}*/
	
	/*@POST
	@Path("/remitAPIPlainText")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
	public Response getRXMRemitAPIPlainText(InputStream incomingData, @Context HttpServletRequest request)
	{
		StringBuilder crunchifyBuilder = new StringBuilder();
		try 
		{
			BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
			String line = null;
			while ((line = in.readLine()) != null)
			{
				crunchifyBuilder.append(line);
			}
		}
		catch (Exception e)
		{
			Logger.log("Error Parsing remitAPI : - ", "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", e, Logger.CRITICAL);
		}

		String requestData = crunchifyBuilder.toString();

		Logger.log(" encrypt requestData :: " + requestData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);
	    
		String webName		= EnvProperties.getValue("WEB_NAME");
		String ipAddress	= "127.0.0.0";
		String hostAddress	= request.getHeader("True-Client-IP") == null ? (request.getRemoteAddr() == null ? "" : request.getRemoteAddr()) : request.getHeader("True-Client-IP");
		
		Logger.log(" remitAPI hostAddress : " + hostAddress, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO);

		ArrayList reqData = new ArrayList();
		String responseData = "";

		reqData.add(requestData);
		reqData.add("JSON");
		reqData.add(webName);
		reqData.add(hostAddress);
		reqData.add("RXM");
		
		long startAPITime = System.currentTimeMillis();
		
		try
	 	{
			RXMAPPRequestHandler rxmAppReqHandler = new RXMAPPRequestHandler();
			responseData = rxmAppReqHandler.transferRequestHandler(reqData);
	 	}
	 	catch(Exception e)
		{
	 		responseData = "Invalid Request";
	 		Logger.log("Error in transferRequestHandler remitAPI :" + reqData, "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", e, Logger.CRITICAL, (String)reqData.get(4));
		}	

		long stopAPITime 	= System.currentTimeMillis();
		double timeRequired = ((stopAPITime - startAPITime)/1000.0);
		
	 	Logger.log(" Encrypted remitAPI responseData : " + responseData + "\n timeRequired (in seconds) : " + timeRequired + " \n\n *********************************************  END ********************************************* ", "RXMRemitMobileAPIService.java", "RXMRemitMobileAPIService", null, Logger.INFO, (String)reqData.get(4));

		// return HTTP response 200 in case of success
		return Response.status(200).entity(responseData.toString()).build();
	}*/

	private static String getClientIp(HttpServletRequest request) {

		String remoteAddr = "";

		if (request != null) {
			remoteAddr = request.getHeader("True-Client-IP");
			if (remoteAddr == null || "".equals(remoteAddr)) {
				remoteAddr = request.getHeader("X-FORWARDED-FOR");
				if (remoteAddr == null || "".equals(remoteAddr)) {
					remoteAddr = request.getRemoteAddr();
				}
			}
		}

		return remoteAddr;
	}

	@Path("/avenues/webCollectCallback")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response callBackRes(InputStream incomingData, @Context HttpServletRequest request,
			@Context HttpServletResponse response) {
		response.setHeader("X-Frame-Options", "SAMEORIGIN");
		response.setHeader("X-Content-Type-Options", "nosniff");

		String dcbUpiIp = EnvProperties.getPropertyValue("DCB_UPI_IP") == null ? ""
				: EnvProperties.getPropertyValue("DCB_UPI_IP");
		String whiteListedIps[] = dcbUpiIp.split(",");
		List<String> ips = new ArrayList<String>();
		ips = Arrays.asList(whiteListedIps);

		if (ips.contains(getClientIp(request))) {
			/*StringBuilder crunchifyBuilder = new StringBuilder();
			try {
				BufferedReader in = new BufferedReader(new InputStreamReader(incomingData));
				String line = null;
				while ((line = in.readLine()) != null) {
					crunchifyBuilder.append(line);
				}
			} catch (Exception e) {
				Logger.log("Exception : " + e, "upiPayAction.jsp", "upiPayActionCallback", null, Logger.INFO);
				return Response.status(403).entity("Invalid Requst data").build();
			}

			String requestDataEnc = crunchifyBuilder.toString();
			String requestData = "";

			Logger.log("encrypted req of callBack Api : " + requestDataEnc.trim(), "upiPayAction.jsp",
					"upiPayActionCallback", null, Logger.INFO);
			try 
			{
				requestData = SendRequest.decryptCallBack(requestDataEnc);
			}
			catch(Exception e)
			{
				Logger.log("error in dec of req of callBack Api : " + e, "upiPayAction.jsp",
						"upiPayActionCallback", null, Logger.INFO);
				return Response.status(406).entity("Invalid Request").build();
			}
			Logger.log("decrypted request of callBack Api : " + requestData.trim(), "upiPayAction.jsp",
					"upiPayActionCallback", null, Logger.INFO);
			JSONObject jsonRes;
			String responseCode = "", result = "", checksum = "", aggregatorId = "", merchantId = "", txnid = "",
					amount = "", remarks = "", txntype = "", payervpa = "", payeevpa = "", debitaccount = "",
					debitifsc = "", creditaccount = "", creditifsc = "", refid = "", remitterName = "", rrn = "";
			try {
				jsonRes = new JSONObject(requestData);
				responseCode = jsonRes.getString("responseCode");
				result = jsonRes.getString("result");
				checksum = jsonRes.getString("checksum");

				JSONObject jsonResData = jsonRes.getJSONObject("data");
				aggregatorId = jsonResData.getString("aggregatorId");
				merchantId = jsonResData.getString("merchantId");
				txnid = jsonResData.getString("txnid");
				amount = jsonResData.getString("amount");
				remarks = jsonResData.getString("remarks");
				txntype = jsonResData.getString("txntype");
				payervpa = jsonResData.getString("payervpa");
				payeevpa = jsonResData.getString("payeevpa");
				debitaccount = jsonResData.getString("debitaccount");
				debitifsc = jsonResData.getString("debitifsc");
				creditaccount = jsonResData.getString("creditaccount");
				creditifsc = jsonResData.getString("creditifsc");
				refid = jsonResData.getString("refid");
				remitterName = jsonResData.getString("remitterName");
				rrn = jsonResData.getString("rrn");
			} catch (Exception e) {
				Logger.log("JSONException : " + e, "upiPayAction.jsp", "upiPayActionCallback", null, Logger.INFO);
				return Response.status(406).entity("Invalid json request").build();
			}

			try {
				PayCallback res = new PayCallback();

				Data data = new Data();
				data.setAggregatorId(aggregatorId);
				data.setMerchantId(merchantId);
				data.setTxnid(txnid);
				data.setAmount(amount);
				data.setRemarks(remarks);
				data.setTxntype(txntype);
				data.setPayervpa(payervpa);
				data.setPayeevpa(payeevpa);
				data.setDebitaccount(debitaccount);
				data.setDebitifsc(debitifsc);
				data.setCreditaccount(creditaccount);
				data.setCreditifsc(creditifsc);
				data.setRefid(refid);
				data.setRemitterName(remitterName);
				data.setRrn(rrn);

				res.setResponseCode(responseCode);
				res.setResult(result);
				res.setChecksum(checksum);
				res.setData(data);

				int updateResult = -1;
				String checksome = res.getChecksum();
				Logger.log("checksome : " + checksome, "upiPayAction.java", "upiPayActionCallback", null, Logger.INFO);
				boolean check = Checksum.checkValue(checksome, res);
				if (check)
					updateResult = ProcessResponse.updateUpiDtlsCallBackRes(res, requestData.trim());
				else
					updateResult = -7;

				if (updateResult == -7) 
				{
					Logger.log("Checksum error : " + updateResult, "upiPayAction.java", "upiPayActionCallback", null,Logger.INFO);
					return Response.status(406).build();
				} else if (updateResult == -1)
					return Response.status(406).build();
				else
					return Response.status(200).build();
			} catch (Exception e) {
				Logger.log("Exception error : " + e, "upiPayAction.java", "upiPayActionCallback", null, Logger.INFO);
				return Response.status(500).entity("Server Error").build();
			}*/
		} else {
			Logger.log("ip blocked : " + getClientIp(request), "upiPayAction.jsp", "upiPayActionCallback", null,Logger.INFO);
			return Response.status(403).build();
		}
		
		return Response.status(200).build();
	}	
}