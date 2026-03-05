package com.api.remitGuru.webapi.service;

import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;
import com.api.remitGuru.webapi.entity.ExchnageRateResponseDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;

public class ExchangeRate {

	public RemitAPIResponseDTO getExchangeRate(ExchangeRateRequestDTO exRateAPIReqDto) {
		
		ExchnageRateResponseDTO exRateRespDTO = new ExchnageRateResponseDTO();
	
		/*
		com.api.remitGuru.web.controller.GroupCurrencyRateController groupCurrencyrateCntrl = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
		String amount = "100";
		String sendMode = "CIP";	
		
		if((trhDataObj.getSendCountry().split("-")[0]).equals("CA"))
		{
			sendMode = "PAD";
		}
		else if((trhDataObj.getSendCountry().split("-")[0]).equals("US"))
		{
			sendMode = "ACH";
		}
		
		com.api.remitGuru.web.controller.GroupFeeBreakUpController groupFeeBreckUpCntrl = new com.api.remitGuru.web.controller.GroupFeeBreakUpController();
		ArrayList txnData = new ArrayList();
		ArrayList resultFee = new ArrayList();
		
		txnData.add(amount);
		txnData.add(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId());
		txnData.add(trhDataObj.getSendCountry().split("-")[0]);
		txnData.add(trhDataObj.getSendCountry().split("-")[1]);
		txnData.add(trhDataObj.getRecvCountry().split("-")[0]);
		txnData.add(trhDataObj.getRecvCountry().split("-")[1]);
		txnData.add(sendMode);
		txnData.add("NORMAL");
		txnData.add("2");
		txnData.add("DC");
		
		try 
		{
			resultFee = groupFeeBreckUpCntrl.getGroupFeeBreakUp(txnData);
		} 
		catch (Throwable e) 
		{
			Logger.log( "4016 Error in getGroupFeeBreakUp()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", e, Logger.CRITICAL);
		}
		
		if(resultFee != null && resultFee.size() > 0)
		{
			String [] temp	= (String [])resultFee.get(0);
			double	totalFee = 0.0;

			// Fee amounts are on Flat basis
			if(temp[4].equalsIgnoreCase("F")) 
			{
				if(temp[1].equalsIgnoreCase("Y"))
				{
					totalFee += Double.parseDouble(temp[0]);
					Logger.log("totalFee : "+totalFee, "wsCall.jsp", "DoubleChangeLog", null, Logger.INFO,exRateAPIReqDto.getGroupId());
				}
				
				if(temp[3].equalsIgnoreCase("Y")) 
				{
					totalFee += Double.parseDouble(temp[2]);
					Logger.log("totalFee : "+totalFee, "wsCall.jsp", "DoubleChangeLog", null, Logger.INFO,exRateAPIReqDto.getGroupId());
				}
			} 
			// Fee amounts are on Percentage basis
			else if(temp[4].equalsIgnoreCase("P")) 
			{
				if(temp[1].equalsIgnoreCase("Y")) 
				{
					totalFee += 100.0 * Double.parseDouble(temp[0]) * 0.01;
					Logger.log("totalFee : "+totalFee, "wsCall.jsp", "DoubleChangeLog", null, Logger.INFO,exRateAPIReqDto.getGroupId());
				}
				
				if(temp[3].equalsIgnoreCase("Y")) 
				{
					totalFee += 100.0 * Double.parseDouble(temp[2]) * 0.01;
					Logger.log("totalFee : "+totalFee, "wsCall.jsp", "DoubleChangeLog", null, Logger.INFO,exRateAPIReqDto.getGroupId());
				}
			}
			
			trhDataObj.setFee("" +totalFee);
		}							

		try 
		{
			result = groupCurrencyrateCntrl.getExchangeRate(trhDataObj.getGroupId() == null ? requestedGroupId : trhDataObj.getGroupId(), trhDataObj.getSendCountry().split("-")[0], trhDataObj.getSendCountry().split("-")[1], trhDataObj.getRecvCountry().split("-")[0], trhDataObj.getRecvCountry().split("-")[1], sendMode, "NORMAL", "MAX", "2");
		} 
		catch (Throwable e) 
		{
			Logger.log( "4002 Error in getGroupConversionRate()  ", "getTxnRequestHandler.jsp","getTxnRequestHandler", e, Logger.CRITICAL,exRateAPIReqDto.getGroupId());
		}

		if(result != null && result.size() > 0)
		{
			String conversionRate = ((String [])result.get(0))[0];
			String totalSpread = ((String [])result.get(0))[5];
			String flatPercFlag = ((String [])result.get(0))[6];
			DecimalFormat dfExRate = new DecimalFormat("#.00###");
			
			if(flatPercFlag.equals("F"))
			{
				conversionRate	= dfExRate.format(Double.parseDouble("" +conversionRate) - Double.parseDouble("" +totalSpread));
			}
			else
			{
				conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));
			}
			
			if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
			{
				conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
			}
			trhDataObj.setCurrencyRate(conversionRate);
			trhDataObj.setStatus("S");								
		}
		else
		{
			trhDataObj.setReasonCode("4002");
			trhDataObj.setReason("No Exchange Rate Data Found");
			trhDataObj.setStatus("F");
		}
		 */
		
		exRateRespDTO.setRequestId(exRateAPIReqDto.getRequestId());
		exRateRespDTO.setResponseType(exRateAPIReqDto.getRequestType());
		exRateRespDTO.setGroupId(exRateAPIReqDto.getGroupId());
		exRateRespDTO.setResponseId(exRateAPIReqDto.getRemitRequestId());

		
		exRateRespDTO.setErrorCode("4002");
		exRateRespDTO.setErrorMessage("No Exchange Rate Data Found");
		exRateRespDTO.setStatus("F");
	
		
		return exRateRespDTO;
	}
}
