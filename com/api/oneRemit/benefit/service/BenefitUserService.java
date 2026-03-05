package com.api.oneRemit.benefit.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response;

import com.api.oneRemit.benefit.ResponseObject;
import com.api.oneRemit.benefit.entity.AcknowledgeTransactionDTO;
import com.api.oneRemit.benefit.entity.AddBeneficiaryDTO;
import com.api.oneRemit.benefit.entity.BenefitPurposeDTO;
import com.api.oneRemit.benefit.entity.BenefitRecvCountryDTO;
import com.api.oneRemit.benefit.entity.DetailsFromRoutingEngineDTO;
import com.api.oneRemit.benefit.entity.FundSourcesDTO;
import com.api.oneRemit.benefit.entity.GetBankBranchListDTO;
import com.api.oneRemit.benefit.entity.GetBankListDTO;
import com.api.oneRemit.benefit.entity.GetBenficiaryAsPerCountryDTO;
import com.api.oneRemit.benefit.entity.GetCountryStateListDTO;
import com.api.oneRemit.benefit.entity.GetQuoteMTDTO;
import com.api.oneRemit.benefit.entity.GetStateCityListDTO;
import com.api.oneRemit.benefit.entity.SaveMTTransactionDTO;
import com.api.oneRemit.benefit.entity.TransactionListDTO;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.webapi.entity.BankBranchRequestDTO;
import com.api.remitGuru.webapi.entity.BankListRequestDTO;
import com.api.remitGuru.webapi.entity.CheckAmountRequestDTO;
import com.api.remitGuru.webapi.entity.CityRequestDTO;
import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.ExchnageRateResponseDTO;
import com.api.remitGuru.webapi.entity.PurposeListRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiveModeRequestDTO;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;
import com.api.remitGuru.webapi.entity.RecvCountryRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.SendOtpRequestDTO;
import com.api.remitGuru.webapi.entity.SenderDataResponseDTO;
import com.api.remitGuru.webapi.entity.StateRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionListRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionResponseDTO;
import com.api.remitGuru.webapi.entity.TransfastTxnRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.entity.VerificationTokenResponseDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpRequestDTO;
import com.api.remitGuru.webapi.entity.VerifyOtpResponseDTO;
import com.api.remitGuru.webapi.service.Country;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.service.Receiver;
import com.api.remitGuru.webapi.service.Transactions;
import com.api.remitGuru.webapi.service.User;

public class BenefitUserService {

	public void getCustomerInfo() {
		
		// create request object needed by ORP service and populate required fields	
		// call ORP service layer
		// Map ORP response to Benefit Response Object
		// return response
	}
	
	public Response generateToken(String groupId,String loginId,HttpServletRequest request)
	{
		ResponseObject er =new ResponseObject();
		String verificationToken = "";
		try {
			
			//verificationToken = FossilToken.generateToken(email,groupId);
			Map<String, String> tokenMap = new HashMap<>();
			
			User user = new User();
			
//			ORP generate token
			verificationToken = user.generateTokenForBenefit(groupId,loginId);
			
			tokenMap.put("token", verificationToken);
			
			if(verificationToken.equals(""))
			{
				er.setStatus("OK-"+Response.Status.OK.getStatusCode());
				er.setData(tokenMap);
				er.setMessages(Arrays.asList("Invalid credentials."));
				return Response.status(200).entity(er).build();
			}
			
			er.setStatus("OK-"+Response.Status.OK.getStatusCode());
			er.setData(tokenMap);
			return Response.status(200).entity(er).build();
			
		} catch (Exception e) {
			er.setStatus("ERROR-"+Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
			er.setMessages(Arrays.asList("Unable to generate token. Please try again."));
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()).entity(er).build();
		}
	}

	public Response getRecvCountryList(String groupId,HttpServletRequest request) throws Throwable {
		
		Country countryService = new Country();
		
		RecvCountryRequestDTO remitAPIReqDto = new RecvCountryRequestDTO();
		
		long time = new Date().getTime();
			
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("RECVCOUNTRYLIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setSendCountry("BH");
		
		UserDataListResponseDTO dataList = countryService.getGroupCountryCurrencyReceivingList(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();
		
		Response res = null ;
		
		if(null == dataList || "F".equals(dataList.getStatus()))
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String,String>> recvCntList  = (ArrayList<Map<String, String>>) dataList.getResponseData();
	    	
			ArrayList<Map<String,String>> latestList = new ArrayList<>();
			
			
			Map<String, String> latest = new HashMap<String, String>();
			if(null != recvCntList && recvCntList.size() > 0)
			{
				for(int i=0;i<recvCntList.size();i++)
				{
					Map<String, String> temp = recvCntList.get(i);
					latest = new HashMap<String, String>();
					
					latest.put("recvCurrencyCode", temp.get("recvCurrency"));
					latest.put("countryName", temp.get("countryName"));
					latest.put("recvCountryCode", temp.get("recvCountry"));
					
					latestList.add(latest);
				}
			}
			
			if(null != latestList && latestList.size()  > 0)
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setData(latestList);
				res =  Response.status(200).entity(er).build();
			}
			else
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}
	
		return res;
	}

