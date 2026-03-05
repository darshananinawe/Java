package com.api.oneRemit.webapi.controller;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

import com.api.oneRemit.webapi.entity.TransactionDataXMLResponseDTO;
import com.api.oneRemit.webapi.entity.TransactionDetails;
import com.api.oneRemit.webapi.entity.TransactionListXMLRequestDTO;
import com.api.oneRemit.webapi.entity.UserDataListXMLResponseDTO;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.entity.TransactionDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionListRequestDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.entity.UserDataListResponseDTO;
import com.api.remitGuru.webapi.filter.PermitAll;
import com.api.remitGuru.webapi.service.APIAuditManager;
import com.api.remitGuru.webapi.service.Transactions;

@Path("/remittance")
@Provider
public class TransactionAPIController {

//	@GET
//	@Produces(MediaType.APPLICATION_XML)
//	@Consumes(MediaType.APPLICATION_XML)
//	public TransactionRefNoRequestDTO get() {
//		return new TransactionRefNoRequestDTO();
//	}
	@POST
	@Path("/transaction/list")
//	@PermitAll
	@Produces(MediaType.APPLICATION_XML)
	@Consumes(MediaType.APPLICATION_XML)
	public Response getTransactionList(@Valid TransactionListXMLRequestDTO txnListReqDto ) {
		
		UserDataListXMLResponseDTO txnListXMLResponse = new UserDataListXMLResponseDTO();		
		
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionListXMLRequestDTO>> violations = validator.validate(txnListReqDto);
		if (!violations.isEmpty()) {
			
			String errorMessage = "";
			for (ConstraintViolation<TransactionListXMLRequestDTO> violation : violations) {
				
				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~" + violation.getInvalidValue();
			}
			
			txnListXMLResponse.setStatus("F");
			txnListXMLResponse.setErrorCode("2073");
			txnListXMLResponse.setErrorMessage(errorMessage);
			
			Logger.log("2073 Error in Server Side Validation remitAPIReqDto : " + txnListReqDto + "\nerrorMessage : " + errorMessage, "getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL, txnListReqDto.getGroupId());
			
			return null;//Response.status(200).entity(countryListRespDTO).build();
		}				
		
		//****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;			

		TransactionListRequestDTO txnReq = txnListReqDto.convert();
		try
		{	
			insertResult = apiAuditManager.insertTransferRequestData(txnReq);
		}
		catch(Throwable t)
		{				
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL, txnListReqDto.getGroupId());		
		}

		if(insertResult == -1)
		{
			txnListXMLResponse.setStatus("F");
			txnListXMLResponse.setErrorCode("2083");
			txnListXMLResponse.setErrorMessage("Logging request information Fail");		
			Logger.log("2083 Error in inserting tranferRequest : " + txnListReqDto, "RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR, txnListReqDto.getGroupId());
		}
		else
		{
			txnListReqDto.setRemitRequestId("" +insertResult);
		}
		//****************** Store Data in Request Table ******************
		
		//****************** Process Request ******************************
		
		if(null == txnListXMLResponse.getErrorCode())
		{
			Transactions txn = new Transactions();
			 UserDataListResponseDTO transactionList = txn.getTransactionList(txnReq);
			 txnListXMLResponse = txnListXMLResponse.convert(transactionList);
		}		
		//****************** Process Request ******************************	
		
		return Response.status(200).entity(txnListXMLResponse).build();
	}

	@Path("/transaction/details")
//	@PermitAll
	@POST
	@Produces(MediaType.APPLICATION_XML)
	@Consumes(MediaType.APPLICATION_XML)
	public TransactionDataXMLResponseDTO getTxnDetails(@Valid TransactionDetails txnDetailsReq) throws Throwable {

		TransactionDataXMLResponseDTO txnDataXMLResp = new TransactionDataXMLResponseDTO();

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<TransactionDetails>> violations = validator.validate(txnDetailsReq);
		if (!violations.isEmpty()) {

			String errorMessage = "";
			for (ConstraintViolation<TransactionDetails> violation : violations) {

				errorMessage = errorMessage + violation.getPropertyPath() + " " + violation.getMessage() + "~"
						+ violation.getInvalidValue();
				
			}

			txnDataXMLResp.setStatus("F");
			txnDataXMLResp.setErrorCode("2073");
			txnDataXMLResp.setErrorMessage(errorMessage);

			Logger.log(
					"2073 Error in Server Side Validation remitAPIReqDto : " + txnDetailsReq + "\nerrorMessage : "
							+ errorMessage,
					"getTxnRequestHandler.jsp", "getTxnRequestHandler", null, Logger.CRITICAL,
					txnDetailsReq.getGroupId());

			return null;// Response.status(200).entity(countryListRespDTO).build();
		}

		// ****************** Store Data in Request Table ******************
		APIAuditManager apiAuditManager = new APIAuditManager();
		int insertResult = -1;

		TransactionRefNoRequestDTO txnReq = txnDetailsReq.convert();
		try {
			insertResult = apiAuditManager.insertTransferRequestData(txnReq);
		} catch (Throwable t) {
			insertResult = -1;
			Logger.log("2081 Error in Processing tranferRequest : " + txnDetailsReq,
					"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", t, Logger.CRITICAL,
					txnDetailsReq.getGroupId());
		}

		if (insertResult == -1) {
			txnDataXMLResp.setStatus("F");
			txnDataXMLResp.setErrorCode("2083");
			txnDataXMLResp.setErrorMessage("Logging request information Fail");
			Logger.log("2083 Error in inserting tranferRequest : " + txnDetailsReq,
					"RemitTransactionServicesRESTImpl.java", "RemitTransactionServicesRESTImpl", null, Logger.ERROR,
					txnDetailsReq.getGroupId());
		} else {
			txnDetailsReq.setRemitRequestId("" + insertResult);
		}
		// ****************** Store Data in Request Table ******************

		// ****************** Process Request ******************************

		if (null == txnDataXMLResp.getErrorCode()) {
			Transactions txn = new Transactions();
			TransactionDataResponseDTO txnDataResp = txn.getTransactionDtl(txnReq);
			txnDataXMLResp = txnDataXMLResp.convert(txnDataResp);
		}
		// ****************** Process Request ******************************

		return txnDataXMLResp;
	}

}
