package com.api.oneRemit.benefit;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.ejb.Stateless;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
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
import com.api.oneRemit.benefit.service.BenefitUserService;
import com.api.oneRemit.benefit.validations.Mandatory;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.webapi.filter.Benefit;
import com.api.remitGuru.webapi.filter.PreSignature;
import com.api.remitGuru.webapi.validation.constraints.NoEncryption;



@Stateless
@Path("/")
public class BenefitPayController {

	@PreSignature // pre-login APIs
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apGetCustomrDetails/{idNumber}/{idType}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCustomerDetailsByCPR(@PathParam("idNumber")String idNumber,@PathParam("idType") String idType ,@Context HttpServletRequest request) {

		ResponseObject response = new ResponseObject();
		
		//new UserService().getCustomerInfo();
		
		response.setStatus(Status.OK.toString()+"-"+Status.OK.getStatusCode());
		response.setMessages(Arrays.asList("Existing Fossil Customer"));
		response.setData(null);
		return Response.ok().encoding("UTF-8").entity(response).build();
	}
	
	@PreSignature // pre-login APIs
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGenerateToken/{loginId}")
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	public Response generateToken(@PathParam("loginId") String loginId,
			@NotNull(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Context HttpServletRequest request) {
		
		Logger.log("generateToken: : request : groupId : " + groupId+ " loginId :"+loginId, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		
		Response res = usr.generateToken(groupId, loginId,request);
		
		Logger.log("generateToken: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetCountryWithCurrency")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getCountryWithCurrency(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("getCountryWithCurrency: : request : groupId :" + groupId, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		
		Response res = usr.getRecvCountryList(groupId,request);
		
		Logger.log("getCountryWithCurrency: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetDeliveryType")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response GetDeliveryTypeList(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid BenefitRecvCountryDTO recvCountry,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetDeliveryType: : request : groupId : " + groupId+ " recvCountry :"+recvCountry.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getDeliveryOptions(groupId,recvCountry,request);
		
		Logger.log("apGetDeliveryType: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetPurposes")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response GetPurposeList(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid BenefitPurposeDTO purpose,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetPurposes: : request : groupId :" + groupId+ " purpose :"+purpose.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getPurposeList(groupId,purpose,request);
		
		Logger.log("apGetPurposes: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetFundSources")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response GetFundSources(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid FundSourcesDTO fundsourceDTO,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetFundSources: : request : groupId :" + groupId+ " fundsourceDTO :"+fundsourceDTO.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getFundSources(groupId,fundsourceDTO,request);
		
		Logger.log("apGetFundSources: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	/*@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetDetailsFromRoutingEngine")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDetailsFromRoutingEngine(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid DetailsFromRoutingEngineDTO routingEnginedto) throws Throwable {
		
		Logger.log("apGetDetailsFromRoutingEngine: : request : groupId :" + groupId+ " routingEnginedto :"+routingEnginedto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getdetailsfromRoutingEngine(groupId,routingEnginedto);
		
		Logger.log("apGetDetailsFromRoutingEngine: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}*/
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetPartnerBanks")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetPartnerBanks(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetBankListDTO banklistdto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetPartnerBanks: : request : groupId :" + groupId+ " banklistdto :"+banklistdto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getBankList(groupId,banklistdto,request);
		
		Logger.log("apGetPartnerBanks: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetNationalities")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetNationalities(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetNationalities: : request : groupId :" + groupId, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getNationalities(groupId,request);
		
		Logger.log("apGetNationalities: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}

	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetBankBranches")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetBankBranches(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetBankBranchListDTO bankbranchlistdto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetBankBranches: : request : groupId :" + groupId+ " bankbranchlistdto :"+bankbranchlistdto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getBankBranchList(groupId,bankbranchlistdto,request);
		
		Logger.log("apGetBankBranches: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetRelations")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetRelations(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetRelations: : request : groupId :" + groupId, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getRelationsList(groupId,request);
		
		Logger.log("apGetRelations: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apLoginOtp/{OTPType}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apLoginOtp(@PathParam("OTPType")
	String OTPType,@HeaderParam("authToken") String authToken,@HeaderParam("groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apLoginOtp: : request : groupId :" + groupId+ " OTPType :"+OTPType, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		String resendFlag = "N";
		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getLoginOtp(groupId,OTPType,resendFlag,request);
		
		Logger.log("apLoginOtp: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apResend/{OTPType}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apResend(@PathParam("OTPType")
	String OTPType,@HeaderParam("authToken") String authToken,@HeaderParam("groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apResend: : request : groupId :" + groupId+ " OTPType :"+OTPType, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		String resendFlag = "Y";
		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getLoginOtp(groupId,OTPType,resendFlag,request);
		
		Logger.log("apResend: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apValidateOTPForLogin/{OTPType}/{userOTP}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apValidateOTPForLogin(@PathParam("OTPType")String OTPType,@PathParam("userOTP") String userOTP,
			@HeaderParam("authToken") 
			@Mandatory(message = "authToken is mandatory parameter")
			String authToken,
			@HeaderParam("groupId")
			@Mandatory(message = "groupId is mandatory parameter")
			String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apValidateOTPForLogin: : request : groupId :" + groupId+ " OTPType :"+OTPType+ " userOTP :"+userOTP, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apValidateOTPForLogin(groupId,OTPType,userOTP,request);
		
		Logger.log("apValidateOTPForLogin: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apGetSmartMoneyLogin/{CPR}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetSmartMoneyLogin(@PathParam("CPR")String cpr,
			@HeaderParam("authToken") 
			@Mandatory(message = "authToken is mandatory parameter")
			String authToken,
			@HeaderParam("groupId")
			@Mandatory(message = "groupId is mandatory parameter")
			String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetSmartMoneyLogin: : request : groupId :" + groupId+ " CPR :"+cpr, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apGetSmartMoneyLogin(groupId,cpr,request);
		
		Logger.log("apGetSmartMoneyLogin: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@PreSignature // pre-login APIs
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetCustomerDetails/{cpr}/CPR")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetCustomerDetails(@PathParam("cpr") String cpr,	
			@HeaderParam("groupId")
			@Mandatory(message = "groupId is mandatory parameter")
			String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetCustomerDetails: : request : groupId :" + groupId+ " CPR :"+cpr, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apGetCustomerDetails(groupId,cpr,request);
		
		Logger.log("apGetCustomerDetails: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetQuoteMT")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetQuoteMT(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetQuoteMTDTO qouteMTdto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetQuoteMT: : request : groupId :" + groupId+ " qouteMTdto :"+qouteMTdto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getQuoteMT(groupId,qouteMTdto,request);
		
		Logger.log("apGetQuoteMT: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apAddBeneficiary")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apAddBeneficiary(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid AddBeneficiaryDTO addBeneficiaryDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apAddBeneficiary: : request : groupId :" + groupId+ " addBeneficiaryDto :"+addBeneficiaryDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.addBeneficiary(groupId,addBeneficiaryDto,request);
		
		Logger.log("apAddBeneficiary: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}

	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apGetBeneficiaryAsPerCountry")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apGetBeneficiaryAsPerCountry(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetBenficiaryAsPerCountryDTO getBenAsPerContDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apGetBeneficiaryAsPerCountry: : request : groupId :" + groupId+ " getBenAsPerContDto :"+getBenAsPerContDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apGetBeneficiaryAsPerCountry(groupId,getBenAsPerContDto,request);
		
		Logger.log("apGetBeneficiaryAsPerCountry: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apSaveMTTransaction")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apSaveMTTransaction(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid SaveMTTransactionDTO saveTransactionDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apSaveMTTransaction: : request : groupId :" + groupId+ " saveTransactionDto :"+saveTransactionDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.saveMTTransaction(groupId,saveTransactionDto,request);
		
		Logger.log("apSaveMTTransaction: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apAcknowledgeTransaction")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apAcknowledgeTransaction(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid AcknowledgeTransactionDTO ackTransactionDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apAcknowledgeTransaction: : request : groupId :" + groupId+ " ackTransactionDto :"+ackTransactionDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apAcknowledgeTransaction(groupId,ackTransactionDto,request);
		
		Logger.log("apAcknowledgeTransaction: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apTransactionLists")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apTransactionLists(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid TransactionListDTO ackTransactionDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apTransactionLists: : request : groupId :" + groupId+ " ackTransactionDto :"+ackTransactionDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apTransactionLists(groupId,ackTransactionDto,request);
		
		Logger.log("apTransactionLists: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@Path("/apTransactionDetails")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apTransactionDetails(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid AcknowledgeTransactionDTO ackTransactionDto,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apTransactionDetails: : request : groupId :" + groupId+ " ackTransactionDto :"+ackTransactionDto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apTransactionDetails(groupId,ackTransactionDto,request);
		
		Logger.log("apTransactionDetails: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);
		
		return res;
	}
	
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apTriggerOTP/{OTPType}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apTriggerOTP(@PathParam("OTPType")
	String OTPType,@HeaderParam("authToken") String authToken,@HeaderParam("groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apTriggerOTP: : request : groupId :" + groupId+ " OTPType :"+OTPType, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		String resendFlag = "N";
		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apTriggerOTP(groupId,OTPType,resendFlag,request);
		
		Logger.log("apTriggerOTP: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apValidateOTP/{OTPType}/{userOTP}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response apValidateOTP(@PathParam("OTPType")String OTPType,@PathParam("userOTP") String userOTP,
			@HeaderParam("authToken") 
			@Mandatory(message = "authToken is mandatory parameter")
			String authToken,
			@HeaderParam("groupId")
			@Mandatory(message = "groupId is mandatory parameter")
			String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apValidateOTP: : request : groupId :" + groupId+ " OTPType :"+OTPType+ " userOTP :"+userOTP, "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apValidateOTP(groupId,OTPType,userOTP,request);
		
		Logger.log("apValidateOTP: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // importantl	
	@NoEncryption
	@POST
	@Path("/tokenTest")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response tokenTest() {
		ResponseObject response = new ResponseObject();
		
		response.setStatus(Status.OK.toString()+"-"+Status.OK.getStatusCode());
		response.setData(null);
		return Response.ok().encoding(StandardCharsets.UTF_8.toString()).entity(response).build();
	}
	
	@Benefit  // importantl	
	@NoEncryption
	@POST
	@Path("/apGetCountryStatesLists")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response getCountryStateList(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetCountryStateListDTO getCountryStatedto,@Context HttpServletRequest request)  throws Throwable {
		Logger.log("GetCountryStateList: : request : groupId :" + groupId+ " getCountryStatedto :"+getCountryStatedto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getCountryState(groupId,getCountryStatedto,request);
		
		Logger.log("GetCountryStateList: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	@Benefit  // importantl	
	@NoEncryption
	@POST
	@Path("/apGetStateCitiesLists")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response getStateCityList(@HeaderParam("authToken") String authToken,@Mandatory(message = "groupId is mandatory field") @HeaderParam(value = "groupId") String groupId,@Valid GetStateCityListDTO getStateCitydto,@Context HttpServletRequest request)  throws Throwable {
		Logger.log("getStateCityList: : request : groupId :" + groupId+ " getStateCitydto :"+getStateCitydto.toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.getStateCity(groupId,getStateCitydto,request);
		
		Logger.log("getStateCityList: : response : " +res.getEntity().toString(), "BenefitUserService.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	
	@Benefit  // important (error response handling etc)
	@NoEncryption //By-pass encryption
	@POST
	@Path("/apCheckLimit/{localAmount}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response checkAmountLimit(@PathParam("localAmount")
	String localAmount,@HeaderParam("authToken") String authToken,@HeaderParam("groupId") String groupId,@Context HttpServletRequest request)  throws Throwable {
		
		Logger.log("apCheckLimit: : request : groupId :" + groupId+ " localAmount :"+localAmount, "BenefitPayController.java", "BenefitUserService", null, Logger.INFO, groupId);

		BenefitUserService usr = new BenefitUserService();
		Response res = usr.apCheckLimit(groupId,localAmount,request);
		
		Logger.log("apCheckLimit: : response : " +res.getEntity().toString(), "BenefitPayController.java", "BenefitUserService", null, Logger.INFO, groupId);

		return res;
	}
	
	
	
}