	public Response getDeliveryOptions(String groupId, BenefitRecvCountryDTO recvCountry,HttpServletRequest request) throws Throwable {
		
		Receiver recvService = new Receiver();
		
		ReceiveModeRequestDTO remitAPIReqDto = new ReceiveModeRequestDTO();
		
		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("RECVMODE");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setCountryCode(recvCountry.getRecvCountryCode());
		remitAPIReqDto.setCurrencyCode(recvCountry.getRecvCurrencyCode());
		
		UserDataListResponseDTO dataList = recvService.getGroupCountryCurrencyReceiveModeList(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();
		
		Response res = null ;
		
		if(null == dataList || "F".equals(dataList.getStatus()))
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			er.setData(Arrays.asList());
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String,String>> recModeList  = (ArrayList<Map<String, String>>) dataList.getResponseData();
	    	
			ArrayList<Map<String,String>> latestList = new ArrayList<>();
			
			Map<String, String> latest = new HashMap<String, String>();
			
			if(null != recModeList && recModeList.size() > 0)
			{
				for(int i=0;i<recModeList.size();i++)
				{
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();
					
					if("CP".equals(temp.get("recvModeCode")) || "DC".equals(temp.get("recvModeCode")))
					{
						if("CP".equals(temp.get("recvModeCode")))
						{
							latest.put("deliveryType","CPS");
						}
						else if("DC".equals(temp.get("recvModeCode")))
						{
							latest.put("deliveryType", "CTS");
						}
						else
						{
							latest.put("deliveryType", temp.get("recvModeCode"));
						}
						latest.put("name", temp.get("recvMode"));
						
						latestList.add(latest);
					}
				}
			}

			if (null != latestList && latestList.size() > 0) {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setData(latestList);
				res = Response.status(200).entity(er).build();
			} else {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setData(Arrays.asList());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response getPurposeList(String groupId, BenefitPurposeDTO purpose,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		PurposeListRequestDTO remitAPIReqDto = new PurposeListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("PURPOSELISTS");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		
		if(null != purpose.getRecvCountryCode() && !"".equals(purpose.getRecvCountryCode()))
		{
			remitAPIReqDto.setRecvCountryCode(purpose.getRecvCountryCode());
		}
		else
		{
			remitAPIReqDto.setRecvCountryCode(purpose.getCorrBankCode());
		}
		
		Transactions txn = new Transactions();

		UserDataListResponseDTO dataList = txn.getGroupPurpose(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if(null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();
			

			if(null != recModeList && recModeList.size() > 0) 
			{
				for(int i = 0; i < recModeList.size(); i++) 
				{
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("purposeCode", temp.get("purposeId"));
					latest.put("purposeName", temp.get("displayName"));

					latestList.add(latest);
				}
			}

			if(null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> purposeList = new HashMap<>();
				purposeList.put("purpose", latestList);
				er.setData(purposeList);
				res = Response.status(200).entity(er).build();
			}
			else
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}
	
	public Response getBankList(String groupId, GetBankListDTO bankListdto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		BankListRequestDTO remitAPIReqDto = new BankListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("BANKLIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setCountryCode(bankListdto.getRecvCountryCode());

		Receiver recvService = new Receiver();

		UserDataListResponseDTO dataList = recvService.getBankList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if(null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		}
		else
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if(null != recModeList && recModeList.size() > 0) 
			{
				for(int i = 0; i < recModeList.size(); i++) 
				{
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("partnerBankName", temp.get("bankName"));
					latest.put("corrBankName", "");
					latest.put("disbursmentMode", "");
					latest.put("corrBankCode", bankListdto.getRecvCountryCode());
					latest.put("partnerBankCode", temp.get("bankCode"));
					latest.put("corrBankBranchCode", "");
					latest.put("isPartnerBank", temp.get("isSameBank"));

					latestList.add(latest);
				}
			}

			if(null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> bankList = new HashMap<>();
				bankList.put("partnerBanks", latestList);
				er.setData(bankList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response getBankBranchList(String groupId, GetBankBranchListDTO bankbranchlistdto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		BankBranchRequestDTO remitAPIReqDto = new BankBranchRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("BANKBRANCHES");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setBankCode(bankbranchlistdto.getPartnerBankCode());
		remitAPIReqDto.setCountryCode(bankbranchlistdto.getRecvCountry().getRecvCountryCode());

		Receiver recvService = new Receiver();

		UserDataListResponseDTO dataList = recvService.getBankBranchList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) {
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} else {
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("branchCode", temp.get("branchCode"));
					latest.put("telephoneNumber", "");
					latest.put("branchState", temp.get("bankState"));
					latest.put("contactPerson", temp.get("contact"));
					latest.put("branchAddress", temp.get("bankAddress"));
					latest.put("branchName", temp.get("branchName"));
					latest.put("bankName", temp.get("bankName"));
					latest.put("branchDistrict", temp.get("district"));
					latest.put("branchCountry", temp.get("bankCountry"));
					latest.put("branchArabicName", "");
					

					latestList.add(latest);
				}
			}

			if (null != latestList && latestList.size() > 0) {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> bankBranchList = new HashMap<>();
				bankBranchList.put("bankBranchDetails", latestList);
				er.setData(bankBranchList);
				res = Response.status(200).entity(er).build();
			} else {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response getNationalities(String groupId,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		com.api.remitGuru.webapi.entity.UserDataListRequestDTO remitAPIReqDto = new com.api.remitGuru.webapi.entity.UserDataListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("NATIONALITYLIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);

		Country cntservice = new Country();

		UserDataListResponseDTO dataList = cntservice.getNationalityList(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) {
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} else {
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();
					
					if(!("GF".equals(temp.get("countryCode")) || "MQ".equals(temp.get("countryCode"))))
					{
						latest.put("isHighRiskCountry","N");
						latest.put(temp.get("countryCode"), temp.get("nationality"));
					
						latestList.add(latest);
					}
				}
			}

			if (null != latestList && latestList.size() > 0) {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> nationalityList = new HashMap<>();
				nationalityList.put("nationalities", latestList);
				er.setData(nationalityList);
				res = Response.status(200).entity(er).build();
			} else {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}
	
	public Response  getRelationsList(String groupId,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		UserDataListRequestDTO remitAPIReqDto = new UserDataListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("RELAIONSHIPLISTS");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);

		Receiver recvService = new Receiver();

		UserDataListResponseDTO dataList = recvService.getRelationshipList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("relationCode", temp.get("relationshipValue"));
					latest.put("relationShip", temp.get("relationshipDesc"));

					latestList.add(latest);
				}
			}

			if (null != latestList && latestList.size() > 0) {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> relationsList = new HashMap<>();
				relationsList.put("relations", latestList);
				er.setData(relationsList);
				res = Response.status(200).entity(er).build();
			} else {
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}
	
	public Response getdetailsfromRoutingEngine(String groupId, DetailsFromRoutingEngineDTO routingEngineDTO,HttpServletRequest request) throws Throwable {
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);


		/*
		 * DetailsFromRoutingEngineRequestDTO remitAPIReqDto = new
		 * DetailsFromRoutingEngineRequestDTO();
		 * 
		 * remitAPIReqDto.setRequestId("1234567");
		 * remitAPIReqDto.setRequestType("PURPOSELISTS");
		 * remitAPIReqDto.setGroupId(groupId); remitAPIReqDto.setChannelId("WEB");
		 * remitAPIReqDto.setClientId(groupId);
		 * remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		 * remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request)); remitAPIReqDto.setUserId(userId);
		 * remitAPIReqDto.setBankName(routingEngineDTO.getBankName());
		 * remitAPIReqDto.setRecvCountryCode(routingEngineDTO.getRecvCountryCode());
		 * remitAPIReqDto.setRecvCurrencyCode(routingEngineDTO.getRecvCurrencyCode());
		 * remitAPIReqDto.setSendCountryCode(routingEngineDTO.getSendCountryCode());
		 * remitAPIReqDto.setSendCurrencyCode(routingEngineDTO.getSendCurrencyCode());
		 * remitAPIReqDto.setTranType(routingEngineDTO.getTranType());
		 */

		User usr = new User();

		UserDataListResponseDTO dataList = null;//usr.getSenderDetails(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if (null != recModeList && recModeList.size() > 0) 
			{
				for (int i = 0; i < recModeList.size(); i++) 
				{
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("corrBankName", temp.get("corrBankName"));
					latest.put("corrBankBranchName", temp.get("corrBankBranchName"));
					latest.put("corrBankCode", temp.get("corrBankCode"));
					latest.put("corrBankBranchCode", temp.get("corrBankBranchCode"));
					latest.put("disbursementMode", temp.get("disbursementMode"));
					latest.put("tips", temp.get("tips"));
					latest.put("tranType", temp.get("tranType"));
					latest.put("isPartnerBank", temp.get("isPartnerBank"));

					latestList.add(latest);
				}
			}

			if (null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> purposeList = new HashMap<>();
				purposeList.put("priorityBankDetails", latestList);
				er.setData(purposeList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response getFundSources(String groupId, FundSourcesDTO funddto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		UserDataListRequestDTO remitAPIReqDto = new UserDataListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("FUNDSOURCES");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);

		User usr = new User();

		UserDataListResponseDTO dataList = usr.getSourceOfFundsList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, String>> latestList = new ArrayList<>();

			Map<String, String> latest = new HashMap<String, String>();

			if (null != recModeList && recModeList.size() > 0) 
			{
				for (int i = 0; i < recModeList.size(); i++) 
				{
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, String>();

					latest.put("fundSourceCode", temp.get("sourceFundId"));
					latest.put("fundSourceName", temp.get("sourceOfFund"));

					latestList.add(latest);
				}
			}

			if (null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> purposeList = new HashMap<>();
				purposeList.put("fundSource", latestList);
				er.setData(purposeList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response getLoginOtp(String groupId, String oTPType, String resendFlag,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		SendOtpRequestDTO remitAPIReqDto = new SendOtpRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("SENDOTP");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setOtpType("LG");
		remitAPIReqDto.setResendFlag(resendFlag);
		remitAPIReqDto.setOtpService(oTPType.toUpperCase());
		
		User usr = new User();
		
		VerificationTokenResponseDTO responseDTO = new VerificationTokenResponseDTO();
		responseDTO = usr.sendOtp(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{		
			er.setStatus("ERROR-" + Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
			er.setMessages(Arrays.asList("Otp Not Sent"));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("Otp Sent Successfully."));
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}

	public Response apValidateOTPForLogin(String groupId, String oTPType, String userOTP,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		VerifyOtpRequestDTO remitAPIReqDto = new VerifyOtpRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("VERIFYOTP");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");	
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setOtpType("LG");
		remitAPIReqDto.setOtp(userOTP);
		//userId + "~" + result + "~" + otpType + "~" +eotpId + "~" +leadId + "~" + UUID.randomUUID()
		
		String verificationToken = userId+"~"+"123"+"~"+"LG"+""+"~"+""+"~"+UUID.randomUUID();
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			verificationToken = encDec.encryptString(verificationToken);
		}
		catch(Throwable t)
		{
			verificationToken = "";
			Logger.log("Error while decrypting data", "RGUser.java", "RGUser", t, Logger.CRITICAL,groupId);
		}
		
		remitAPIReqDto.setVerificationToken(verificationToken);
		
		User usr = new User();
		
		VerifyOtpResponseDTO responseDTO = new VerifyOtpResponseDTO();
		responseDTO = usr.verifyOtp(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{
			er.setStatus("NM");
			er.setMessages(Arrays.asList("Please enter valid otp which is sent to you."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
		
			er.setStatus("V");
			er.setMessages(Arrays.asList("Otp Verified Successfully."));
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}

	public Response apGetSmartMoneyLogin(String groupId, String cpr,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		RemitAPIRequestDTO remitAPIReqDto = new RemitAPIRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("SENDERDETAILS");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		
		User usr = new User();
		
		SenderDataResponseDTO responseDTO = new SenderDataResponseDTO();
		responseDTO = usr.getSenderDetails(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{		
			er.setStatus("ERROR-" + Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
			er.setMessages(Arrays.asList("CPR number not found."));
			return Response.status(200).entity(er).build();
		} 
		else 
		{
		
			Map<Object,Object> dataObj = new HashMap<Object, Object>();
			dataObj.put("employerName", "");
			dataObj.put("employerAddress", "");
			dataObj.put("docType", "CPR");
			dataObj.put("userIdDetails", userId);
			// dataObj.put("kycexpiryDate", kycexpiryDate);
			dataObj.put("loginId", responseDTO.getLoginId());
			dataObj.put("emailId", responseDTO.getEmailId());
			dataObj.put("dateOfExpiry", responseDTO.getPassportExpiryDt());
			dataObj.put("firstName", responseDTO.getFirstName());
			dataObj.put("middleName", responseDTO.getMiddleName());
			dataObj.put("lastName", responseDTO.getLastName());
			dataObj.put("formattedDOB", responseDTO.getDob());
			dataObj.put("address", responseDTO.getAddress1());
			
			er.setStatus("OK-" + "DA");
			er.setMessages(Arrays.asList("Dashboard"));
			er.setData(dataObj);
			
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}

	public Response apGetCustomerDetails(String groupId, String cpr,HttpServletRequest request) throws Throwable {
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		User usr = new User();
		
		String userId = usr.getUserIdFromLoginId(groupId, cpr);
		
		if (null == userId || "".equals(userId)) 
		{		
			er.setStatus("ERROR-E3001");
			er.setMessages(Arrays.asList("This CPR Number is not associated with an active Beyon Money account. Please sign up on Beyon Money to proceed."));
			return Response.status(200).entity(er).build();
		} 

		RemitAPIRequestDTO remitAPIReqDto = new RemitAPIRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("SENDERDETAILS");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		
		SenderDataResponseDTO responseDTO = new SenderDataResponseDTO();
		responseDTO = usr.getSenderDetails(remitAPIReqDto);
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{		
			er.setStatus("ERROR-E3001");
			er.setMessages(Arrays.asList("This CPR Number is not associated with an active Beyon Money account. Please sign up on Beyon Money to proceed."));
			return Response.status(200).entity(er).build();
		} 
		else 
		{
			String mobileNo = responseDTO.getMobileNo();
			if(mobileNo.length() > 4)
				mobileNo = "********" + mobileNo.substring(mobileNo.length()-4, mobileNo.length());
			else
				mobileNo = "********" + mobileNo;
			
			String emailId = responseDTO.getEmailId();
			if(emailId.length() > 4)
				emailId = "********" + emailId.substring(emailId.length()-4, emailId.length());
			else
				emailId = "********" + emailId;
			
			Map<Object,Object> dataObj = new HashMap<Object, Object>();
			
			dataObj.put("lastName", responseDTO.getLastName());
			dataObj.put("issuedDate","");
			dataObj.put("secondaryId","");
			dataObj.put("employerAddress", "");
			dataObj.put("occupation","");
			dataObj.put("gender", responseDTO.getGender());
			dataObj.put("debitCardNumber2","");
			dataObj.put("documentType", "CPR");
			dataObj.put("debitCardNumber3","");
			dataObj.put("mobileNumber",responseDTO.getMobileNo());
			dataObj.put("employerName", "");
			dataObj.put("idExpiryMessage", "");
			dataObj.put("emailId", responseDTO.getEmailId());
			dataObj.put("kycReviewDate", "");
			dataObj.put("passportExpiryDate", "");
			dataObj.put("idNumber", responseDTO.getLoginId());
			dataObj.put("expiryDate", responseDTO.getPassportExpiryDt());
			dataObj.put("zipPostCode", responseDTO.getZip());
			dataObj.put("placeOfIssue", "");
			dataObj.put("customerType", "");
			dataObj.put("countryCode", responseDTO.getSendCountry());
			dataObj.put("customerId", userId);
			dataObj.put("addressLine1", responseDTO.getAddress1());
			dataObj.put("kycExpiryDate", responseDTO.getPassportExpiryDt());
			dataObj.put("addressLine2", "");
			dataObj.put("passportIssueDate", "");
			dataObj.put("addressLine3", "");
			dataObj.put("addressLine4", "");
			dataObj.put("isResident", "");
			dataObj.put("regOtpMsg","OTP will be sent on your Email ID( "+emailId+") or phone number("+mobileNo+"), If this email ID and/or Mobile numbers are incorrect, please contact Customer Service Team, if correct, click on OK.");
			dataObj.put("kycProcess", "");
			dataObj.put("volumeRange", "");
			dataObj.put("passportNo", "");
			dataObj.put("placeOfBirth", "");
			dataObj.put("idIssueAt", "");
			dataObj.put("dateOfBirth", responseDTO.getDob());
			dataObj.put("idExpiryDate", responseDTO.getPassportExpiryDt());
			dataObj.put("dailyTxnAmount", "");
			dataObj.put("createdBranchId", "");
			
			dataObj.put("firstName", responseDTO.getFirstName());
			dataObj.put("amlStatus", "");
			dataObj.put("nationality", "");
			dataObj.put("idCollectionDate", "");
			dataObj.put("kycVideoConfig", "");
			dataObj.put("middleName", responseDTO.getMiddleName());
			dataObj.put("countryOfOrigin", responseDTO.getSendCountry());
			dataObj.put("cardNumber", "");
			dataObj.put("isKYCExpired", "N");
			
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("Already Registered."));
			er.setData(dataObj);
			
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}
	
	public Response getQuoteMT(String groupId, GetQuoteMTDTO quotemtdto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		ExchangeRateRequestDTO remitAPIReqDto = new ExchangeRateRequestDTO();
		ExchnageRateResponseDTO remitAPIResDto= new ExchnageRateResponseDTO();
		    	
		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("EXCHANGERATE");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		
		remitAPIReqDto.setAmount(quotemtdto.getAmount());
		remitAPIReqDto.setSendModeCode("CIP");
		remitAPIReqDto.setProgramCode("FER");
		
		if("CPS".equals(quotemtdto.getDeliveryType()))
		{	
			remitAPIReqDto.setRecvModeCode("CP");
		}
		else if("CTS".equals(quotemtdto.getDeliveryType()) || "CTA".equals(quotemtdto.getDeliveryType()))
		{	
			remitAPIReqDto.setRecvModeCode("DC");
		}
		else
		{
			remitAPIReqDto.setRecvModeCode(quotemtdto.getDeliveryType());
		}
		
		remitAPIReqDto.setRecvCountryCode(quotemtdto.getRecvCountry().getRecvCountryCode());
		remitAPIReqDto.setRecvCurrencyCode(quotemtdto.getRecvCountry().getRecvCurrencyCode());
		remitAPIReqDto.setSendCountryCode(quotemtdto.getSendCountry().getSendCountryCode());
		remitAPIReqDto.setSendCurrencyCode(quotemtdto.getSendCountry().getSendCurrencyCode());
		
		if("CalculateLocalAmount".equalsIgnoreCase(quotemtdto.getTypeOfQuote()))
		{
			remitAPIReqDto.setEnteredAmtCurrency(quotemtdto.getRecvCountry().getRecvCurrencyCode());
		}
		else
		{
			remitAPIReqDto.setEnteredAmtCurrency(quotemtdto.getSendCountry().getSendCurrencyCode());
		}
		
		if(null != quotemtdto.getBeneficiaryId() && !"".equals(quotemtdto.getBeneficiaryId()))
		{
			remitAPIReqDto.setRecvNickName(quotemtdto.getBeneficiaryId());
			remitAPIReqDto.setPageName("TXNREVIEW");
		}
		else
		{
			remitAPIReqDto.setRecvNickName("NEWRECV");
			remitAPIReqDto.setPageName("SENDMONEY");
		}

		ExchangeRate2 exchangerateresser = new  ExchangeRate2();
	
		ExchnageRateResponseDTO dataList = exchangerateresser.calculateTxnValue(remitAPIReqDto, remitAPIResDto);
	
		ResponseObject er = new ResponseObject();
		
		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			if("RLERR1102".equals(dataList.getErrorCode()))//daily
			{
				er.setStatus("ERROR-907");
				er.setMessages(Arrays.asList(dataList.getErrorMessage()));
				res = Response.status(200).entity(er).build();
			}
			else if("RLERR1106".equals(dataList.getErrorCode()))//monthly
			{
				er.setStatus("ERROR-908");
				er.setMessages(Arrays.asList(dataList.getErrorMessage()));
				res = Response.status(200).entity(er).build();
			}
			else if("4103".equals(dataList.getErrorCode()))//recevier block msg
			{
				er.setStatus("ERROR-909");
				er.setMessages(Arrays.asList(dataList.getErrorMessage()));
				res = Response.status(200).entity(er).build();
			}
			else if("OLERR1001".equals(dataList.getErrorCode()))//per txn amount occupation
			{
				er.setStatus("ERROR-910");
				er.setMessages(Arrays.asList("You've exceeded the transfer limit."));
				res = Response.status(200).entity(er).build();
			}
			else if("OLERR1002".equals(dataList.getErrorCode()))//daily occupation
			{
				er.setStatus("ERROR-911");
				er.setMessages(Arrays.asList("You've exceeded the daily limit."));
				res = Response.status(200).entity(er).build();
			}
			else if("OLERR1003".equals(dataList.getErrorCode()))//monthly occupation
			{
				er.setStatus("ERROR-912");
				er.setMessages(Arrays.asList("You've exceeded the monthly limit."));
				res = Response.status(200).entity(er).build();
			}
			else if("OLERR1201".equals(dataList.getErrorCode()))//no of txn occupation
			{
				er.setStatus("ERROR-913");
				er.setMessages(Arrays.asList("You've exceeded the number of transactions limit."));
				res = Response.status(200).entity(er).build();
			}
			else
			{
				er.setStatus("ERROR-906");
				er.setMessages(Arrays.asList("Oops! The sent amount is less than the minimum allowed amount. Please increase it to proceed."));
				res = Response.status(200).entity(er).build();	
			}
		} 
		else 
		{
			Map<String, String> latestList = new HashMap();

			Map<String, String> latest = new HashMap<String, String>();
			
			latest.put("rate", dataList.getExRate());
			latest.put("commission", dataList.getFee());
			latest.put("fxAmount",dataList.getRecvAmount());
			
			latest.put("amountAfterVAT", dataList.getTotalFee());
			latest.put("amountBeforeVAT", dataList.getFee());
			latest.put("localAmount", dataList.getSendAmount());
			latest.put("localCurrency",dataList.getSendCurrencyCode());
			latest.put("otherFees", "0");
			latest.put("serviceTax", "0");
			latest.put("subsidyAmount", "0.000");
			latest.put("totalSettlementAmount",dataList.getAmountPayable());
			latest.put("vatAmount",dataList.getFeeTax());
			latest.put("vatPercentage", dataList.getFeeTaxPercentage());
			latest.put("fxCurrency", dataList.getRecvCurrencyCode());
			latest.put("displayRate", dataList.getDisplayExRate());
			
			latest.put("videokycStatus","N");
			latest.put("maxAmount", "0");
			latest.put("vKYCMessage", "");
			latest.put("multiplicationFactorRate", "0.00");	
			
			if(null != quotemtdto.getBeneficiaryId() && !"".equals(quotemtdto.getBeneficiaryId()))
			{
				String exRateToken = dataList.getExRateToken() + "~"+quotemtdto.getTypeOfQuote()+ "~"+quotemtdto.getAmount();
				
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				exRateToken = encDec.encryptString(exRateToken);
				
				latest.put("exRateToken", exRateToken);	
			}
			
			er.setData(latest);

			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList());
			res = Response.status(200).entity(er).build();
		}

		return res;
	}
	
	public Response addBeneficiary(String groupId, AddBeneficiaryDTO addBeneficiaryDto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Receiver recvService = new Receiver();

		ReceiverRequestDTO remitAPIReqDto = new ReceiverRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("RECEIVERADD");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
	
		remitAPIReqDto.setFirstName(addBeneficiaryDto.getFirstName());
		remitAPIReqDto.setLastName(addBeneficiaryDto.getLastName());
		remitAPIReqDto.setRelationship(addBeneficiaryDto.getRelation());
		remitAPIReqDto.setMiddleName(addBeneficiaryDto.getMiddleName());
		remitAPIReqDto.setMiddleName(addBeneficiaryDto.getMiddleName());
	
		com.api.remitGuru.component.util.RGUtil rgUtil = new com.api.remitGuru.component.util.RGUtil();
		remitAPIReqDto.setNickName(""+rgUtil.generateOtp(6));
		
		remitAPIReqDto.setAddress1(addBeneficiaryDto.getAddress());
		remitAPIReqDto.setState("NA");
		remitAPIReqDto.setCity("NA");
		remitAPIReqDto.setZipcode("");
		
		if(null != addBeneficiaryDto.getMobile() && !"".equals(addBeneficiaryDto.getMobile())) 
		{
			ArrayList countryInfo = new ArrayList();
			CountryController countryCntrl = new CountryController();
			
			try
			{
				countryInfo = countryCntrl.getCountryDetails(addBeneficiaryDto.getCountryCode(),groupId);
			}
			catch(Throwable t)
			{
				Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "API_User.java", "UserEP", t, Logger.CRITICAL, groupId);
			}
			
			if(countryInfo != null && countryInfo.size() > 0)
			{
				String [] temp	= (String [])countryInfo.get(0);			 
				String countryPhoneCode		= (temp[3] == null) ? "" : temp[3];
				remitAPIReqDto.setMobileCountryCode(countryPhoneCode);
			}
			
			remitAPIReqDto.setMobileNo(addBeneficiaryDto.getMobile().replace("+", ""));
		}
		
		if("CTA".equals(addBeneficiaryDto.getTranCode())|| "EZT".equals(addBeneficiaryDto.getTranCode())) 
		{
				remitAPIReqDto.setRecvMode("DC");
		} 
		else if (addBeneficiaryDto.getTranCode().equals("EZC")) 
		{
				remitAPIReqDto.setRecvMode("CP");
		}
		else if("CPS".equals(addBeneficiaryDto.getTranCode()))
		{	
			remitAPIReqDto.setRecvMode("CP");
		}
		else if("CTS".equals(addBeneficiaryDto.getTranCode()))
		{	
			remitAPIReqDto.setRecvMode("DC");
		}
		else
		{
			remitAPIReqDto.setRecvMode(addBeneficiaryDto.getTranCode());
		}
		
		remitAPIReqDto.setAccountHolderName((addBeneficiaryDto.getFirstName() + " " + addBeneficiaryDto.getLastName()).trim());
		remitAPIReqDto.setAccountType("S");
		remitAPIReqDto.setBankName(addBeneficiaryDto.getPartnerBankName());
		remitAPIReqDto.setBranchCode(addBeneficiaryDto.getBranchCode());
		remitAPIReqDto.setBankBranch(addBeneficiaryDto.getBranchName());
		remitAPIReqDto.setBankAddress("NA");
		remitAPIReqDto.setBankState("NA");
		remitAPIReqDto.setBankCity("NA");
		remitAPIReqDto.setAccountNo(addBeneficiaryDto.getAccountNumber());
		remitAPIReqDto.setRecvCurrency(addBeneficiaryDto.getAccountCurrency());
		remitAPIReqDto.setRecvCountry(addBeneficiaryDto.getCountryCode());
		remitAPIReqDto.setReceiverType("INDIVIDUAL");
		remitAPIReqDto.setNationality(addBeneficiaryDto.getNationality());
		remitAPIReqDto.setTwofa("N");
		remitAPIReqDto.setIsSameBank("N");
		
		VerificationTokenResponseDTO dataList = recvService.addReceiver2(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("beneficiary addition failed"));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			Map<String,Object> latestList = new LinkedHashMap<>();

			Map<String, String> latest = new LinkedHashMap<>();
			
			Map<String, Object> beneData = new LinkedHashMap<>();
			
			latest.put("recvCountryCode", addBeneficiaryDto.getCountryCode());
			latest.put("recvCurrencyCode", addBeneficiaryDto.getAccountCurrency());
			
			latestList.put("recvCountry", latest);
			
			latestList.put("beneficiaryName", addBeneficiaryDto.getFirstName() + " " + addBeneficiaryDto.getLastName());
			
			beneData.put("beneData", latestList);
			
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			
			er.setData(beneData);
			er.setMessages(Arrays.asList("Beneficiary added successfully."));
			res = Response.status(200).entity(er).build();
		}

		return res;
	}
	
	public Response getCountryState(String groupId, GetCountryStateListDTO getCountryStatedto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Country stateservice = new Country();

		StateRequestDTO remitAPIReqDto = new StateRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("STATELIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setCountryCode(getCountryStatedto.getCountryCode());
		remitAPIReqDto.setKeyword(getCountryStatedto.getKeyword());

		UserDataListResponseDTO dataList = stateservice.getState(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		}
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, Object>> latestList = new ArrayList<>();

			Map<String, Object> latest = new HashMap<String, Object>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, Object>();
					
					Map stateList = new HashMap<String, String>();
					stateList.put("state", temp.get("state"));
					stateList.put("stateCode", temp.get("stateCode"));
					
					latestList.add(stateList);
				}
			}
			

			if (null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> stateList = new HashMap<>();
				stateList.put("StateList", latestList);
				
				er.setData(stateList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	
	public Response getStateCity(String groupId, GetStateCityListDTO getStateCitydto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Country cityservice = new Country();

		CityRequestDTO remitAPIReqDto = new CityRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("CITILIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setCountryCode(getStateCitydto.getCountryCode());
		remitAPIReqDto.setStateCode(getStateCitydto.getStateCode());
		remitAPIReqDto.setKeyword(getStateCitydto.getKeyword());

		UserDataListResponseDTO dataList = cityservice.getStateCity(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		}
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, Object>> latestList = new ArrayList<>();

			Map<String, Object> latest = new HashMap<String, Object>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, Object>();
					
					Map cityDetails = new HashMap<String, String>();
					cityDetails.put("city", temp.get("city"));
					cityDetails.put("cityCode", temp.get("cityCode"));
					

					latestList.add(cityDetails);
				}
			}

			if (null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> cityList = new HashMap<>();
				cityList.put("CityList", latestList);
				
				er.setData(cityList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}
	
	
	
	public Response apGetBeneficiaryAsPerCountry(String groupId, GetBenficiaryAsPerCountryDTO getBenAsPerContDto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Receiver recvService = new Receiver();

		UserDataListRequestDTO remitAPIReqDto = new UserDataListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("GETRECVLIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setStartIndex("");
		remitAPIReqDto.setRecordsPerRequest("");
		remitAPIReqDto.setCountryCode(getBenAsPerContDto.getCountryCode());
		remitAPIReqDto.setCurrencyCode(getBenAsPerContDto.getCurrencyCode());

		UserDataListResponseDTO dataList = recvService.getReceiverList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		}
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			ArrayList<Map<String, Object>> latestList = new ArrayList<>();

			Map<String, Object> latest = new HashMap<String, Object>();

			if (null != recModeList && recModeList.size() > 0) {
				for (int i = 0; i < recModeList.size(); i++) {
					Map<String, String> temp = recModeList.get(i);
					latest = new HashMap<String, Object>();
					
					if("MW".equals(temp.get("recvModeCode")))
					{
						continue;
					}
					
					String onlyNumber = "";
					
					if(null != temp.get("mobileNo") && !"".equals(temp.get("mobileNo")))
					{
						if(temp.get("mobileNo").indexOf("-") > -1)
						{
							onlyNumber = "+"+temp.get("mobileNo").replace("-", "");
						}
					}
					
					Map beneDetails = new HashMap<String, String>();
				
					String relationshipVaue = temp.get("relationshipValue");

					beneDetails.put("beneficiaryRelation", relationshipVaue);
					beneDetails.put("corrBankName", "");
					beneDetails.put("country", temp.get("countryCode"));
					
					if(null != temp.get("address") &&  !"".equals(temp.get("address")))
					{
						if("NA".equals(temp.get("address")))
						{
							beneDetails.put("address","");
						}
						else
						{
							beneDetails.put("address", temp.get("address"));
						}
					}
					else
					{
						beneDetails.put("address","");
					}
					
					beneDetails.put("telephoneNumber", onlyNumber);
					beneDetails.put("idType", "");
					beneDetails.put("purpose", "");
					beneDetails.put("branchName", temp.get("bankBranch"));
					beneDetails.put("bankName", temp.get("bankName"));
					beneDetails.put("accountNumber", temp.get("unMaskedAccountNo"));
					beneDetails.put("idNumber", "");
					
					if("DC".equals(temp.get("recvModeCode")))
					{	
						beneDetails.put("corrBankcode", temp.get("countryCode"));
					}
					else
					{
						beneDetails.put("corrBankcode", "");
					}
					
					beneDetails.put("tips", "");
					beneDetails.put("fundSource", "");
					
					if("CP".equals(temp.get("recvModeCode")))
					{	
						beneDetails.put("transactionType", "CPS");
					}
					else if("DC".equals(temp.get("recvModeCode")))
					{	
						beneDetails.put("transactionType", "CTS");
					}
					else
					{
						beneDetails.put("transactionType", temp.get("recvModeCode"));
					}
					
					beneDetails.put("branchCode", temp.get("branchCode"));
					beneDetails.put("isVATEnabled","");
					beneDetails.put("nationality", temp.get("nationality"));
					
					beneDetails.put("beneficiaryName", temp.get("firstName") + " " + temp.get("lastName"));
					beneDetails.put("beneficiaryType", "I");
					beneDetails.put("bbranchCode", "");
					beneDetails.put("beneficiaryID",  temp.get("nickName"));
					
					latest.put("beneficiaryDetails", beneDetails);
					
					latest.put("bankCode", "");
					latest.put("beneficiaryName", temp.get("firstName") + " " + temp.get("lastName"));
					
					if("CP".equals(temp.get("recvModeCode")))
					{	
						latest.put("beneficiaryType", "CASH");
					}
					else if("DC".equals(temp.get("recvModeCode")))
					{	
						latest.put("beneficiaryType", "CREDIT");
					}
					else
					{
						latest.put("beneficiaryType", temp.get("recvModeCode"));
					}
					
					latest.put("isBlocked", "");
					latest.put("bankName", temp.get("bankName"));
					
					if("CP".equals(temp.get("recvModeCode")))
					{	
						latest.put("tranCode", "CPS");
					}
					else if("DC".equals(temp.get("recvModeCode")))
					{	
						latest.put("tranCode", "CTS");
					}
					else
					{
						latest.put("tranCode", temp.get("recvModeCode"));
					}
					
					if("DC".equals(temp.get("recvModeCode")))
					{
						latest.put("accountNumber", temp.get("unMaskedAccountNo"));
					}
					else
					{
						latest.put("accountNumber", "");
					}
					
					latest.put("currencyCode", temp.get("currencyCode"));
					latest.put("beneficiaryID",  temp.get("nickName"));

					latestList.add(latest);
				}
			}

			if (null != latestList && latestList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> purposeList = new HashMap<>();
				purposeList.put("beneficiaries", latestList);
				er.setData(purposeList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response saveMTTransaction(String groupId, SaveMTTransactionDTO saveTransactiondto,HttpServletRequest request) throws Throwable {

		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		ExchangeRate2 trnservice = new ExchangeRate2();

		TransactionRequestDTO remitAPIReqDto = new TransactionRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("BOOKTRANSACTION");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		
		String exRateToken = saveTransactiondto.getExRateToken();
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			exRateToken = encDec.decryptString(exRateToken);
		}
		catch(Throwable t)
		{
			Logger.log("Error while decyrpting exRateToken", "Api_Transactions.java", "Transactions", t, Logger.CRITICAL, groupId);
		}
		
		String onlyToken = "",typeOfQuote = "",amount = "";
		
		if(exRateToken.contains("~"))
		{
			onlyToken = exRateToken.split("~", -1)[0];
			typeOfQuote = exRateToken.split("~", -1)[1];
			amount = exRateToken.split("~", -1)[2];
			
			remitAPIReqDto.setAmount(amount);
		}
		else
		{
			remitAPIReqDto.setAmount(saveTransactiondto.getLocalAmount());
		}
		
		remitAPIReqDto.setSendCountryCode(saveTransactiondto.getSendCountry().getSendCountryCode());
		remitAPIReqDto.setSendCurrencyCode(saveTransactiondto.getSendCountry().getSendCurrencyCode());
		remitAPIReqDto.setRecvCountryCode(saveTransactiondto.getRecvCountry().getRecvCountryCode());
		remitAPIReqDto.setRecvCurrencyCode(saveTransactiondto.getRecvCountry().getRecvCurrencyCode());
		remitAPIReqDto.setSendModeCode("CIP");
		remitAPIReqDto.setProgramCode("FER");

		if("CalculateLocalAmount".equalsIgnoreCase(typeOfQuote))
		{
			remitAPIReqDto.setEnteredAmtCurrency(saveTransactiondto.getRecvCountry().getRecvCurrencyCode());
		}
		else
		{
			remitAPIReqDto.setEnteredAmtCurrency(saveTransactiondto.getSendCountry().getSendCurrencyCode());
		}
		
		remitAPIReqDto.setOutwardFlag("N");
		remitAPIReqDto.setSourceOfFunds(saveTransactiondto.getFundSource().getFundSourceCode());
		
		if("CPS".equals(saveTransactiondto.getDeliveryType()))
		{	
			remitAPIReqDto.setRecvModeCode("CP");
		}
		else if("CTS".equals(saveTransactiondto.getDeliveryType()) || "CTA".equals(saveTransactiondto.getDeliveryType()))
		{	
			remitAPIReqDto.setRecvModeCode("DC");
		}
		else
		{
			remitAPIReqDto.setRecvModeCode(saveTransactiondto.getDeliveryType());
		}
		
		remitAPIReqDto.setRecvNickName(saveTransactiondto.getBeneList().getBeneficiaryId());
		remitAPIReqDto.setTxnType("TxnPage");
		remitAPIReqDto.setTxnPurposeId(saveTransactiondto.getPurpose().getPurposeCode());
		
		remitAPIReqDto.setExRateToken(onlyToken);
		remitAPIReqDto.setTwofa("N");
		
		TransactionResponseDTO trnresdto = new TransactionResponseDTO();


		TransactionResponseDTO dataList = trnservice.processTransaction(remitAPIReqDto,trnresdto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("Invalid data."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			Map<String, String> latest = new HashMap<String, String>();

			latest = new HashMap<String, String>();

			latest.put("tranNo", dataList.getTxnRefno());

			if (null != latest && latest.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList());
				er.setData(latest);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("Transaction Failed"));
				res = Response.status(200).entity(er).build();
			}
		}

		return res;
	}

	public Response apAcknowledgeTransaction(String groupId, AcknowledgeTransactionDTO ackTransactionDto,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Transactions tranService = new Transactions();

		RemitAPIResponseDTO dataList = null;
		if("AUTHORISE".equals(ackTransactionDto.getAction()))
		{
			TransfastTxnRequestDTO remitAPIReqDto = new TransfastTxnRequestDTO();

			long time = new Date().getTime();
			
			remitAPIReqDto.setRequestId(""+groupId+time);
			remitAPIReqDto.setRequestType("RELEASETXN");
			remitAPIReqDto.setGroupId(groupId);
			remitAPIReqDto.setChannelId("WEB");
			remitAPIReqDto.setClientId(groupId);
			remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
			remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
			remitAPIReqDto.setUserId(userId);
			remitAPIReqDto.setTxnRefNo(ackTransactionDto.getTxnRefNo());
			remitAPIReqDto.setPaymentStatus("SUCCESS");
			
			dataList = tranService.releaseTransaction(remitAPIReqDto);
		}
		else
		{
			TransactionRefNoRequestDTO remitAPIReqDto = new TransactionRefNoRequestDTO();

			long time = new Date().getTime();
			
			remitAPIReqDto.setRequestId(""+groupId+time);
			remitAPIReqDto.setRequestType("RELEASETXN");
			remitAPIReqDto.setGroupId(groupId);
			remitAPIReqDto.setChannelId("WEB");
			remitAPIReqDto.setClientId(groupId);
			remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
			remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
			remitAPIReqDto.setUserId(userId);
			remitAPIReqDto.setTxnRefNo(ackTransactionDto.getTxnRefNo());
			dataList = tranService.cancelBenefitTransaction(remitAPIReqDto);
		}

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("Acknowledged successfully."));
			res = Response.status(200).entity(er).build();
		}
		
		return res;
	}
	
	public Response apTransactionDetails(String groupId, AcknowledgeTransactionDTO ackTransactionDto,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Transactions tranService = new Transactions();

		TransactionDataResponseDTO dataList = null;
		
		TransactionRefNoRequestDTO remitAPIReqDto = new TransactionRefNoRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("TXNDETAILS");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setTxnRefNo(ackTransactionDto.getTxnRefNo());
		
		dataList = tranService.getTransactionDtl(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			Map<String, Object> beneData = new LinkedHashMap<>();
			
			beneData.put("transactionData", dataList);
			
			er.setData(beneData);
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			
			er.setMessages(Arrays.asList());
			res = Response.status(200).entity(er).build();
		}
		
		return res;
	}

	public Response apTransactionLists(String groupId, TransactionListDTO ackTransactionDto,HttpServletRequest request) {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		Transactions transService = new Transactions();

		TransactionListRequestDTO remitAPIReqDto = new TransactionListRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("TRANSLIST");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setStartIndex("-1");
		remitAPIReqDto.setRecordsPerRequest("");
		remitAPIReqDto.setTxnRefNo(ackTransactionDto.getTxnRefNo());

		UserDataListResponseDTO dataList = transService.getTransactionList(remitAPIReqDto);

		ResponseObject er = new ResponseObject();

		Response res = null;

		if (null == dataList || "F".equals(dataList.getStatus())) 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("No data found."));
			res = Response.status(200).entity(er).build();
		}
		else 
		{
			ArrayList<Map<String, String>> recModeList = (ArrayList<Map<String, String>>) dataList.getResponseData();

			if (null != recModeList && recModeList.size() > 0) 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				Map<String, ArrayList<?>> purposeList = new HashMap<>();
				purposeList.put("transactions", recModeList);
				er.setData(purposeList);
				res = Response.status(200).entity(er).build();
			} 
			else 
			{
				er.setStatus("OK-" + Response.Status.OK.getStatusCode());
				er.setMessages(Arrays.asList("No data found."));
				res = Response.status(200).entity(er).build();
			}
		}
		
		return res;
	}
	
	
	public Response apTriggerOTP(String groupId, String oTPType, String resendFlag,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		SendOtpRequestDTO remitAPIReqDto = new SendOtpRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("SENDOTP");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setOtpType("RA");
		remitAPIReqDto.setResendFlag(resendFlag);
		remitAPIReqDto.setOtpService(oTPType.toUpperCase());
		
		User usr = new User();
		
		VerificationTokenResponseDTO responseDTO = new VerificationTokenResponseDTO();
		responseDTO = usr.sendOtp(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{		
			er.setStatus("ERROR-" + Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
			er.setMessages(Arrays.asList("Otp Not Sent"));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			er.setStatus("OK-" + Response.Status.OK.getStatusCode());
			er.setMessages(Arrays.asList("Otp Sent Successfully."));
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}
	
	public Response apValidateOTP(String groupId, String oTPType, String userOTP,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		VerifyOtpRequestDTO remitAPIReqDto = new VerifyOtpRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("VERIFYOTP");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");	
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		remitAPIReqDto.setOtpType("RA");
		remitAPIReqDto.setOtp(userOTP);
		remitAPIReqDto.setAccountNo("123456");
		//userId + "~" + result + "~" + otpType + "~" +eotpId + "~" +leadId + "~" + UUID.randomUUID()
		
		String verificationToken = userId+"~"+"123"+"~"+"RA"+""+"~"+""+"~"+UUID.randomUUID();
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			verificationToken = encDec.encryptString(verificationToken);
		}
		catch(Throwable t)
		{
			verificationToken = "";
			Logger.log("Error while decrypting data", "RGUser.java", "RGUser", t, Logger.CRITICAL,groupId);
		}
		
		remitAPIReqDto.setVerificationToken(verificationToken);
		
		User usr = new User();
		
		VerifyOtpResponseDTO responseDTO = new VerifyOtpResponseDTO();
		responseDTO = usr.verifyOtp(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{
			er.setStatus("OK-" + "NM");
			er.setMessages(Arrays.asList("Please enter valid otp which is sent to you."));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
		
			er.setStatus("OK-V");
			er.setMessages(Arrays.asList(""));
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}
	
	public Response apCheckLimit(String groupId, String localAmount,HttpServletRequest request) throws Throwable {
		
		String userId = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		CheckAmountRequestDTO remitAPIReqDto = new CheckAmountRequestDTO();

		long time = new Date().getTime();
		
		remitAPIReqDto.setRequestId(""+groupId+time);
		remitAPIReqDto.setRequestType("CHECKAMTLIMIT");
		remitAPIReqDto.setGroupId(groupId);
		remitAPIReqDto.setChannelId("WEB");
		remitAPIReqDto.setClientId(groupId);
		remitAPIReqDto.setSessionId("5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk");
		remitAPIReqDto.setIpAddress(RGUtil.getIPAddressFromHTTPRequest(request));
		remitAPIReqDto.setUserId(userId);
		//remitAPIReqDto.setOtpType("RA");
		//remitAPIReqDto.setResendFlag(resendFlag);
		//remitAPIReqDto.setOtpService(oTPType.toUpperCase());
		remitAPIReqDto.setSendCountryCode("BH");
		remitAPIReqDto.setSendCurrencyCode("BHD");
		remitAPIReqDto.setSendModeCode("CIP");
		remitAPIReqDto.setProgramCode("FER");
		remitAPIReqDto.setRecvCountryCode("IN");
		remitAPIReqDto.setRecvCurrencyCode("INR");
		remitAPIReqDto.setLocalAmount(localAmount);
		
		Transactions trn = new Transactions();
		
		RemitAPIResponseDTO responseDTO = new RemitAPIResponseDTO();
		responseDTO = trn.getTransactionLimits(remitAPIReqDto);
		
		ResponseObject er = new ResponseObject();

		Response res = null;
		
		if (null == responseDTO || "F".equals(responseDTO.getStatus())) 
		{		
			er.setStatus("ERROR-906");
			er.setMessages(Arrays.asList(responseDTO.getErrorMessage()));
			res = Response.status(200).entity(er).build();
		} 
		else 
		{
			er.setStatus("OK-200");
			er.setMessages(Arrays.asList());
			res = Response.status(200).entity(er).build();
		}
	
		return res;
	}
}
