package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;

public class TransactionDataObj implements java.io.Serializable {
	
	private Hashtable extraParam = new Hashtable();
	private String  txnErrCode = null; 
	private String  txnErrMsg = null;
	private HashMap txnErrParam = new HashMap();
	
	private String sendGroupId = null;
	private String sendUserId = null;
	private String sendAllGroupIds = null;
	private String sendAllUserIds = null;
	private String sendRoleId = null;
	private String sendCategoryId = null;
	private String sendCategoryName= null;
	private String sendRoleName = null;
	private String sendRoleType = null;
	private String sendLoginId = null;
	private String sendEmailId = null;
	private String sendRegistrationDate = null;
	private String sendFirstName = null;
	private String sendMiddleName = null;
	private String sendLastName = null;
	private String sendGender = null;	
	private String senderNationality =null;
	private String senderType =null;
	
	private String sendCountryCode = null;
	private String sendCurrencyCode = null;
	private String recvCountryCode = null;
	private String recvCurrencyCode = null;
	private String sendModeCode = null;
	private String receiveModeCode = null;
	private String programCode = null;
	
	private String transactionPurpose = null;
	private String transactionPurposeDesc = null;
	private String transactionSubPurpose = null;
	private String transactionSubPurposeDesc = null;
	private String transactionPersonalMessage = null;
	
	private String sourceOfFund = null;
	private String sourceOfFundName = null;
	
	private String transactionAmount = "0";
	private String transactionNetAmount = "0";
	private String transactionDestinationAmount = "0";
	private String revTransactionAmount = "0";
	
	private String enteredAmount = "0";
	private String convSendAmount = "0";
	private String enteredAmtCurrency = "";
	
	private String sendAmtBenefit = "0";
	private String recvAmtBenefit = "0";
	private String feeBenefit = "0";
	
	private String outwardTransactionFlag = "N";
	
	private String recvGroupId = null;
	private String recvUserId = null;
	private String recvLoginId = null;    
	private String recvNickName = null;
	private String recvRoleId = null;
	private String recvRoleType = null;
	private String recvType =null;
		
	private String achAccId = null;
	private String achAccountHolder = null;
	private String achBankName = null;
	private String routingNo = null;
	private String achAccountNo = null;
	private String achAccountType = null;
	private String achRecordStatus = null;
	private String isAccountVerified = null;
	
	private String amount1 = null;
	private String amount2 = null;
	private String amount3 = null;
	
	private String sendAccId = null;
	private String senderBankName = null;
	private String senderAccountNo = null;
	private String senderBankBranch = null;
	private String traceNo = null;
	private String sortCode = null;
	
	private String ssn = null;
	private String sin = null;
	
	private boolean isRiskLimitDefine = false;
	private boolean isGlobalRiskLimitApplicable = false;
	private boolean isRiskLimitApplicable= false;
	private boolean isAmountInRange = false;
	private boolean isSenderRiskLimitCompatible = false;
	private boolean isRiskLimitCompatible = false;

	private boolean isFeeDefine = false;
	private String groupTxnFee = "0";
	private String isGroupFeeApplicable = null;
	private String custTxnFee = "0";
	private String isCustFeeApplicable = null;
	private String totalFee = "0";
	private String totalFeeWithoutPromo = "0";
	private String feeWithPromo = "0";
	private String feeFlatPercFlag = null;
	private String feeType = null;	

	private String isOptionalFeeApplicable = "N";
	private String feeTax = "0";
	private String feeTaxWithoutPromo = "0";
	private String feeTaxPercentage = "0";
	private String feeTaxFlat = "0";
	
	private String eduCessfeeTax = "0";
	private String eduCessfeeTaxPercentage = "";
	
	private String hiEduCessfeeTax = "0";
	private String hiEduCessfeeTaxPercentage = "";
	
	private boolean isFixFeeDefine = false;
	private String fixGroupTxnFee = "0";
	private String fixIsGroupFeeApplicable = null;
	private String fixCustTxnFee = "0";
	private String fixIsCustFeeApplicable = null;
	private String fixFlatPercFlag = null;
	private String fixFeeType = null;	
	private String merchantTxnFee = "0";
	private String isMerchantFeeApplicable  = "N";
	private String merchFeeFlatPercFlag  = "F";
	
	private boolean isCurrencyRateDefine = false;
	private String conversionRate = "0";
	private String groupTxnSpread = "0";
	private String isGroupSpreadApplicable = null;
	private String rgTxnSpread = "0";
	private String isRGSpreadApplicable = null;
	private String merchTxnSpread = "0";
	private String isMerchSpreadApplicable = null;
	private String totalSpread = "0";
	private String currRateFlatPercFlag = null;
	private String netConversionRate = "0";
	private String groupConvSpread = "0";
	private String isGroupConvSpreadApplicable = null;
	private String rgConvSpread = "0";
	private String isRGConvSpreadApplicable = null;
	private String totalConvSpread = "0";
	private int decimalValue = 2;
	private String conversionRateApplied = "0";
	private String rateWithoutPromo = "0";
	private String fixedAmountFlag = "FSA";
	private String txnSpread1 = "0";
	private String txnSpread2 = "0";
	
	private String marketExchangeRate = null;
	
	private boolean isFixConversionRateDefine = false;
	private String fixConversionRate = "0";
	private String fixGroupTxnSpread = "0";
	private String fixIsGroupSpreadApplicable = null;
	private String fixRgTxnSpread = "0";
	private String fixIsRGSpreadApplicable = null;
	private String fixMerchTxnSpread = "0";
	private String fixIsMerchSpreadApplicable = null;
	private String fixTotalSpread = "0";
	private String fixCurrRateFlatPercFlag = null;
	private String fixOutwardFlag = "N";
	private String fixTxnSpread1 = "0";
	private String fixTxnSpread2 = "0";

	private boolean isServiceChargeDefine = false;
	private String groupServiceCharge = "0";
	private String isGroupSvcChargeApplicable = null;
	private String custServiceCharge = "0";
	private String isCustSvcChargeApplicable = null;
	private String serviceChargeFlatPercFlag = null;
	private String totalServiceCharge = "0";
	private String fircFee = "0";
	private String fircFlag = "N";
	private String merchServiceCharge = "0";
	private String isMerchSvcChargeApplicable  = null;
	private String merchServiceChargeFlatPercFlag  = null;
	
	private boolean isServiceTaxDefine = false;
	private String compoundType = null;
	private String defaultServTaxFlat = null;
	private String servTax = "0";
	private String servTaxFlatPercFlag = null;
	private String eduCessTax = "0";
	private String eduCessFlatPercFlag = null;
	private String highEduCessTax = "0";
	private String highEduCessFlatPercFlag = null;
	private String maxServTaxAllowed = "0";
	private String maxServTaxAllowedApplicable = null;
	
	private String rgtn = null;	
	private String txnRefNumber = null;
	private String groupTransactionId = "NA";
		
	private String webName = null;
	private String ipAddress = null;
	private String sessionId = null;
	private String txnType = null;
	private String ulId = null;
	
	private boolean isKycTimePresent = false;
	private String kycCallingDate = null;
	private String kycFromTime = null;
	private String kycToTime = null;
	private String kycFromTime1 = null;
	private String kycToTime1 = null;
	private String kycSenderCallingDate = null;
	private String kycSenderTimeFrom = null;
	private String kycSenderTimeFrom1 = null;
	private String kycSenderTimeZone = null;
	
	private String promoCode = null;
	private boolean isVerificationRequired = false;	
	private boolean isPromoApplicable = false;
	private String promoFlatPercFlag = null;
	private boolean isPrefRateApplicable = false;
	private String prefRatePromoCode = null;
	private String prefRateFlatPercFlag = null;
	private String prefRateValue = null;
	private boolean isCategoryPromoApplicable = false;
	
	private String promoAmountDiscount = "0";
	
	private boolean isCustomPromoApplicable = false;
	private String customPromoCode1 = null;
	private String customPromoFlatPercFlag1 = null;
	private String customPromoValue1 = null;
	private String customPromoType1 = null;
	
	private String customPromoCode2 = null;
	private String customPromoFlatPercFlag2 = null;
	private String customPromoValue2 = null;
	private String customPromoType2 = null;
	
	private String loyaltyCategory = null;
	private String loyaltyRank = null;
	private String txnEarnedLoyaltyPoints = null;
	private String txnRedeemLoyaltyPoints = null;
	private String outwardCorridorFlag = null;
	private String outwardFlag = null;
	private String promoValue = null;
	private String promoText = null;
	private String promoType = null;
	private boolean isCappingApplicable = false;
	private String cappingCurrency = null;
	private String maxCapping = "0";
	private String maxSendAmountPromo = "0";
	private boolean displayCapping = false;
	private String totalMaxCapping = null;
	private String totalMaxFeeCapping = null;
	private String expDeliveryDate = null;
	private String expDeliveryDateTZ = null;
	private String senderAccountHolder = null;
	
	private String limitCountryCode	= null;
	private String limitCurrencyCode = null;	
	private String limitSendAmount = null;
	private String limitConversionRate = null;

	private String limitWithFee = "N";
	
	private String txnComplianceCheck = "N";
	private String limitonOccupation = "N";
	private String isComplianceApplicable = "N";
	private String complianceRulesApplied ="N";
	private String complianceRulesAlert ="N";
	
	private String interimCountryCode = null;    
	private String interimCurrencyCode = null;    
	private String interimSendAmount = null;
	private String interimConversionRate = null;
	private String sendInterimConversionRate = null;
	
	private String liveRateS = null;
	private String liveRateI = null;
	private String dealRateS = null;
	private String dealRateI = null;
	
	private int sendAmtRoundingOption  = 0;
	private int sendAmtDecimals = 0;
	
	private int roundingOption  = 0;
	private int destAmtDecimals = 0;
	
	private int exchnageRateDecimals = 0;
	private int exRateRoundingOption  = 0;
	
	private String channelId = null;
	
	private String corrBankId = null;
	private String corrBankLabelCode = null;
	private String corrBankValueCode = null; 
	
	private String mandateType = "ANY";
	
	private String rangeType = null;
	private String minRangeType = "0";
	private String maxRangeType = "0";
	
	/* Agent Module Related Changes starts*/
	private String entityId = null;
	private String branchId = null;
	private String agentId = null;
	private String agencyBranchState = null;
	private String processingPartner = null;
	private String processingPartnerBranch = null;
	
	private boolean agentTranFlag = false;
	private boolean agentLimitCheckFlag = false;
	private boolean agentGroupServiceChargeCheckFlag = false; 
	private boolean agentGroupServiceTaxCheckFlag = false;
	
	//to set which fee will be applied for processing
	private boolean bankFeeFlag = false;
	private boolean ancFeeFlag = false;
	private boolean bncFeeFlag = false;
	private boolean tlrFeeFlag = false;
	
	//to set which rate will be applied for processing
	private boolean bankRateFlag = false;
	private boolean ancRateFlag = false;
	private boolean bncRateFlag = false;
	private boolean tlrRateFlag = false;
	
	//Agent Module Fee related Fields
	private String bankGroupTxnFee = "0";
	private String bankIsGroupFeeApplicable = null;
	private String bankCustTxnFee = "0";
	private String bankIsCustFeeApplicable = null;
	private String bankFlatPercFlag = null;
	private String bankFeeType = null;

	private String ancGroupTxnFee = "0";
	private String ancIsGroupFeeApplicable = null;
	private String ancCustTxnFee = "0";
	private String ancIsCustFeeApplicable = null;
	private String ancFlatPercFlag = null;
	private String ancFeeType = null;

	private String bncGroupTxnFee = "0";
	private String bncIsGroupFeeApplicable = null;
	private String bncCustTxnFee = "0";
	private String bncIsCustFeeApplicable = null;
	private String bncFlatPercFlag = null;
	private String bncFeeType = null;
	
	private String tlrGroupTxnFee = "0";
	private String tlrIsGroupFeeApplicable = null;
	private String tlrCustTxnFee = "0";
	private String tlrIsCustFeeApplicable = null;
	private String tlrFlatPercFlag = null;
	private String tlrFeeType = null;
	
	private LinkedHashMap<String, PromoApplicableDataObj> promoMap = new LinkedHashMap<String, PromoApplicableDataObj>();
	
	//Archive  Ra
	private String bankConversionRate = "0.0";
	private String bankGroupTxnSpread = "0.0";
	private String bankIsGroupSpreadApplicable = "N";
	private String bankRgTxnSpread = "0.0";
	private String bankIsRGSpreadApplicable = "N";
	private String bankTotalspread = "0.0";
	private String bankRateFlatPercFlag = "F";
	private String bankGroupConvSpread = "0.0";
	private String bankIsGroupConvSpreadApplicable = "N";
	private String bankRgConvSpread = "0.0";
	private String bankIsRGConvSpreadApplicable = "N";
	private String bankTotalConvSpread = "0.0";
	private String bankOutwardFlag = "N";
	private String bankRangeType = null;
	private String bankMinRangeType = "0";
	private String bankMaxRangeType = "0";

	private String ancConversionRate = "0.0";
	private String ancGroupTxnSpread = "0.0";
	private String ancIsGroupSpreadApplicable = "N";
	private String ancRgTxnSpread = "0.0";
	private String ancIsRGSpreadApplicable = "N";
	private String ancTotalspread = "0.0";
	private String ancRateFlatPercFlag = "F";
	private String ancGroupConvSpread = "0.0";
	private String ancIsGroupConvSpreadApplicable = "N";
	private String ancRgConvSpread = "0.0";
	private String ancIsRGConvSpreadApplicable = "N";
	private String ancTotalConvSpread = "0.0";
	private String ancOutwardFlag = "N";
	private String ancRangeType = null;
	private String ancMinRangeType = "0";
	private String ancMaxRangeType = "0";

	private String bncConversionRate = "0.0";
	private String bncGroupTxnSpread = "0.0";
	private String bncIsGroupSpreadApplicable = "N";
	private String bncRgTxnSpread = "0.0";
	private String bncIsRGSpreadApplicable = "N";
	private String bncTotalspread = "0.0";
	private String bncRateFlatPercFlag = "F";
	private String bncGroupConvSpread = "0.0";
	private String bncIsGroupConvSpreadApplicable = "N";
	private String bncRgConvSpread = "0.0";
	private String bncIsRGConvSpreadApplicable = "N";
	private String bncTotalConvSpread = "0.0";
	private String bncOutwardFlag = "N";
	private String bncRangeType = null;
	private String bncMinRangeType = "0";
	private String bncMaxRangeType = "0";

	private String tlrConversionRate = "0.0";
	private String tlrGroupTxnSpread = "0.0";
	private String tlrIsGroupSpreadApplicable = "N";
	private String tlrRgTxnSpread = "0.0";
	private String tlrIsRGSpreadApplicable = "N";
	private String tlrTotalspread = "0.0";
	private String tlrRateFlatPercFlag = "F";
	private String tlrGroupConvSpread = "0.0";
	private String tlrIsGroupConvSpreadApplicable = "N";
	private String tlrRgConvSpread = "0.0";
	private String tlrIsRGConvSpreadApplicable = "N";
	private String tlrTotalConvSpread = "0.0";
	private String tlrOutwardFlag = "N";
	private String tlrRangeType = null;
	private String tlrMinRangeType = "0";
	private String tlrMaxRangeType = "0";
	
	private String pepStatus = "";
	
	private int ferExpiryDays = 0;
	
	/* Agent Module Related Changes starts*/
	
	private String payModeType1 = "";
	private String payModeTypeCharges1 = "0";
	private String payModeType2 = "";
	private String payModeTypeCharges2 = "0";
	private String payModeType3 = "";
	private String payModeTypeCharges3 = "0";
	private String payModeType4 = "";
	private String payModeTypeCharges4 = "0";
	private String payModeType5 = "";
	private String payModeTypeCharges5 = "0";
	
	private String payModeTypeAmount1 = "0";
	private String payModeTypeAmount2 = "0";
	private String payModeTypeAmount3 = "0";
	private String payModeTypeAmount4 = "0";
	private String payModeTypeAmount5 = "0";
	private String payModeTypeFee1 = "0";
	private String payModeTypeFee2 = "0";
	private String payModeTypeFee3 = "0";
	private String payModeTypeFee4 = "0";
	private String payModeTypeFee5 = "0";
	private String quoteId;
	private String rateExpirationTime;
	
	private String txnSessionId  = "";
	private String recvAgentId  = "";
	
	private String deviceDetails = null;
	private String recvAgencyId = null;
	private String recvBranchId = null;
	private String senderDocUpdId = "";
	private String receiverDocUpdId = "";
	
	private String occupationId = "";
	private String backendChargesOn = "";	
	private String backendChargesCharge = "0";
	private String backendChargesFlag = "";
	private String calBackendCharges = "0";
	private String backendChargesTax = "0";
	private String transactionRbiPurpose = null;
	private String feeTaxApplicableOn = null;
	private String authSignId = "";
	
	private String txnAmtPayable	= "0";
	private String tcsAmount		= "";
	private String isTCSApplied		= "";
	private String TCSTaxableAmt	= "";
	private String gstAmount		= "";
	private String swiftChargeType	= "";	
	private String paymentDetails	= "";
	private String equivalentUSDAmount	= "0";
	private String riskLmtMinTxnLimit	= "0";
	private String riskLmtMaxTxnLimit	= "0";
	private String recvCustomerType ="";
	private String senderRiskLimit="";
	private String senderRiskLimitReason="";
	private String receiverRiskLimit="";
	private String receiverRiskLimitReason = "";
	
	private String deviceModel;
	private String cashPickupPin;
	private String exRateMdIdentifier ="";
	private String exRateToken ="";
	private String calculationFlowIndentifer = "";
	private String interimRecvconvRate ="0";
	private String cashOnCard_CardNo ="";
	private String rateFromToken = "";
	
	private String calculatedRecvAmount = "0";
	
	private String multiRateProcPartnerApplicable = "N";
		
	public String getCalculatedRecvAmount() {
		return calculatedRecvAmount;
	}
	public void setCalculatedRecvAmount(String calculatedRecvAmount) {
		this.calculatedRecvAmount = calculatedRecvAmount;
	}
	public String getCashOnCard_CardNo() {
		return cashOnCard_CardNo;
	}
	public void setCashOnCard_CardNo(String cashOnCard_CardNo) {
		this.cashOnCard_CardNo = cashOnCard_CardNo;
	}
	public String getReceiverRiskLimitReason() {
		return receiverRiskLimitReason;
	}
	public void setReceiverRiskLimitReason(String receiverRiskLimitReason) {
		this.receiverRiskLimitReason = receiverRiskLimitReason;
	}
	public String getReceiverRiskLimit() {
		return receiverRiskLimit;
	}
	public void setReceiverRiskLimit(String receiverRiskLimit) {
		this.receiverRiskLimit = receiverRiskLimit;
	}
	public String getInterimRecvconvRate() {
		return interimRecvconvRate;
	}
	public void setInterimRecvconvRate(String interimRecvconvRate) {
		this.interimRecvconvRate = interimRecvconvRate;
	}
	
	public String getExRateMdIdentifier() {
		return exRateMdIdentifier;
	}
	public void setExRateMdIdentifier(String exRateMdIdentifier) {
		this.exRateMdIdentifier = exRateMdIdentifier;
	}
	public String getExRateToken() {
		return exRateToken;
	}
	public void setExRateToken(String exRateToken) {
		this.exRateToken = exRateToken;
	}
	public String getEnteredAmtCurrency() {
		return enteredAmtCurrency;
	}
	public void setEnteredAmtCurrency(String enteredAmtCurrency) {
		this.enteredAmtCurrency = enteredAmtCurrency;
	}
	public String getCashPickupPin() {
		return cashPickupPin;
	}
	public void setCashPickupPin(String cashPickupPin) {
		this.cashPickupPin = cashPickupPin;
	}
	public String getDeviceModel() {
		return deviceModel;
	}
	public void setDeviceModel(String deviceModel) {
		this.deviceModel = deviceModel;
	}
		
	LinkedHashMap<String, ArrayList> qryMap = new LinkedHashMap<String,ArrayList>();
		
	public String getFeeTaxFlat() {
		return feeTaxFlat;
	}

	public void setFeeTaxFlat(String feeTaxFlat) {
		this.feeTaxFlat = feeTaxFlat;
	}

	public String getFeeTaxApplicableOn() {
		return feeTaxApplicableOn;
	}

	public void setFeeTaxApplicableOn(String feeTaxApplicableOn) {
		this.feeTaxApplicableOn = feeTaxApplicableOn;
	}

	public String getBackendChargesTax() {
		return backendChargesTax;
	}

	public void setBackendChargesTax(String backendChargesTax) {
		this.backendChargesTax = backendChargesTax;
	}

	public String getCalBackendCharges() {
		return calBackendCharges;
	}

	public void setCalBackendCharges(String calBackendCharges) {
		this.calBackendCharges = calBackendCharges;
	}

	public String getBackendChargesCharge() {
		return backendChargesCharge;
	}

	public void setBackendChargesCharge(String backendChargesCharge) {
		this.backendChargesCharge = backendChargesCharge;
	}

	public String getBackendChargesFlag() {
		return backendChargesFlag;
	}

	public void setBackendChargesFlag(String backendChargesFlag) {
		this.backendChargesFlag = backendChargesFlag;
	}

	public String getBackendChargesOn() {
		return backendChargesOn;
	}

	public void setBackendChargesOn(String backendChargesOn) {
		this.backendChargesOn = backendChargesOn;
	}
	
	public LinkedHashMap<String, ArrayList> getQryMap() {
		return qryMap;
	}

	public void setQryMap(LinkedHashMap<String, ArrayList> qryMap) {
		this.qryMap = qryMap;
	}
	
	public String getParam(String paramName) {
		String val = "";
		try
		{
			val = extraParam.get(paramName).toString();
		}catch(Throwable t){
			val = "";
		}
		return val;
	}
	
	public Hashtable returnParam() {
		return extraParam;
	}

	public void addParam(String paramName,String paramValue) {
		this.extraParam.put(paramName, paramValue);
	}
	
	// changes done for australia added two new fields
	private String swiftCode = null;
	private String bsbCode = null;
	
	//Ip data added
	private ArrayList userIPData = null;
	
	public String getRecvAgencyId() {
		return recvAgencyId;
	}

	public void setRecvAgencyId(String recvAgencyId) {
		this.recvAgencyId = recvAgencyId;
	}

	public String getRecvBranchId() {
		return recvBranchId;
	}

	public void setRecvBranchId(String recvBranchId) {
		this.recvBranchId = recvBranchId;
	}

	public ArrayList getUserIPData() {
		return userIPData;
	}
	public void setUserIPData(ArrayList userIPData) {
		this.userIPData = userIPData;
	}
	public String getSwiftCode() {
		return swiftCode;
	}
	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}
	public String getBsbCode() {
		return bsbCode;
	}
	public void setBsbCode(String bsbCode) {
		this.bsbCode = bsbCode;
	}
	
	public String getRangeType() {
		return rangeType;
	}

	public void setRangeType(String rangeType) {
		this.rangeType = rangeType;
	}

	public String getMinRangeType() {
		return minRangeType;
	}

	public void setMinRangeType(String minRangeType) {
		this.minRangeType = minRangeType;
	}

	public String getMaxRangeType() {
		return maxRangeType;
	}

	public void setMaxRangeType(String maxRangeType) {
		this.maxRangeType = maxRangeType;
	}

	/**
	 * @return the txnErrCode
	 */
	public String getTxnErrCode() {
		return txnErrCode;
	}
	/**
	 * @param txnErrCode the txnErrCode to set
	 */
	public void setTxnErrCode(String txnErrCode) {
		this.txnErrCode = txnErrCode;
	}
	/**
	 * @return the txnErrMsg
	 */
	public String getTxnErrMsg() {
		return txnErrMsg;
	}
	/**
	 * @param txnErrMsg the txnErrMsg to set
	 */
	public void setTxnErrMsg(String txnErrMsg) {
		this.txnErrMsg = txnErrMsg;
	}
	/**
	 * @return the txnErrParam
	 */
	public HashMap getTxnErrParam() {
		return txnErrParam;
	}
	/**
	 * @param txnErrParam the txnErrParam to set
	 */
	public void setTxnErrParam(HashMap txnErrParam) {
		this.txnErrParam = txnErrParam;
	}
	/**
	 * @return the sendGroupId
	 */
	public String getSendGroupId() {
		return sendGroupId;
	}
	/**
	 * @param sendGroupId the sendGroupId to set
	 */
	public void setSendGroupId(String sendGroupId) {
		this.sendGroupId = sendGroupId;
	}
	/**
	 * @return the sendUserId
	 */
	public String getSendUserId() {
		return sendUserId;
	}
	/**
	 * @param sendUserId the sendUserId to set
	 */
	public void setSendUserId(String sendUserId) {
		this.sendUserId = sendUserId;
	}
	public String getSendAllGroupIds() {
		return sendAllGroupIds;
	}

	public void setSendAllGroupIds(String sendAllGroupIds) {
		this.sendAllGroupIds = sendAllGroupIds;
	}

	public String getSendAllUserIds() {
		return sendAllUserIds;
	}

	public void setSendAllUserIds(String sendAllUserIds) {
		this.sendAllUserIds = sendAllUserIds;
	}

	/**
	 * @return the sendRoleId
	 */
	public String getSendRoleId() {
		return sendRoleId;
	}
	/**
	 * @param sendRoleId the sendRoleId to set
	 */
	public void setSendRoleId(String sendRoleId) {
		this.sendRoleId = sendRoleId;
	}
	/**
	 * @return the sendRoleName
	 */
	public String getSendRoleName() {
		return sendRoleName;
	}
	/**
	 * @param sendRoleName the sendRoleName to set
	 */
	public void setSendRoleName(String sendRoleName) {
		this.sendRoleName = sendRoleName;
	}
	/**
	 * @return the sendRoleType
	 */
	public String getSendRoleType() {
		return sendRoleType;
	}
	/**
	 * @param sendRoleType the sendRoleType to set
	 */
	public void setSendRoleType(String sendRoleType) {
		this.sendRoleType = sendRoleType;
	}
	
	public String getSendCategoryId() {
		return sendCategoryId;
	}

	public void setSendCategoryId(String sendCategoryId) {
		this.sendCategoryId = sendCategoryId;
	}
	
	public String getSendCategoryName() {
		return sendCategoryName;
	}

	public void setSendCategoryName(String sendCategoryName) {
		this.sendCategoryName = sendCategoryName;
	}
	/**
	 * @return the sendLoginId
	 */
	public String getSendLoginId() {
		return sendLoginId;
	}
	/**
	 * @param sendLoginId the sendLoginId to set
	 */
	public void setSendLoginId(String sendLoginId) {
		this.sendLoginId = sendLoginId;
	}
	/**
	 * @return the sendEmailId
	 */
	public String getSendEmailId() {
		return sendEmailId;
	}
	/**
	 * @param sendEmailId the sendEmailId to set
	 */
	public void setSendEmailId(String sendEmailId) {
		this.sendEmailId = sendEmailId;
	}
	/**
	 * @return the sendRegistrationDate
	 */
	public String getSendRegistrationDate() {
		return sendRegistrationDate;
	}
	/**
	 * @param sendRegistrationDate the sendRegistrationDate to set
	 */
	public void setSendRegistrationDate(String sendRegistrationDate) {
		this.sendRegistrationDate = sendRegistrationDate;
	}
	/**
	 * @return the sendFirstName
	 */
	public String getSendFirstName() {
		return sendFirstName;
	}
	/**
	 * @param sendFirstName the sendFirstName to set
	 */
	public void setSendFirstName(String sendFirstName) {
		this.sendFirstName = sendFirstName;
	}
	/**
	 * @return the sendMiddleName
	 */
	public String getSendMiddleName() {
		return sendMiddleName;
	}
	/**
	 * @param sendMiddleName the sendMiddleName to set
	 */
	public void setSendMiddleName(String sendMiddleName) {
		this.sendMiddleName = sendMiddleName;
	}
	/**
	 * @return the sendLastName
	 */
	public String getSendLastName() {
		return sendLastName;
	}
	/**
	 * @param sendLastName the sendLastName to set
	 */
	public void setSendLastName(String sendLastName) {
		this.sendLastName = sendLastName;
	}
	/**
	 * @return the sendGender
	 */
	public String getSendGender() {
		return sendGender;
	}
	/**
	 * @param sendGender the sendGender to set
	 */
	public void setSendGender(String sendGender) {
		this.sendGender = sendGender;
	}
		
	public String getSenderNationality() {
		return senderNationality;
	}

	public void setSenderNationality(String senderNationality) {
		this.senderNationality = senderNationality;
	}

	/**
	 * @return the sendCountryCode
	 */
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	/**
	 * @param sendCountryCode the sendCountryCode to set
	 */
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	/**
	 * @return the sendCurrencyCode
	 */
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	/**
	 * @param sendCurrencyCode the sendCurrencyCode to set
	 */
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	/**
	 * @return the recvCountryCode
	 */
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	/**
	 * @param recvCountryCode the recvCountryCode to set
	 */
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	/**
	 * @return the recvCurrencyCode
	 */
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	/**
	 * @param recvCurrencyCode the recvCurrencyCode to set
	 */
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	/**
	 * @return the sendModeCode
	 */
	public String getSendModeCode() {
		return sendModeCode;
	}
	/**
	 * @param sendModeCode the sendModeCode to set
	 */
	public void setSendModeCode(String sendModeCode) {
		this.sendModeCode = sendModeCode;
	}
	/**
	 * @return the receiveModeCode
	 */
	public String getReceiveModeCode() {
		return receiveModeCode;
	}
	/**
	 * @param receiveModeCode the receiveModeCode to set
	 */
	public void setReceiveModeCode(String receiveModeCode) {
		this.receiveModeCode = receiveModeCode;
	}
	/**
	 * @return the programCode
	 */
	public String getProgramCode() {
		return programCode;
	}
	/**
	 * @param programCode the programCode to set
	 */
	public void setProgramCode(String programCode) {
		this.programCode = programCode;
	}
	
	
	public String getTransactionPurposeDesc() {
		return transactionPurposeDesc;
	}

	public void setTransactionPurposeDesc(String transactionPurposeDesc) {
		this.transactionPurposeDesc = transactionPurposeDesc;
	}

	/**
	 * @return the transactionPurpose
	 */
	public String getTransactionPurpose() {
		return transactionPurpose;
	}
	/**
	 * @param transactionPurpose the transactionPurpose to set
	 */
	public void setTransactionPurpose(String transactionPurpose) {
		this.transactionPurpose = transactionPurpose;
	}
	
	public String getSourceOfFund() {
		return sourceOfFund;
	}

	public void setSourceOfFund(String sourceOfFund) {
		this.sourceOfFund = sourceOfFund;
	}

	public String getTransactionSubPurpose() {
		return transactionSubPurpose;
	}

	public void setTransactionSubPurpose(String transactionSubPurpose) {
		this.transactionSubPurpose = transactionSubPurpose;
	}

	public String getTransactionSubPurposeDesc() {
		return transactionSubPurposeDesc;
	}

	public void setTransactionSubPurposeDesc(String transactionSubPurposeDesc) {
		this.transactionSubPurposeDesc = transactionSubPurposeDesc;
	}

	/**
	 * @return the transactionPersonalMessage
	 */
	public String getTransactionPersonalMessage() {
		return transactionPersonalMessage;
	}
	/**
	 * @param transactionPersonalMessage the transactionPersonalMessage to set
	 */
	public void setTransactionPersonalMessage(String transactionPersonalMessage) {
		this.transactionPersonalMessage = transactionPersonalMessage;
	}
	/**
	 * @return the transactionAmount
	 */
	public String getTransactionAmount() {
		return transactionAmount;
	}
	/**
	 * @param transactionAmount the transactionAmount to set
	 */
	public void setTransactionAmount(String transactionAmount) {
		this.transactionAmount = transactionAmount;
	}
	
	public String getRevTransactionAmount() {
		return revTransactionAmount;
	}

	public void setRevTransactionAmount(String revTransactionAmount) {
		this.revTransactionAmount = revTransactionAmount;
	}

	/**
	 * @return the transactionNetAmount
	 */
	public String getTransactionNetAmount() {
		return transactionNetAmount;
	}
	/**
	 * @param transactionNetAmount the transactionNetAmount to set
	 */
	public void setTransactionNetAmount(String transactionNetAmount) {
		this.transactionNetAmount = transactionNetAmount;
	}
	
	public String getAgencyBranchState() {
		return agencyBranchState;
	}

	public void setAgencyBranchState(String agencyBranchState) {
		this.agencyBranchState = agencyBranchState;
	}
	
	/**
	 * @return the transactionDestinationAmount
	 */
	public String getTransactionDestinationAmount() {
		return transactionDestinationAmount;
	}
	/**
	 * @param transactionDestinationAmount the transactionDestinationAmount to set
	 */
	public void setTransactionDestinationAmount(String transactionDestinationAmount) {
		this.transactionDestinationAmount = transactionDestinationAmount;
	}
	
	public String getEnteredAmount() {
		return enteredAmount;
	}

	public void setEnteredAmount(String enteredAmount) {
		this.enteredAmount = enteredAmount;
	}

	public String getConvSendAmount() {
		return convSendAmount;
	}

	public void setConvSendAmount(String convSendAmount) {
		this.convSendAmount = convSendAmount;
	}

	/**
	 * @return the outwardTransactionFlag
	 */
	public String getOutwardTransactionFlag() {
		return outwardTransactionFlag;
	}
	/**
	 * @param outwardTransactionFlag the outwardTransactionFlag to set
	 */
	public void setOutwardTransactionFlag(String outwardTransactionFlag) {
		this.outwardTransactionFlag = outwardTransactionFlag;
	}
	/**
	 * @return the recvGroupId
	 */
	public String getRecvGroupId() {
		return recvGroupId;
	}
	/**
	 * @param recvGroupId the recvGroupId to set
	 */
	public void setRecvGroupId(String recvGroupId) {
		this.recvGroupId = recvGroupId;
	}
	/**
	 * @return the recvUserId
	 */
	public String getRecvUserId() {
		return recvUserId;
	}
	/**
	 * @param recvUserId the recvUserId to set
	 */
	public void setRecvUserId(String recvUserId) {
		this.recvUserId = recvUserId;
	}
	/**
	 * @return the recvLoginId
	 */
	public String getRecvLoginId() {
		return recvLoginId;
	}
	/**
	 * @param recvLoginId the recvLoginId to set
	 */
	public void setRecvLoginId(String recvLoginId) {
		this.recvLoginId = recvLoginId;
	}
	/**
	 * @return the recvNickName
	 */
	public String getRecvNickName() {
		return recvNickName;
	}
	/**
	 * @param recvNickName the recvNickName to set
	 */
	public void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}
	/**
	 * @return the recvRoleId
	 */
	public String getRecvRoleId() {
		return recvRoleId;
	}
	/**
	 * @param recvRoleId the recvRoleId to set
	 */
	public void setRecvRoleId(String recvRoleId) {
		this.recvRoleId = recvRoleId;
	}
	/**
	 * @return the recvRoleType
	 */
	public String getRecvRoleType() {
		return recvRoleType;
	}
	/**
	 * @param recvRoleType the recvRoleType to set
	 */
	public void setRecvRoleType(String recvRoleType) {
		this.recvRoleType = recvRoleType;
	}
	/**
	 * @return the achAccId
	 */
	public String getAchAccId() {
		return achAccId;
	}
	/**
	 * @param achAccId the achAccId to set
	 */
	public void setAchAccId(String achAccId) {
		this.achAccId = achAccId;
	}
	/**
	 * @return the achAccountHolder
	 */
	public String getAchAccountHolder() {
		return achAccountHolder;
	}
	/**
	 * @param achAccountHolder the achAccountHolder to set
	 */
	public void setAchAccountHolder(String achAccountHolder) {
		this.achAccountHolder = achAccountHolder;
	}
	/**
	 * @return the achBankName
	 */
	public String getAchBankName() {
		return achBankName;
	}
	/**
	 * @param achBankName the achBankName to set
	 */
	public void setAchBankName(String achBankName) {
		this.achBankName = achBankName;
	}
	/**
	 * @return the routingNo
	 */
	public String getRoutingNo() {
		return routingNo;
	}
	/**
	 * @param routingNo the routingNo to set
	 */
	public void setRoutingNo(String routingNo) {
		this.routingNo = routingNo;
	}
	/**
	 * @return the achAccountNo
	 */
	public String getAchAccountNo() {
		return achAccountNo;
	}
	/**
	 * @param achAccountNo the achAccountNo to set
	 */
	public void setAchAccountNo(String achAccountNo) {
		this.achAccountNo = achAccountNo;
	}
	/**
	 * @return the achAccountType
	 */
	public String getAchAccountType() {
		return achAccountType;
	}
	/**
	 * @param achAccountType the achAccountType to set
	 */
	public void setAchAccountType(String achAccountType) {
		this.achAccountType = achAccountType;
	}
	/**
	 * @return the achRecordStatus
	 */
	public String getAchRecordStatus() {
		return achRecordStatus;
	}
	/**
	 * @param achRecordStatus the achRecordStatus to set
	 */
	public void setAchRecordStatus(String achRecordStatus) {
		this.achRecordStatus = achRecordStatus;
	}
	/**
	 * @return the isAccountVerified
	 */
	public String getIsAccountVerified() {
		return isAccountVerified;
	}
	/**
	 * @param isAccountVerified the isAccountVerified to set
	 */
	public void setIsAccountVerified(String isAccountVerified) {
		this.isAccountVerified = isAccountVerified;
	}
	/**
	 * @return the amount1
	 */
	public String getAmount1() {
		return amount1;
	}
	/**
	 * @param amount1 the amount1 to set
	 */
	public void setAmount1(String amount1) {
		this.amount1 = amount1;
	}
	/**
	 * @return the amount2
	 */
	public String getAmount2() {
		return amount2;
	}
	/**
	 * @param amount2 the amount2 to set
	 */
	public void setAmount2(String amount2) {
		this.amount2 = amount2;
	}
	/**
	 * @return the amount3
	 */
	public String getAmount3() {
		return amount3;
	}
	/**
	 * @param amount3 the amount3 to set
	 */
	public void setAmount3(String amount3) {
		this.amount3 = amount3;
	}
	
	public String getSendAccId() {
		return sendAccId;
	}

	public void setSendAccId(String sendAccId) {
		this.sendAccId = sendAccId;
	}
	
	public String getSenderBankName() {
		return senderBankName;
	}

	public Hashtable getExtraParam() {
		return extraParam;
	}

	public void setExtraParam(Hashtable extraParam) {
		this.extraParam = extraParam;
	}

	public String getSortCode() {
		return sortCode;
	}

	public void setSortCode(String sortCode) {
		this.sortCode = sortCode;
	}

	public void setSenderBankName(String senderBankName) {
		this.senderBankName = senderBankName;
	}

	public String getSenderAccountNo() {
		return senderAccountNo;
	}

	public void setSenderAccountNo(String senderAccountNo) {
		this.senderAccountNo = senderAccountNo;
	}

	public String getSenderBankBranch() {
		return senderBankBranch;
	}

	public void setSenderBankBranch(String senderBankBranch) {
		this.senderBankBranch = senderBankBranch;
	}

	/**
	 * @return the traceNo
	 */
	public String getTraceNo() {
		return traceNo;
	}
	/**
	 * @param traceNo the traceNo to set
	 */
	public void setTraceNo(String traceNo) {
		this.traceNo = traceNo;
	}
	/**
	 * @return the isRiskLimitDefine
	 */
	public boolean isRiskLimitDefine() {
		return isRiskLimitDefine;
	}
	/**
	 * @param isRiskLimitDefine the isRiskLimitDefine to set
	 */
	public void setRiskLimitDefine(boolean isRiskLimitDefine) {
		this.isRiskLimitDefine = isRiskLimitDefine;
	}
	/**
	 * @return the isGlobalRiskLimitApplicable
	 */
	public boolean isGlobalRiskLimitApplicable() {
		return isGlobalRiskLimitApplicable;
	}
	/**
	 * @param isGlobalRiskLimitApplicable the isGlobalRiskLimitApplicable to set
	 */
	public void setGlobalRiskLimitApplicable(boolean isGlobalRiskLimitApplicable) {
		this.isGlobalRiskLimitApplicable = isGlobalRiskLimitApplicable;
	}
	/**
	 * @return the isRiskLimitApplicable
	 */
	public boolean isRiskLimitApplicable() {
		return isRiskLimitApplicable;
	}
	/**
	 * @param isRiskLimitApplicable the isRiskLimitApplicable to set
	 */
	public void setRiskLimitApplicable(boolean isRiskLimitApplicable) {
		this.isRiskLimitApplicable = isRiskLimitApplicable;
	}
	/**
	 * @return the isAmountInRange
	 */
	public boolean isAmountInRange() {
		return isAmountInRange;
	}
	/**
	 * @param isAmountInRange the isAmountInRange to set
	 */
	public void setAmountInRange(boolean isAmountInRange) {
		this.isAmountInRange = isAmountInRange;
	}
	/**
	 * @return the isSenderRiskLimitCompatible
	 */
	public boolean isSenderRiskLimitCompatible() {
		return isSenderRiskLimitCompatible;
	}
	/**
	 * @param isSenderRiskLimitCompatible the isSenderRiskLimitCompatible to set
	 */
	public void setSenderRiskLimitCompatible(boolean isSenderRiskLimitCompatible) {
		this.isSenderRiskLimitCompatible = isSenderRiskLimitCompatible;
	}
	/**
	 * @return the isRiskLimitCompatible
	 */
	public boolean isRiskLimitCompatible() {
		return isRiskLimitCompatible;
	}
	/**
	 * @param isRiskLimitCompatible the isRiskLimitCompatible to set
	 */
	public void setRiskLimitCompatible(boolean isRiskLimitCompatible) {
		this.isRiskLimitCompatible = isRiskLimitCompatible;
	}
	/**
	 * @return the isFeeDefine
	 */
	public boolean isFeeDefine() {
		return isFeeDefine;
	}
	/**
	 * @param isFeeDefine the isFeeDefine to set
	 */
	public void setFeeDefine(boolean isFeeDefine) {
		this.isFeeDefine = isFeeDefine;
	}
	/**
	 * @return the groupTxnFee
	 */
	public String getGroupTxnFee() {
		return groupTxnFee;
	}
	/**
	 * @param groupTxnFee the groupTxnFee to set
	 */
	public void setGroupTxnFee(String groupTxnFee) {
		this.groupTxnFee = groupTxnFee;
	}
	/**
	 * @return the isGroupFeeApplicable
	 */
	public String getIsGroupFeeApplicable() {
		return isGroupFeeApplicable;
	}
	/**
	 * @param isGroupFeeApplicable the isGroupFeeApplicable to set
	 */
	public void setIsGroupFeeApplicable(String isGroupFeeApplicable) {
		this.isGroupFeeApplicable = isGroupFeeApplicable;
	}
	/**
	 * @return the custTxnFee
	 */
	public String getCustTxnFee() {
		return custTxnFee;
	}
	/**
	 * @param custTxnFee the custTxnFee to set
	 */
	public void setCustTxnFee(String custTxnFee) {
		this.custTxnFee = custTxnFee;
	}
	/**
	 * @return the isCustFeeApplicable
	 */
	public String getIsCustFeeApplicable() {
		return isCustFeeApplicable;
	}
	/**
	 * @param isCustFeeApplicable the isCustFeeApplicable to set
	 */
	public void setIsCustFeeApplicable(String isCustFeeApplicable) {
		this.isCustFeeApplicable = isCustFeeApplicable;
	}
	
	/**
	 * @return the isOptionalFeeApplicable
	 */
	public String getIsOptionalFeeApplicable() {
		return isOptionalFeeApplicable;
	}
	/**
	 * @param isOptionalFeeApplicable the isOptionalFeeApplicable to set
	 */
	public void setIsOptionalFeeApplicable(String isOptionalFeeApplicable) {
		this.isOptionalFeeApplicable = isOptionalFeeApplicable;
	}
	
	/**
	 * @return the totalFee
	 */
	public String getTotalFee() {
		return totalFee;
	}
	/**
	 * @param totalFee the totalFee to set
	 */
	public void setTotalFee(String totalFee) {
		this.totalFee = totalFee;
	}
	
	public String getTotalFeeWithoutPromo() {
		return totalFeeWithoutPromo;
	}

	public void setTotalFeeWithoutPromo(String totalFeeWithoutPromo) {
		this.totalFeeWithoutPromo = totalFeeWithoutPromo;
	}
	
	public String getFeeWithPromo() {
		return feeWithPromo;
	}

	public void setFeeWithPromo(String feeWithPromo) {
		this.feeWithPromo = feeWithPromo;
	}

	/**
	 * @return the feeFlatPercFlag
	 */
	public String getFeeFlatPercFlag() {
		return feeFlatPercFlag;
	}
	/**
	 * @param feeFlatPercFlag the feeFlatPercFlag to set
	 */
	public void setFeeFlatPercFlag(String feeFlatPercFlag) {
		this.feeFlatPercFlag = feeFlatPercFlag;
	}
	
	public String getFeeType() {
		return feeType;
	}

	public void setFeeType(String feeType) {
		this.feeType = feeType;
	}
	
	public String getFeeTax() {
		return feeTax;
	}

	public void setFeeTax(String feeTax) {
		this.feeTax = feeTax;
	}
	
	public String getFeeTaxPercentage() {
		return feeTaxPercentage;
	}

	public void setFeeTaxPercentage(String feeTaxPercentage) {
		this.feeTaxPercentage = feeTaxPercentage;
	}

	public String getMerchantTxnFee() {
		return merchantTxnFee;
	}

	public void setMerchantTxnFee(String merchantTxnFee) {
		this.merchantTxnFee = merchantTxnFee;
	}

	public String getIsMerchantFeeApplicable() {
		return isMerchantFeeApplicable;
	}

	public void setIsMerchantFeeApplicable(String ismerchantFeeApplicable) {
		this.isMerchantFeeApplicable = ismerchantFeeApplicable;
	}

	public String getMerchFeeFlatPercFlag() {
		return merchFeeFlatPercFlag;
	}

	public void setMerchFeeFlatPercFlag(String merchFeeFlatPercFlag) {
		this.merchFeeFlatPercFlag = merchFeeFlatPercFlag;
	}

	public boolean isFixFeeDefine() {
		return isFixFeeDefine;
	}

	public void setFixFeeDefine(boolean isFixFeeDefine) {
		this.isFixFeeDefine = isFixFeeDefine;
	}

	public String getFixGroupTxnFee() {
		return fixGroupTxnFee;
	}

	public void setFixGroupTxnFee(String fixGroupTxnFee) {
		this.fixGroupTxnFee = fixGroupTxnFee;
	}

	public String getFixIsGroupFeeApplicable() {
		return fixIsGroupFeeApplicable;
	}

	public void setFixIsGroupFeeApplicable(String fixIsGroupFeeApplicable) {
		this.fixIsGroupFeeApplicable = fixIsGroupFeeApplicable;
	}

	public String getFixCustTxnFee() {
		return fixCustTxnFee;
	}

	public void setFixCustTxnFee(String fixCustTxnFee) {
		this.fixCustTxnFee = fixCustTxnFee;
	}

	public String getFixIsCustFeeApplicable() {
		return fixIsCustFeeApplicable;
	}

	public void setFixIsCustFeeApplicable(String fixIsCustFeeApplicable) {
		this.fixIsCustFeeApplicable = fixIsCustFeeApplicable;
	}

	public String getFixFlatPercFlag() {
		return fixFlatPercFlag;
	}

	public void setFixFlatPercFlag(String fixFlatPercFlag) {
		this.fixFlatPercFlag = fixFlatPercFlag;
	}
	
	public String getFixFeeType() {
		return fixFeeType;
	}

	public void setFixFeeType(String fixFeeType) {
		this.fixFeeType = fixFeeType;
	}
	
	/**
	 * @return the isCurrencyRateDefine
	 */
	public boolean isCurrencyRateDefine() {
		return isCurrencyRateDefine;
	}
	/**
	 * @param isCurrencyRateDefine the isCurrencyRateDefine to set
	 */
	public void setCurrencyRateDefine(boolean isCurrencyRateDefine) {
		this.isCurrencyRateDefine = isCurrencyRateDefine;
	}
	
	
	public String getMarketExchangeRate() {
		return marketExchangeRate;
	}

	public void setMarketExchangeRate(String marketExchangeRate) {
		this.marketExchangeRate = marketExchangeRate;
	}

	/**
	 * @return the conversionRate
	 */
	public String getConversionRate() {
		return conversionRate;
	}
	/**
	 * @param conversionRate the conversionRate to set
	 */
	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}
	/**
	 * @return the groupTxnSpread
	 */
	public String getGroupTxnSpread() {
		return groupTxnSpread;
	}
	/**
	 * @param groupTxnSpread the groupTxnSpread to set
	 */
	public void setGroupTxnSpread(String groupTxnSpread) {
		this.groupTxnSpread = groupTxnSpread;
	}
	/**
	 * @return the isGroupSpreadApplicable
	 */
	public String getIsGroupSpreadApplicable() {
		return isGroupSpreadApplicable;
	}
	/**
	 * @param isGroupSpreadApplicable the isGroupSpreadApplicable to set
	 */
	public void setIsGroupSpreadApplicable(String isGroupSpreadApplicable) {
		this.isGroupSpreadApplicable = isGroupSpreadApplicable;
	}
	/**
	 * @return the rgTxnSpread
	 */
	public String getRgTxnSpread() {
		return rgTxnSpread;
	}
	/**
	 * @param rgTxnSpread the rgTxnSpread to set
	 */
	public void setRgTxnSpread(String rgTxnSpread) {
		this.rgTxnSpread = rgTxnSpread;
	}
	/**
	 * @return the isRGSpreadApplicable
	 */
	public String getIsRGSpreadApplicable() {
		return isRGSpreadApplicable;
	}
	/**
	 * @param isRGSpreadApplicable the isRGSpreadApplicable to set
	 */
	public void setIsRGSpreadApplicable(String isRGSpreadApplicable) {
		this.isRGSpreadApplicable = isRGSpreadApplicable;
	}
	/**
	 * @return the merchTxnSpread
	 */
	public String getMerchTxnSpread() {
		return merchTxnSpread;
	}
	/**
	 * @param merchTxnSpread the merchTxnSpread to set
	 */
	public void setMerchTxnSpread(String merchTxnSpread) {
		this.merchTxnSpread = merchTxnSpread;
	}
	/**
	 * @return the isMerchSpreadApplicable
	 */
	public String getIsMerchSpreadApplicable() {
		return isMerchSpreadApplicable;
	}
	/**
	 * @param isMerchSpreadApplicable the isMerchSpreadApplicable to set
	 */
	public void setIsMerchSpreadApplicable(String isMerchSpreadApplicable) {
		this.isMerchSpreadApplicable = isMerchSpreadApplicable;
	}
	/**
	 * @return the totalSpread
	 */
	public String getTotalSpread() {
		return totalSpread;
	}
	/**
	 * @param totalSpread the totalSpread to set
	 */
	public void setTotalSpread(String totalSpread) {
		this.totalSpread = totalSpread;
	}
	/**
	 * @return the currRateFlatPercFlag
	 */
	public String getCurrRateFlatPercFlag() {
		return currRateFlatPercFlag;
	}
	/**
	 * @param currRateFlatPercFlag the currRateFlatPercFlag to set
	 */
	public void setCurrRateFlatPercFlag(String currRateFlatPercFlag) {
		this.currRateFlatPercFlag = currRateFlatPercFlag;
	}
	
	public String getTxnSpread1() {
		return txnSpread1;
	}

	public void setTxnSpread1(String txnSpread1) {
		this.txnSpread1 = txnSpread1;
	}

	public String getTxnSpread2() {
		return txnSpread2;
	}

	public void setTxnSpread2(String txnSpread2) {
		this.txnSpread2 = txnSpread2;
	}

	public String getFixTxnSpread1() {
		return fixTxnSpread1;
	}

	public void setFixTxnSpread1(String fixTxnSpread1) {
		this.fixTxnSpread1 = fixTxnSpread1;
	}

	public String getFixTxnSpread2() {
		return fixTxnSpread2;
	}

	public void setFixTxnSpread2(String fixTxnSpread2) {
		this.fixTxnSpread2 = fixTxnSpread2;
	}

	/**
	 * @return the netConversionRate
	 */
	public String getNetConversionRate() {
		return netConversionRate;
	}
	/**
	 * @param netConversionRate the netConversionRate to set
	 */
	public void setNetConversionRate(String netConversionRate) {
		this.netConversionRate = netConversionRate;
	}
	/**
	 * @return the groupConvSpread
	 */
	public String getGroupConvSpread() {
		return groupConvSpread;
	}
	/**
	 * @param groupConvSpread the groupConvSpread to set
	 */
	public void setGroupConvSpread(String groupConvSpread) {
		this.groupConvSpread = groupConvSpread;
	}
	/**
	 * @return the isGroupConvSpreadApplicable
	 */
	public String getIsGroupConvSpreadApplicable() {
		return isGroupConvSpreadApplicable;
	}
	/**
	 * @param isGroupConvSpreadApplicable the isGroupConvSpreadApplicable to set
	 */
	public void setIsGroupConvSpreadApplicable(String isGroupConvSpreadApplicable) {
		this.isGroupConvSpreadApplicable = isGroupConvSpreadApplicable;
	}
	/**
	 * @return the rgConvSpread
	 */
	public String getRgConvSpread() {
		return rgConvSpread;
	}
	/**
	 * @param rgConvSpread the rgConvSpread to set
	 */
	public void setRgConvSpread(String rgConvSpread) {
		this.rgConvSpread = rgConvSpread;
	}
	/**
	 * @return the isRGConvSpreadApplicable
	 */
	public String getIsRGConvSpreadApplicable() {
		return isRGConvSpreadApplicable;
	}
	/**
	 * @param isRGConvSpreadApplicable the isRGConvSpreadApplicable to set
	 */
	public void setIsRGConvSpreadApplicable(String isRGConvSpreadApplicable) {
		this.isRGConvSpreadApplicable = isRGConvSpreadApplicable;
	}
	/**
	 * @return the totalConvSpread
	 */
	public String getTotalConvSpread() {
		return totalConvSpread;
	}
	/**
	 * @param totalConvSpread the totalConvSpread to set
	 */
	public void setTotalConvSpread(String totalConvSpread) {
		this.totalConvSpread = totalConvSpread;
	}
		
	public int getDecimalValue() {
		return decimalValue;
	}

	public void setDecimalValue(int decimalValue) {
		this.decimalValue = decimalValue;
	}
	
	public String getConversionRateApplied() {
		return conversionRateApplied;
	}

	public void setConversionRateApplied(String conversionRateApplied) {
		this.conversionRateApplied = conversionRateApplied;
	}
	
	public String getRateWithoutPromo() {
		return rateWithoutPromo;
	}

	public void setRateWithoutPromo(String rateWithoutPromo) {
		this.rateWithoutPromo = rateWithoutPromo;
	}
	
	public String getFixedAmountFlag() {
		return fixedAmountFlag;
	}

	public void setFixedAmountFlag(String fixedAmountFlag) {
		this.fixedAmountFlag = fixedAmountFlag;
	}

	/**
	 * @return the isServiceChargeDefine
	 */
	public boolean isServiceChargeDefine() {
		return isServiceChargeDefine;
	}
	/**
	 * @param isServiceChargeDefine the isServiceChargeDefine to set
	 */
	public void setServiceChargeDefine(boolean isServiceChargeDefine) {
		this.isServiceChargeDefine = isServiceChargeDefine;
	}
	/**
	 * @return the groupServiceCharge
	 */
	public String getGroupServiceCharge() {
		return groupServiceCharge;
	}
	/**
	 * @param groupServiceCharge the groupServiceCharge to set
	 */
	public void setGroupServiceCharge(String groupServiceCharge) {
		this.groupServiceCharge = groupServiceCharge;
	}
	/**
	 * @return the isGroupSvcChargeApplicable
	 */
	public String getIsGroupSvcChargeApplicable() {
		return isGroupSvcChargeApplicable;
	}
	/**
	 * @param isGroupSvcChargeApplicable the isGroupSvcChargeApplicable to set
	 */
	public void setIsGroupSvcChargeApplicable(String isGroupSvcChargeApplicable) {
		this.isGroupSvcChargeApplicable = isGroupSvcChargeApplicable;
	}
	/**
	 * @return the custServiceCharge
	 */
	public String getCustServiceCharge() {
		return custServiceCharge;
	}
	/**
	 * @param custServiceCharge the custServiceCharge to set
	 */
	public void setCustServiceCharge(String custServiceCharge) {
		this.custServiceCharge = custServiceCharge;
	}
	/**
	 * @return the isCustSvcChargeApplicable
	 */
	public String getIsCustSvcChargeApplicable() {
		return isCustSvcChargeApplicable;
	}
	/**
	 * @param isCustSvcChargeApplicable the isCustSvcChargeApplicable to set
	 */
	public void setIsCustSvcChargeApplicable(String isCustSvcChargeApplicable) {
		this.isCustSvcChargeApplicable = isCustSvcChargeApplicable;
	}
	/**
	 * @return the serviceChargeFlatPercFlag
	 */
	public String getServiceChargeFlatPercFlag() {
		return serviceChargeFlatPercFlag;
	}
	/**
	 * @param serviceChargeFlatPercFlag the serviceChargeFlatPercFlag to set
	 */
	public void setServiceChargeFlatPercFlag(String serviceChargeFlatPercFlag) {
		this.serviceChargeFlatPercFlag = serviceChargeFlatPercFlag;
	}
	/**
	 * @return the totalServiceCharge
	 */
	public String getTotalServiceCharge() {
		return totalServiceCharge;
	}
	/**
	 * @param totalServiceCharge the totalServiceCharge to set
	 */
	public void setTotalServiceCharge(String totalServiceCharge) {
		this.totalServiceCharge = totalServiceCharge;
	}
	/**
	 * @return the fircFee
	 */
	public String getFircFee() {
		return fircFee;
	}
	/**
	 * @param fircFee the fircFee to set
	 */
	public void setFircFee(String fircFee) {
		this.fircFee = fircFee;
	}
	/**
	 * @return the fircFlag
	 */
	public String getFircFlag() {
		return fircFlag;
	}
	/**
	 * @param fircFlag the fircFlag to set
	 */
	public void setFircFlag(String fircFlag) {
		this.fircFlag = fircFlag;
	}
	/**
	 * @return the merchServiceCharge
	 */
	public String getMerchServiceCharge() {
		return merchServiceCharge;
	}
	/**
	 * @param merchServiceCharge the merchServiceCharge to set
	 */
	public void setMerchServiceCharge(String merchServiceCharge) {
		this.merchServiceCharge = merchServiceCharge;
	}
	/**
	 * @return the isMerchSvcChargeApplicable
	 */
	public String getIsMerchSvcChargeApplicable() {
		return isMerchSvcChargeApplicable;
	}
	/**
	 * @param isMerchSvcChargeApplicable the isMerchSvcChargeApplicable to set
	 */
	public void setIsMerchSvcChargeApplicable(String isMerchSvcChargeApplicable) {
		this.isMerchSvcChargeApplicable = isMerchSvcChargeApplicable;
	}
	/**
	 * @return the merchServiceChargeFlatPercFlag
	 */
	public String getMerchServiceChargeFlatPercFlag() {
		return merchServiceChargeFlatPercFlag;
	}
	/**
	 * @param merchServiceChargeFlatPercFlag the merchServiceChargeFlatPercFlag to set
	 */
	public void setMerchServiceChargeFlatPercFlag(
			String merchServiceChargeFlatPercFlag) {
		this.merchServiceChargeFlatPercFlag = merchServiceChargeFlatPercFlag;
	}
	/**
	 * @return the isServiceTaxDefine
	 */
	public boolean isServiceTaxDefine() {
		return isServiceTaxDefine;
	}
	/**
	 * @param isServiceTaxDefine the isServiceTaxDefine to set
	 */
	public void setServiceTaxDefine(boolean isServiceTaxDefine) {
		this.isServiceTaxDefine = isServiceTaxDefine;
	}
	/**
	 * @return the compoundType
	 */
	public String getCompoundType() {
		return compoundType;
	}
	/**
	 * @param compoundType the compoundType to set
	 */
	public void setCompoundType(String compoundType) {
		this.compoundType = compoundType;
	}
	/**
	 * @return the defaultServTaxFlat
	 */
	public String getDefaultServTaxFlat() {
		return defaultServTaxFlat;
	}
	/**
	 * @param defaultServTaxFlat the defaultServTaxFlat to set
	 */
	public void setDefaultServTaxFlat(String defaultServTaxFlat) {
		this.defaultServTaxFlat = defaultServTaxFlat;
	}
	/**
	 * @return the servTax
	 */
	public String getServTax() {
		return servTax;
	}
	/**
	 * @param servTax the servTax to set
	 */
	public void setServTax(String servTax) {
		this.servTax = servTax;
	}
	/**
	 * @return the servTaxFlatPercFlag
	 */
	public String getServTaxFlatPercFlag() {
		return servTaxFlatPercFlag;
	}
	/**
	 * @param servTaxFlatPercFlag the servTaxFlatPercFlag to set
	 */
	public void setServTaxFlatPercFlag(String servTaxFlatPercFlag) {
		this.servTaxFlatPercFlag = servTaxFlatPercFlag;
	}
	/**
	 * @return the eduCessTax
	 */
	public String getEduCessTax() {
		return eduCessTax;
	}
	/**
	 * @param eduCessTax the eduCessTax to set
	 */
	public void setEduCessTax(String eduCessTax) {
		this.eduCessTax = eduCessTax;
	}
	/**
	 * @return the eduCessFlatPercFlag
	 */
	public String getEduCessFlatPercFlag() {
		return eduCessFlatPercFlag;
	}
	/**
	 * @param eduCessFlatPercFlag the eduCessFlatPercFlag to set
	 */
	public void setEduCessFlatPercFlag(String eduCessFlatPercFlag) {
		this.eduCessFlatPercFlag = eduCessFlatPercFlag;
	}
	/**
	 * @return the highEduCessTax
	 */
	public String getHighEduCessTax() {
		return highEduCessTax;
	}
	/**
	 * @param highEduCessTax the highEduCessTax to set
	 */
	public void setHighEduCessTax(String highEduCessTax) {
		this.highEduCessTax = highEduCessTax;
	}
	/**
	 * @return the highEduCessFlatPercFlag
	 */
	public String getHighEduCessFlatPercFlag() {
		return highEduCessFlatPercFlag;
	}
	/**
	 * @param highEduCessFlatPercFlag the highEduCessFlatPercFlag to set
	 */
	public void setHighEduCessFlatPercFlag(String highEduCessFlatPercFlag) {
		this.highEduCessFlatPercFlag = highEduCessFlatPercFlag;
	}
	/**
	 * @return the maxServTaxAllowed
	 */
	public String getMaxServTaxAllowed() {
		return maxServTaxAllowed;
	}
	/**
	 * @param maxServTaxAllowed the maxServTaxAllowed to set
	 */
	public void setMaxServTaxAllowed(String maxServTaxAllowed) {
		this.maxServTaxAllowed = maxServTaxAllowed;
	}
	/**
	 * @return the maxServTaxAllowedApplicable
	 */
	public String getMaxServTaxAllowedApplicable() {
		return maxServTaxAllowedApplicable;
	}
	/**
	 * @param maxServTaxAllowedApplicable the maxServTaxAllowedApplicable to set
	 */
	public void setMaxServTaxAllowedApplicable(String maxServTaxAllowedApplicable) {
		this.maxServTaxAllowedApplicable = maxServTaxAllowedApplicable;
	}
	/**
	 * @return the rgtn
	 */
	public String getRgtn() {
		return rgtn;
	}
	/**
	 * @param rgtn the rgtn to set
	 */
	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}
	/**
	 * @return the groupTransactionId
	 */
	public String getGroupTransactionId() {
		return groupTransactionId;
	}
	/**
	 * @param groupTransactionId the groupTransactionId to set
	 */
	public void setGroupTransactionId(String groupTransactionId) {
		this.groupTransactionId = groupTransactionId;
	}
	/**
	 * @return the webName
	 */
	public String getWebName() {
		return webName;
	}
	/**
	 * @param webName the webName to set
	 */
	public void setWebName(String webName) {
		this.webName = webName;
	}
	/**
	 * @return the ipAddress
	 */
	public String getIpAddress() {
		return ipAddress;
	}
	/**
	 * @param ipAddress the ipAddress to set
	 */
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	
	/**
	 * @return the sessionId
	 */
	public String getSessionId() {
		return sessionId;
	}
	/**
	 * @param sessionId the sessionId to set
	 */
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	
	public String getUlId() {
		return ulId;
	}

	public void setUlId(String ulId) {
		this.ulId = ulId;
	}	
	
	/**
	 * @return the txnType
	 */
	public String getTxnType() {
		return txnType;
	}
	/**
	 * @param txnType the txnType to set
	 */
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	/**
	 * @return the isKycTimePresent
	 */
	public boolean isKycTimePresent() {
		return isKycTimePresent;
	}
	/**
	 * @param isKycTimePresent the isKycTimePresent to set
	 */
	public void setKycTimePresent(boolean isKycTimePresent) {
		this.isKycTimePresent = isKycTimePresent;
	}
	/**
	 * @return the kycCallingDate
	 */
	public String getKycCallingDate() {
		return kycCallingDate;
	}
	/**
	 * @param kycCallingDate the kycCallingDate to set
	 */
	public void setKycCallingDate(String kycCallingDate) {
		this.kycCallingDate = kycCallingDate;
	}
	/**
	 * @return the kycFromTime
	 */
	public String getKycFromTime() {
		return kycFromTime;
	}
	/**
	 * @param kycFromTime the kycFromTime to set
	 */
	public void setKycFromTime(String kycFromTime) {
		this.kycFromTime = kycFromTime;
	}
	/**
	 * @return the kycToTime
	 */
	public String getKycToTime() {
		return kycToTime;
	}
	/**
	 * @param kycToTime the kycToTime to set
	 */
	public void setKycToTime(String kycToTime) {
		this.kycToTime = kycToTime;
	}
	/**
	 * @return the kycFromTime1
	 */
	public String getKycFromTime1() {
		return kycFromTime1;
	}
	/**
	 * @param kycFromTime1 the kycFromTime1 to set
	 */
	public void setKycFromTime1(String kycFromTime1) {
		this.kycFromTime1 = kycFromTime1;
	}
	/**
	 * @return the kycToTime1
	 */
	public String getKycToTime1() {
		return kycToTime1;
	}
	/**
	 * @param kycToTime1 the kycToTime1 to set
	 */
	public void setKycToTime1(String kycToTime1) {
		this.kycToTime1 = kycToTime1;
	}
	/**
	 * @param ssn the ssn to set
	 */
	public void setSsn(String ssn) {
		this.ssn = ssn;
	}
	/**
	 * @return the ssn
	 */
	public String getSsn() {
		return ssn;
	}
	
	/**
	 * @param sin the sin to set
	 */
	public void setSin(String sin) {
		this.sin = sin;
	}
	/**
	 * @return the sin
	 */
	public String getSin() {
		return sin;
	}
	
	/**
	 * @param kycSenderCallingDate the kycSenderCallingDate to set
	 */
	public void setKycSenderCallingDate(String kycSenderCallingDate) {
		this.kycSenderCallingDate = kycSenderCallingDate;
	}
	/**
	 * @return the kycSenderCallingDate
	 */
	public String getKycSenderCallingDate() {
		return kycSenderCallingDate;
	}
	/**
	 * @param kycSenderTimeFrom the kycSenderTimeFrom to set
	 */
	public void setKycSenderTimeFrom(String kycSenderTimeFrom) {
		this.kycSenderTimeFrom = kycSenderTimeFrom;
	}
	/**
	 * @return the kycSenderTimeFrom
	 */
	public String getKycSenderTimeFrom() {
		return kycSenderTimeFrom;
	}
	/**
	 * @param kycSenderTimeFrom1 the kycSenderTimeFrom1 to set
	 */
	public void setKycSenderTimeFrom1(String kycSenderTimeFrom1) {
		this.kycSenderTimeFrom1 = kycSenderTimeFrom1;
	}
	/**
	 * @return the kycSenderTimeFrom1
	 */
	public String getKycSenderTimeFrom1() {
		return kycSenderTimeFrom1;
	}
	/**
	 * @param kycSenderTimeZone the kycSenderTimeZone to set
	 */
	public void setKycSenderTimeZone(String kycSenderTimeZone) {
		this.kycSenderTimeZone = kycSenderTimeZone;
	}
	/**
	 * @return the kycSenderTimeZone
	 */
	public String getKycSenderTimeZone() {
		return kycSenderTimeZone;
	}
	
	public String getPepStatus() {
		return pepStatus;
	}

	public void setPepStatus(String pepStatus) {
		this.pepStatus = pepStatus;
	}
	
	public String getPayModeType1() {
		return payModeType1;
	}

	public void setPayModeType1(String payModeType1) {
		this.payModeType1 = payModeType1;
	}

	public String getPayModeTypeCharges1() {
		return payModeTypeCharges1;
	}

	public void setPayModeTypeCharges1(String payModeTypeCharges1) {
		this.payModeTypeCharges1 = payModeTypeCharges1;
	}

	public String getPayModeType2() {
		return payModeType2;
	}

	public void setPayModeType2(String payModeType2) {
		this.payModeType2 = payModeType2;
	}

	public String getPayModeTypeCharges2() {
		return payModeTypeCharges2;
	}

	public void setPayModeTypeCharges2(String payModeTypeCharges2) {
		this.payModeTypeCharges2 = payModeTypeCharges2;
	}

	public String getSendAmtBenefit() {
		return sendAmtBenefit;
	}

	public void setSendAmtBenefit(String sendAmtBenefit) {
		this.sendAmtBenefit = sendAmtBenefit;
	}

	public String getRecvAmtBenefit() {
		return recvAmtBenefit;
	}

	public void setRecvAmtBenefit(String recvAmtBenefit) {
		this.recvAmtBenefit = recvAmtBenefit;
	}

	public String getFeeBenefit() {
		return feeBenefit;
	}

	public void setFeeBenefit(String feeBenefit) {
		this.feeBenefit = feeBenefit;
	}
	
	public String getPromoAmountDiscount() {
		return promoAmountDiscount;
	}

	public void setPromoAmountDiscount(String promoAmountDiscount) {
		this.promoAmountDiscount = promoAmountDiscount;
	}
	
	public String getPayModeType3() {
		return payModeType3;
	}

	public void setPayModeType3(String payModeType3) {
		this.payModeType3 = payModeType3;
	}

	public String getPayModeTypeCharges3() {
		return payModeTypeCharges3;
	}

	public void setPayModeTypeCharges3(String payModeTypeCharges3) {
		this.payModeTypeCharges3 = payModeTypeCharges3;
	}

	public String getPayModeType4() {
		return payModeType4;
	}

	public void setPayModeType4(String payModeType4) {
		this.payModeType4 = payModeType4;
	}

	public String getPayModeTypeCharges4() {
		return payModeTypeCharges4;
	}

	public void setPayModeTypeCharges4(String payModeTypeCharges4) {
		this.payModeTypeCharges4 = payModeTypeCharges4;
	}

	public String getPayModeType5() {
		return payModeType5;
	}

	public void setPayModeType5(String payModeType5) {
		this.payModeType5 = payModeType5;
	}

	public String getPayModeTypeCharges5() {
		return payModeTypeCharges5;
	}

	public void setPayModeTypeCharges5(String payModeTypeCharges5) {
		this.payModeTypeCharges5 = payModeTypeCharges5;
	}
	
	public String getPayModeTypeAmount1() {
		return payModeTypeAmount1;
	}

	public void setPayModeTypeAmount1(String payModeTypeAmount1) {
		this.payModeTypeAmount1 = payModeTypeAmount1;
	}

	public String getPayModeTypeAmount2() {
		return payModeTypeAmount2;
	}

	public void setPayModeTypeAmount2(String payModeTypeAmount2) {
		this.payModeTypeAmount2 = payModeTypeAmount2;
	}

	public String getPayModeTypeAmount3() {
		return payModeTypeAmount3;
	}

	public void setPayModeTypeAmount3(String payModeTypeAmount3) {
		this.payModeTypeAmount3 = payModeTypeAmount3;
	}

	public String getPayModeTypeAmount4() {
		return payModeTypeAmount4;
	}

	public void setPayModeTypeAmount4(String payModeTypeAmount4) {
		this.payModeTypeAmount4 = payModeTypeAmount4;
	}

	public String getPayModeTypeAmount5() {
		return payModeTypeAmount5;
	}

	public void setPayModeTypeAmount5(String payModeTypeAmount5) {
		this.payModeTypeAmount5 = payModeTypeAmount5;
	}
	
	public String getPayModeTypeFee1() {
		return payModeTypeFee1;
	}

	public void setPayModeTypeFee1(String payModeTypeFee1) {
		this.payModeTypeFee1 = payModeTypeFee1;
	}

	public String getPayModeTypeFee2() {
		return payModeTypeFee2;
	}

	public void setPayModeTypeFee2(String payModeTypeFee2) {
		this.payModeTypeFee2 = payModeTypeFee2;
	}

	public String getPayModeTypeFee3() {
		return payModeTypeFee3;
	}

	public void setPayModeTypeFee3(String payModeTypeFee3) {
		this.payModeTypeFee3 = payModeTypeFee3;
	}

	public String getPayModeTypeFee4() {
		return payModeTypeFee4;
	}

	public void setPayModeTypeFee4(String payModeTypeFee4) {
		this.payModeTypeFee4 = payModeTypeFee4;
	}

	public String getPayModeTypeFee5() {
		return payModeTypeFee5;
	}

	public void setPayModeTypeFee5(String payModeTypeFee5) {
		this.payModeTypeFee5 = payModeTypeFee5;
	}
	
	public String getSourceOfFundName() {
		return sourceOfFundName;
	}

	public void setSourceOfFundName(String sourceOfFundName) {
		this.sourceOfFundName = sourceOfFundName;
	}
	
	public String getFeeTaxWithoutPromo() {
		return feeTaxWithoutPromo;
	}
	public void setFeeTaxWithoutPromo(String feeTaxWithoutPromo) {
		this.feeTaxWithoutPromo = feeTaxWithoutPromo;
	}
	public void resetTransactionDataObj()
	{
		sendGroupId = null;
		sendUserId = null;
		sendAllGroupIds = null;
		sendAllUserIds = null;
		sendRoleId = null;
		sendCategoryId = null;
		sendCategoryName = null;
		sendRoleName = null;
		sendRoleType = null;
		sendLoginId = null;
		sendEmailId = null;
		sendRegistrationDate = null;
		sendFirstName = null;
		sendMiddleName = null;
		sendLastName = null;
		sendGender = null;
		senderNationality =null;
		
		sendAmtRoundingOption  = 0;
		sendAmtDecimals = 0;
		
		roundingOption =  0;
		destAmtDecimals = 0;
		exchnageRateDecimals = 0;
		exRateRoundingOption = 0;
		ferExpiryDays = 0;
		
		channelId = null;
		
		corrBankId = null;
		corrBankLabelCode = null;
		corrBankValueCode = null; 	
		
		mandateType = "ANY";
		
		interimCountryCode = null;    
		interimCurrencyCode = null;    
		interimSendAmount = null;
		interimConversionRate = null;
		sendInterimConversionRate = null;
		
		liveRateS = null;
		liveRateI = null;
		dealRateS = null;
		dealRateI = null;
		
		rangeType = null;
		minRangeType = "0";
		maxRangeType = "0";
		
		entityId = null;
		branchId = null;
		agentId = null;
		agencyBranchState = null;
		processingPartner = null;
		processingPartnerBranch = null;
		agentTranFlag = false;
		agentLimitCheckFlag = false;
		agentGroupServiceChargeCheckFlag = false;
		agentGroupServiceTaxCheckFlag = false;
		
		bankFeeFlag = false;
		ancFeeFlag = false;
		bncFeeFlag = false;
		tlrFeeFlag = false;
		
		bankRateFlag = false;
		ancRateFlag = false;
		bncRateFlag = false;
		tlrRateFlag = false;
		
		bankGroupTxnFee = "0";
		bankIsGroupFeeApplicable = null;
		bankCustTxnFee = "0";
		bankIsCustFeeApplicable = null;
		bankFlatPercFlag = null;
		bankFeeType = null;

		ancGroupTxnFee = "0";
		ancIsGroupFeeApplicable = null;
		ancCustTxnFee = "0";
		ancIsCustFeeApplicable = null;
		ancFlatPercFlag = null;
		ancFeeType = null;

		bncGroupTxnFee = "0";
		bncIsGroupFeeApplicable = null;
		bncCustTxnFee = "0";
		bncIsCustFeeApplicable = null;
		bncFlatPercFlag = null;
		bncFeeType = null;

		tlrGroupTxnFee = "0";
		tlrIsGroupFeeApplicable = null;
		tlrCustTxnFee = "0";
		tlrIsCustFeeApplicable = null;
		tlrFlatPercFlag = null;
		tlrFeeType = null;
		
		bankConversionRate = "";
		bankGroupTxnSpread = "";
		bankIsGroupSpreadApplicable = "";
		bankRgTxnSpread = "";
		bankIsRGSpreadApplicable = "";
		bankTotalspread = "";
		bankRateFlatPercFlag = "";
		bankGroupConvSpread = "";
		bankIsGroupConvSpreadApplicable = "";
		bankRgConvSpread = "";
		bankIsRGConvSpreadApplicable = "";
		bankTotalConvSpread = "";
		bankOutwardFlag = "";
		bankRangeType = null;
		bankMinRangeType = "0";
		bankMaxRangeType = "0";

		ancConversionRate = "";
		ancGroupTxnSpread = "";
		ancIsGroupSpreadApplicable = "";
		ancRgTxnSpread = "";
		ancIsRGSpreadApplicable = "";
		ancTotalspread = "";
		ancRateFlatPercFlag = "";
		ancGroupConvSpread = "";
		ancIsGroupConvSpreadApplicable = "";
		ancRgConvSpread = "";
		ancIsRGConvSpreadApplicable = "";
		ancTotalConvSpread = "";
		ancOutwardFlag = "";
		ancRangeType = null;
		ancMinRangeType = "0";
		ancMaxRangeType = "0";

		bncConversionRate = "";
		bncGroupTxnSpread = "";
		bncIsGroupSpreadApplicable = "";
		bncRgTxnSpread = "";
		bncIsRGSpreadApplicable = "";
		bncTotalspread = "";
		bncRateFlatPercFlag = "";
		bncGroupConvSpread = "";
		bncIsGroupConvSpreadApplicable = "";
		bncRgConvSpread = "";
		bncIsRGConvSpreadApplicable = "";
		bncTotalConvSpread = "";
		bncOutwardFlag = "";
		bncRangeType = null;
		bncMinRangeType = "0";
		bncMaxRangeType = "0";

		tlrConversionRate = "";
		tlrGroupTxnSpread = "";
		tlrIsGroupSpreadApplicable = "";
		tlrRgTxnSpread = "";
		tlrIsRGSpreadApplicable = "";
		tlrTotalspread = "";
		tlrRateFlatPercFlag = "";
		tlrGroupConvSpread = "";
		tlrIsGroupConvSpreadApplicable = "";
		tlrRgConvSpread = "";
		tlrIsRGConvSpreadApplicable = "";
		tlrTotalConvSpread = "";
		tlrOutwardFlag = "";
		tlrRangeType = null;
		tlrMinRangeType = "0";
		tlrMaxRangeType = "0";
		
		limitCountryCode	= null;
		limitCurrencyCode = null;	
		limitSendAmount = null;
		limitConversionRate = null;
		limitWithFee = "N";
		txnComplianceCheck = "N";
		limitonOccupation = "N";
		isComplianceApplicable="N";
		complianceRulesApplied="N";
		complianceRulesAlert = "N";

		sendCountryCode = null;
		sendCurrencyCode = null;
		recvCountryCode = null;
		recvCurrencyCode = null;
		sendModeCode = null;
		receiveModeCode = null;
		programCode = null;

		transactionPurpose = null;
		transactionPurposeDesc = null;
		transactionSubPurpose = null;
		transactionSubPurposeDesc = null;
		transactionPersonalMessage = null;
		
		sourceOfFund = null;
		sourceOfFundName = null;

		transactionAmount = "0";
		revTransactionAmount = "0";
		transactionNetAmount = "0";
		transactionDestinationAmount = "0";
		
		enteredAmount = "0";
		convSendAmount = "0";
		
		sendAmtBenefit = "0";
		recvAmtBenefit = "0";
		feeBenefit = "0";
		promoAmountDiscount = "0";

		outwardTransactionFlag = "N";

		recvGroupId = null;
		recvUserId = null;
		recvLoginId = null;    
		recvNickName = null;
		recvRoleId = null;
		recvRoleType = null;

		achAccId = null;
		achAccountHolder = null;
		achBankName = null;
		routingNo = null;
		achAccountNo = null;
		achAccountType = null;
		achRecordStatus = null;
		isAccountVerified = null;
		
		amount1 = null;
		amount2 = null;
		amount3 = null;

		senderBankName = null;
		senderBankBranch = null;
		senderAccountNo = null;
		traceNo = null;
		sendAccId = null;
		occupationId ="";
		
		// added for australia
		swiftCode = null;
		bsbCode = null;
		sortCode = null;
		
		ssn = null;
		sin = null;

		isRiskLimitDefine = false;
		isGlobalRiskLimitApplicable = false;
		isRiskLimitApplicable= false;
		isAmountInRange = false;
		isSenderRiskLimitCompatible = false;
		isRiskLimitCompatible = false;

		isFeeDefine = false;
		groupTxnFee = "0";
		isGroupFeeApplicable = null;
		custTxnFee = "0";
		isCustFeeApplicable = null;
		totalFee = "0";
		totalFeeWithoutPromo = "0";
		feeWithPromo = "0";
		feeFlatPercFlag = null;	
		feeType = null;
		isOptionalFeeApplicable = "N";
		feeTax = "0";
		feeTaxWithoutPromo = "0";
		feeTaxPercentage = "0";
		merchantTxnFee = "0";
		isMerchantFeeApplicable = "N";
		merchFeeFlatPercFlag = "F";
		
		isFixFeeDefine = false;
		fixGroupTxnFee = "0";
		fixIsGroupFeeApplicable = null;
		fixCustTxnFee = "0";
		fixIsCustFeeApplicable = null;
		fixFlatPercFlag = null;
		fixFeeType = null;

		isCurrencyRateDefine = false;
		conversionRate = "0";
		rateWithoutPromo = "0";
		fixedAmountFlag = "FSA";
		marketExchangeRate = null;
		groupTxnSpread = "0";
		isGroupSpreadApplicable = null;
		rgTxnSpread = "0";
		isRGSpreadApplicable = null;
		merchTxnSpread = "0";
		isMerchSpreadApplicable = null;
		totalSpread = "0";
		currRateFlatPercFlag = null;
		netConversionRate = "0";
		groupConvSpread = "0";
		isGroupConvSpreadApplicable = null;
		rgConvSpread = "0";
		isRGConvSpreadApplicable = null;
		totalConvSpread = "0";
		
		isFixConversionRateDefine = false;     
		fixConversionRate = "0";               
		fixGroupTxnSpread = "0";               
		fixIsGroupSpreadApplicable = null;     
		fixRgTxnSpread = "0";                  
		fixIsRGSpreadApplicable = null;        
		fixMerchTxnSpread = "0";               
		fixIsMerchSpreadApplicable = null;     
		fixTotalSpread = "0";                  
		fixCurrRateFlatPercFlag = null;        
		fixOutwardFlag = "N";
		
		isServiceChargeDefine = false;
		groupServiceCharge = "0";
		isGroupSvcChargeApplicable = null;
		custServiceCharge = "0";
		isCustSvcChargeApplicable = null;
		serviceChargeFlatPercFlag = null;
		totalServiceCharge = "0";
		fircFee = "0";
		fircFlag = "N";
		merchServiceCharge = "0";
		isMerchSvcChargeApplicable  = null;
		merchServiceChargeFlatPercFlag  = null;

		isServiceTaxDefine = false;
		compoundType = null;
		defaultServTaxFlat = null;
		servTax = "0";
		servTaxFlatPercFlag = null;
		eduCessTax = "0";
		eduCessFlatPercFlag = null;
		highEduCessTax = "0";
		highEduCessFlatPercFlag = null;
		maxServTaxAllowed = "0";
		maxServTaxAllowedApplicable = null;

		rgtn = null;
		txnRefNumber = null;
		groupTransactionId = "NA";

		webName = null;
		ipAddress = null;
		sessionId = null;
		ulId = null;
		txnType = null;
		promoCode = null;

		isKycTimePresent = false;
		kycCallingDate = null;
		kycFromTime = null;
		kycToTime = null;
		kycFromTime1 = null;
		kycToTime1 = null;
		isVerificationRequired = false;
		isPromoApplicable = false;
		isCategoryPromoApplicable = false;
		promoFlatPercFlag = null;
		isPrefRateApplicable = false;
		prefRatePromoCode = null;
		prefRateFlatPercFlag = null;
		prefRateValue = null;
		isCustomPromoApplicable = false;
		customPromoCode1 = null;
		customPromoFlatPercFlag1 = null;
		customPromoValue1 = null;
		customPromoType1 = null;
		customPromoCode2 = null;
		customPromoFlatPercFlag2 = null;
		customPromoValue2 = null;
		customPromoType2 = null;
		loyaltyCategory = null;
		loyaltyRank = null;
		txnEarnedLoyaltyPoints = null;
		txnRedeemLoyaltyPoints = null;
		outwardCorridorFlag = null;
		outwardFlag = null;
		promoValue = null;
		promoText = null;
		promoType = null;
		expDeliveryDate = null;
		expDeliveryDateTZ = null;
		senderAccountHolder = null;
		pepStatus = "";
		
		payModeType1 = null;
		payModeTypeCharges1 = null;
		payModeType2 = null;
		payModeTypeCharges2 = null;
		payModeType3 = null;
		payModeTypeCharges3 = null;
		payModeType4 = null;
		payModeTypeCharges4 = null;
		payModeType5 = null;
		payModeTypeCharges5 = null;
		
		payModeTypeAmount1 = null;
		payModeTypeAmount2 = null;
		payModeTypeAmount3 = null;
		payModeTypeAmount4 = null;
		payModeTypeAmount5 = null;
		payModeTypeFee1 = null;
		payModeTypeFee2 = null;
		payModeTypeFee3 = null;
		payModeTypeFee4 = null;
		payModeTypeFee5 = null;
		
		txnSessionId = "";
		recvAgentId = "";
		
		multiRateProcPartnerApplicable = "N";
		
		setKycSenderCallingDate(null);
		setKycSenderTimeFrom(null);
		setKycSenderTimeFrom1(null);
		setKycSenderTimeZone(null);
		
		userIPData = null;
		extraParam = new Hashtable();
		
		qryMap =  new LinkedHashMap<String,ArrayList>();
		
		promoMap =  new LinkedHashMap<String,PromoApplicableDataObj>();
	}	
	
	/**
	 * @param promoCode the promoCode to set
	 */
	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}
	/**
	 * @return the promoCode
	 */
	public String getPromoCode() {
		return promoCode;
	}
	/**
	 * @return the isVerificationRequired
	 */
	public boolean isVerificationRequired() {
		return isVerificationRequired;
	}
	/**
	 * @param isVerificationRequired the isVerificationRequired to set
	 */
	public void setVerificationRequired(boolean isVerificationRequired) {
		this.isVerificationRequired = isVerificationRequired;
	}
	
	public boolean isPromoApplicable() {
		return isPromoApplicable;
	}

	public void setPromoApplicable(boolean isPromoApplicable) {
		this.isPromoApplicable = isPromoApplicable;
	}
	
	public boolean isCategoryPromoApplicable() {
		return isCategoryPromoApplicable;
	}

	public void setCategoryPromoApplicable(boolean isCategoryPromoApplicable) {
		this.isCategoryPromoApplicable = isCategoryPromoApplicable;
	}

	public String getPromoFlatPercFlag() {
		return promoFlatPercFlag;
	}

	public void setPromoFlatPercFlag(String promoFlatPercFlag) {
		this.promoFlatPercFlag = promoFlatPercFlag;
	}
	
	public boolean isPrefRateApplicable() {
		return isPrefRateApplicable;
	}

	public void setPrefRateApplicable(boolean isPrefRateApplicable) {
		this.isPrefRateApplicable = isPrefRateApplicable;
	}
	
	public String getPrefRatePromoCode() {
		return prefRatePromoCode;
	}

	public void setPrefRatePromoCode(String prefRatePromoCode) {
		this.prefRatePromoCode = prefRatePromoCode;
	}

	public String getPrefRateFlatPercFlag() {
		return prefRateFlatPercFlag;
	}

	public void setPrefRateFlatPercFlag(String prefRateFlatPercFlag) {
		this.prefRateFlatPercFlag = prefRateFlatPercFlag;
	}

	public String getPrefRateValue() {
		return prefRateValue;
	}

	public void setPrefRateValue(String prefRateValue) {
		this.prefRateValue = prefRateValue;
	}

	public boolean isCustomPromoApplicable() {
		return isCustomPromoApplicable;
	}

	public void setCustomPromoApplicable(boolean isCustomPromoApplicable) {
		this.isCustomPromoApplicable = isCustomPromoApplicable;
	}

	public String getCustomPromoCode1() {
		return customPromoCode1;
	}

	public void setCustomPromoCode1(String customPromoCode1) {
		this.customPromoCode1 = customPromoCode1;
	}

	public String getCustomPromoFlatPercFlag1() {
		return customPromoFlatPercFlag1;
	}

	public void setCustomPromoFlatPercFlag1(String customPromoFlatPercFlag1) {
		this.customPromoFlatPercFlag1 = customPromoFlatPercFlag1;
	}

	public String getCustomPromoValue1() {
		return customPromoValue1;
	}

	public void setCustomPromoValue1(String customPromoValue1) {
		this.customPromoValue1 = customPromoValue1;
	}

	public String getCustomPromoType1() {
		return customPromoType1;
	}

	public void setCustomPromoType1(String customPromoType1) {
		this.customPromoType1 = customPromoType1;
	}

	public String getCustomPromoCode2() {
		return customPromoCode2;
	}

	public void setCustomPromoCode2(String customPromoCode2) {
		this.customPromoCode2 = customPromoCode2;
	}

	public String getCustomPromoFlatPercFlag2() {
		return customPromoFlatPercFlag2;
	}

	public void setCustomPromoFlatPercFlag2(String customPromoFlatPercFlag2) {
		this.customPromoFlatPercFlag2 = customPromoFlatPercFlag2;
	}

	public String getCustomPromoValue2() {
		return customPromoValue2;
	}

	public void setCustomPromoValue2(String customPromoValue2) {
		this.customPromoValue2 = customPromoValue2;
	}

	public String getCustomPromoType2() {
		return customPromoType2;
	}

	public void setCustomPromoType2(String customPromoType2) {
		this.customPromoType2 = customPromoType2;
	}

	/**
	 * @return the txnRefNumber
	 */
	public String getTxnRefNumber() {
		return txnRefNumber;
	}
	/**
	 * @param txnRefNumber the txnRefNumber to set
	 */
	public void setTxnRefNumber(String txnRefNumber) {
		this.txnRefNumber = txnRefNumber;
	}
	
	public String getLoyaltyCategory() {
		return loyaltyCategory;
	}

	public void setLoyaltyCategory(String loyaltyCategory) {
		this.loyaltyCategory = loyaltyCategory;
	}

	public String getLoyaltyRank() {
		return loyaltyRank;
	}

	public void setLoyaltyRank(String loyaltyRank) {
		this.loyaltyRank = loyaltyRank;
	}
	
	public String getTxnEarnedLoyaltyPoints() {
		return txnEarnedLoyaltyPoints;
	}

	public void setTxnEarnedLoyaltyPoints(String txnEarnedLoyaltyPoints) {
		this.txnEarnedLoyaltyPoints = txnEarnedLoyaltyPoints;
	}
	
	public String getTxnRedeemLoyaltyPoints() {
		return txnRedeemLoyaltyPoints;
	}

	public void setTxnRedeemLoyaltyPoints(String txnRedeemLoyaltyPoints) {
		this.txnRedeemLoyaltyPoints = txnRedeemLoyaltyPoints;
	}

	public String getOutwardCorridorFlag() {
		return outwardCorridorFlag;
	}

	public void setOutwardCorridorFlag(String outwardCorridorFlag) {
		this.outwardCorridorFlag = outwardCorridorFlag;
	}

	public String getOutwardFlag() {
		return outwardFlag;
	}

	public void setOutwardFlag(String outwardFlag) {
		this.outwardFlag = outwardFlag;
	}

	public String getPromoValue() {
		return promoValue;
	}

	public void setPromoValue(String promoValue) {
		this.promoValue = promoValue;
	}

	public String getPromoText() {
		return promoText;
	}

	public void setPromoText(String promoText) {
		this.promoText = promoText;
	}

	public String getPromoType() {
		return promoType;
	}

	public void setPromoType(String promoType) {
		this.promoType = promoType;
	}

	public String getExpDeliveryDate() {
		return expDeliveryDate;
	}

	public void setExpDeliveryDate(String expDeliveryDate) {
		this.expDeliveryDate = expDeliveryDate;
	}
	
	public String getExpDeliveryDateTZ() {
		return expDeliveryDateTZ;
	}

	public void setExpDeliveryDateTZ(String expDeliveryDateTZ) {
		this.expDeliveryDateTZ = expDeliveryDateTZ;
	}

	public String getSenderAccountHolder() {
		return senderAccountHolder;
	}

	public void setSenderAccountHolder(String senderAccountHolder) {
		this.senderAccountHolder = senderAccountHolder;
	}
	
	public boolean isFixConversionRateDefine() {
		return isFixConversionRateDefine;
	}

	public void setFixConversionRateDefine(boolean isFixConversionRateDefine) {
		this.isFixConversionRateDefine = isFixConversionRateDefine;
	}

	public String getFixConversionRate() {
		return fixConversionRate;
	}

	public void setFixConversionRate(String fixConversionRate) {
		this.fixConversionRate = fixConversionRate;
	}

	public String getFixGroupTxnSpread() {
		return fixGroupTxnSpread;
	}

	public void setFixGroupTxnSpread(String fixGroupTxnSpread) {
		this.fixGroupTxnSpread = fixGroupTxnSpread;
	}

	public String getFixIsGroupSpreadApplicable() {
		return fixIsGroupSpreadApplicable;
	}

	public void setFixIsGroupSpreadApplicable(String fixIsGroupSpreadApplicable) {
		this.fixIsGroupSpreadApplicable = fixIsGroupSpreadApplicable;
	}

	public String getFixRgTxnSpread() {
		return fixRgTxnSpread;
	}

	public void setFixRgTxnSpread(String fixRgTxnSpread) {
		this.fixRgTxnSpread = fixRgTxnSpread;
	}

	public String getFixIsRGSpreadApplicable() {
		return fixIsRGSpreadApplicable;
	}

	public void setFixIsRGSpreadApplicable(String fixIsRGSpreadApplicable) {
		this.fixIsRGSpreadApplicable = fixIsRGSpreadApplicable;
	}

	public String getFixMerchTxnSpread() {
		return fixMerchTxnSpread;
	}

	public void setFixMerchTxnSpread(String fixMerchTxnSpread) {
		this.fixMerchTxnSpread = fixMerchTxnSpread;
	}

	public String getFixIsMerchSpreadApplicable() {
		return fixIsMerchSpreadApplicable;
	}

	public void setFixIsMerchSpreadApplicable(String fixIsMerchSpreadApplicable) {
		this.fixIsMerchSpreadApplicable = fixIsMerchSpreadApplicable;
	}

	public String getFixTotalSpread() {
		return fixTotalSpread;
	}

	public void setFixTotalSpread(String fixTotalSpread) {
		this.fixTotalSpread = fixTotalSpread;
	}

	public String getFixCurrRateFlatPercFlag() {
		return fixCurrRateFlatPercFlag;
	}

	public void setFixCurrRateFlatPercFlag(String fixCurrRateFlatPercFlag) {
		this.fixCurrRateFlatPercFlag = fixCurrRateFlatPercFlag;
	}
	
	public String getFixOutwardFlag() {
		return fixOutwardFlag;
	}

	public void setFixOutwardFlag(String fixOutwardFlag) {
		this.fixOutwardFlag = fixOutwardFlag;
	}
	
	public int getRoundingOption() {
		return roundingOption;
	}

	public void setRoundingOption(int roundingOption) {
		this.roundingOption = roundingOption;
	}
	
	public int getDestAmtDecimals() {
		return destAmtDecimals;
	}

	public void setDestAmtDecimals(int destAmtDecimals) {
		this.destAmtDecimals = destAmtDecimals;
	}

	public int getSendAmtRoundingOption() {
		return sendAmtRoundingOption;
	}

	public void setSendAmtRoundingOption(int sendAmtRoundingOption) {
		this.sendAmtRoundingOption = sendAmtRoundingOption;
	}

	public int getSendAmtDecimals() {
		return sendAmtDecimals;
	}

	public void setSendAmtDecimals(int sendAmtDecimals) {
		this.sendAmtDecimals = sendAmtDecimals;
	}
	
	public int getExchnageRateDecimals() {
		return exchnageRateDecimals;
	}

	public void setExchnageRateDecimals(int exchnageRateDecimals) {
		this.exchnageRateDecimals = exchnageRateDecimals;
	}
	
	public int getExRateRoundingOption() {
		return exRateRoundingOption;
	}

	public void setExRateRoundingOption(int exRateRoundingOption) {
		this.exRateRoundingOption = exRateRoundingOption;
	}

	public int getFerExpiryDays() {
		return ferExpiryDays;
	}

	public void setFerExpiryDays(int ferExpiryDays) {
		this.ferExpiryDays = ferExpiryDays;
	}

	public String getChannelId() {
		return channelId;
	}

	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}
	
	public String getInterimCountryCode() {
		return interimCountryCode;
	}

	public void setInterimCountryCode(String interimCountryCode) {
		this.interimCountryCode = interimCountryCode;
	}

	public String getInterimCurrencyCode() {
		return interimCurrencyCode;
	}

	public void setInterimCurrencyCode(String interimCurrencyCode) {
		this.interimCurrencyCode = interimCurrencyCode;
	}

	public String getInterimSendAmount() {
		return interimSendAmount;
	}

	public void setInterimSendAmount(String interimSendAmount) {
		this.interimSendAmount = interimSendAmount;
	}

	public String getInterimConversionRate() {
		return interimConversionRate;
	}

	public void setInterimConversionRate(String interimConversionRate) {
		this.interimConversionRate = interimConversionRate;
	}
	
	public String getSendInterimConversionRate() {
		return sendInterimConversionRate;
	}

	public void setSendInterimConversionRate(String sendInterimConversionRate) {
		this.sendInterimConversionRate = sendInterimConversionRate;
	}
	
	public String getLiveRateS() {
		return liveRateS;
	}

	public void setLiveRateS(String liveRateS) {
		this.liveRateS = liveRateS;
	}

	public String getLiveRateI() {
		return liveRateI;
	}

	public void setLiveRateI(String liveRateI) {
		this.liveRateI = liveRateI;
	}

	public String getDealRateS() {
		return dealRateS;
	}

	public void setDealRateS(String dealRateS) {
		this.dealRateS = dealRateS;
	}

	public String getDealRateI() {
		return dealRateI;
	}

	public void setDealRateI(String dealRateI) {
		this.dealRateI = dealRateI;
	}

	public String getCorrBankId() {
		return corrBankId;
	}

	public void setCorrBankId(String corrBankId) {
		this.corrBankId = corrBankId;
	}

	public String getCorrBankLabelCode() {
		return corrBankLabelCode;
	}

	public void setCorrBankLabelCode(String corrBankLabelCode) {
		this.corrBankLabelCode = corrBankLabelCode;
	}

	public String getCorrBankValueCode() {
		return corrBankValueCode;
	}

	public void setCorrBankValueCode(String corrBankValueCode) {
		this.corrBankValueCode = corrBankValueCode;
	}
	
	public String getMandateType() {
		return mandateType;
	}

	public void setMandateType(String mandateType) {
		this.mandateType = mandateType;
	}

	public String getEntityId() {
		return entityId;
	}

	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	public String getBranchId() {
		return branchId;
	}
	
	public String getAgentId() {
		return agentId;
	}

	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getProcessingPartnerBranch() {
		return processingPartnerBranch;
	}

	public void setProcessingPartnerBranch(String processingPartnerBranch) {
		this.processingPartnerBranch = processingPartnerBranch;
	}

	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	
	public boolean isAgentTranFlag() {
		return agentTranFlag;
	}

	public void setAgentTranFlag(boolean agentTranFlag) {
		this.agentTranFlag = agentTranFlag;
	}

	public boolean isAgentLimitCheckFlag() {
		return agentLimitCheckFlag;
	}

	public void setAgentLimitCheckFlag(boolean agentLimitCheckFlag) {
		this.agentLimitCheckFlag = agentLimitCheckFlag;
	}
	
	public boolean isAgentGroupServiceChargeCheckFlag() {
		return agentGroupServiceChargeCheckFlag;
	}

	public void setAgentGroupServiceChargeCheckFlag(boolean agentGroupServiceChargeCheckFlag) {
		this.agentGroupServiceChargeCheckFlag = agentGroupServiceChargeCheckFlag;
	}

	public boolean isAgentGroupServiceTaxCheckFlag() {
		return agentGroupServiceTaxCheckFlag;
	}

	public void setAgentGroupServiceTaxCheckFlag(boolean agentGroupServiceTaxCheckFlag) {
		this.agentGroupServiceTaxCheckFlag = agentGroupServiceTaxCheckFlag;
	}

	public boolean isBankFeeFlag() {
		return bankFeeFlag;
	}

	public void setBankFeeFlag(boolean bankFeeFlag) {
		this.bankFeeFlag = bankFeeFlag;
	}

	public boolean isAncFeeFlag() {
		return ancFeeFlag;
	}

	public void setAncFeeFlag(boolean ancFeeFlag) {
		this.ancFeeFlag = ancFeeFlag;
	}

	public boolean isBncFeeFlag() {
		return bncFeeFlag;
	}

	public void setBncFeeFlag(boolean bncFeeFlag) {
		this.bncFeeFlag = bncFeeFlag;
	}

	public boolean isTlrFeeFlag() {
		return tlrFeeFlag;
	}

	public void setTlrFeeFlag(boolean tlrFeeFlag) {
		this.tlrFeeFlag = tlrFeeFlag;
	}

	public boolean isBankRateFlag() {
		return bankRateFlag;
	}

	public void setBankRateFlag(boolean bankRateFlag) {
		this.bankRateFlag = bankRateFlag;
	}

	public boolean isAncRateFlag() {
		return ancRateFlag;
	}

	public void setAncRateFlag(boolean ancRateFlag) {
		this.ancRateFlag = ancRateFlag;
	}

	public boolean isBncRateFlag() {
		return bncRateFlag;
	}

	public void setBncRateFlag(boolean bncRateFlag) {
		this.bncRateFlag = bncRateFlag;
	}

	public boolean isTlrRateFlag() {
		return tlrRateFlag;
	}

	public void setTlrRateFlag(boolean tlrRateFlag) {
		this.tlrRateFlag = tlrRateFlag;
	}
	
	public String getBankGroupTxnFee() {
		return bankGroupTxnFee;
	}

	public void setBankGroupTxnFee(String bankGroupTxnFee) {
		this.bankGroupTxnFee = bankGroupTxnFee;
	}

	public String getBankIsGroupFeeApplicable() {
		return bankIsGroupFeeApplicable;
	}

	public void setBankIsGroupFeeApplicable(String bankIsGroupFeeApplicable) {
		this.bankIsGroupFeeApplicable = bankIsGroupFeeApplicable;
	}

	public String getBankCustTxnFee() {
		return bankCustTxnFee;
	}

	public void setBankCustTxnFee(String bankCustTxnFee) {
		this.bankCustTxnFee = bankCustTxnFee;
	}

	public String getBankIsCustFeeApplicable() {
		return bankIsCustFeeApplicable;
	}

	public void setBankIsCustFeeApplicable(String bankIsCustFeeApplicable) {
		this.bankIsCustFeeApplicable = bankIsCustFeeApplicable;
	}

	public String getBankFlatPercFlag() {
		return bankFlatPercFlag;
	}

	public void setBankFlatPercFlag(String bankFlatPercFlag) {
		this.bankFlatPercFlag = bankFlatPercFlag;
	}

	public String getBankFeeType() {
		return bankFeeType;
	}

	public void setBankFeeType(String bankFeeType) {
		this.bankFeeType = bankFeeType;
	}

	public String getAncGroupTxnFee() {
		return ancGroupTxnFee;
	}

	public void setAncGroupTxnFee(String ancGroupTxnFee) {
		this.ancGroupTxnFee = ancGroupTxnFee;
	}

	public String getAncIsGroupFeeApplicable() {
		return ancIsGroupFeeApplicable;
	}

	public void setAncIsGroupFeeApplicable(String ancIsGroupFeeApplicable) {
		this.ancIsGroupFeeApplicable = ancIsGroupFeeApplicable;
	}

	public String getAncCustTxnFee() {
		return ancCustTxnFee;
	}

	public void setAncCustTxnFee(String ancCustTxnFee) {
		this.ancCustTxnFee = ancCustTxnFee;
	}

	public String getAncIsCustFeeApplicable() {
		return ancIsCustFeeApplicable;
	}

	public void setAncIsCustFeeApplicable(String ancIsCustFeeApplicable) {
		this.ancIsCustFeeApplicable = ancIsCustFeeApplicable;
	}

	public String getAncFlatPercFlag() {
		return ancFlatPercFlag;
	}

	public void setAncFlatPercFlag(String ancFlatPercFlag) {
		this.ancFlatPercFlag = ancFlatPercFlag;
	}

	public String getAncFeeType() {
		return ancFeeType;
	}

	public void setAncFeeType(String ancFeeType) {
		this.ancFeeType = ancFeeType;
	}

	public String getBncGroupTxnFee() {
		return bncGroupTxnFee;
	}

	public void setBncGroupTxnFee(String bncGroupTxnFee) {
		this.bncGroupTxnFee = bncGroupTxnFee;
	}

	public String getBncIsGroupFeeApplicable() {
		return bncIsGroupFeeApplicable;
	}

	public void setBncIsGroupFeeApplicable(String bncIsGroupFeeApplicable) {
		this.bncIsGroupFeeApplicable = bncIsGroupFeeApplicable;
	}

	public String getBncCustTxnFee() {
		return bncCustTxnFee;
	}

	public void setBncCustTxnFee(String bncCustTxnFee) {
		this.bncCustTxnFee = bncCustTxnFee;
	}

	public String getBncIsCustFeeApplicable() {
		return bncIsCustFeeApplicable;
	}

	public void setBncIsCustFeeApplicable(String bncIsCustFeeApplicable) {
		this.bncIsCustFeeApplicable = bncIsCustFeeApplicable;
	}

	public String getBncFlatPercFlag() {
		return bncFlatPercFlag;
	}

	public void setBncFlatPercFlag(String bncFlatPercFlag) {
		this.bncFlatPercFlag = bncFlatPercFlag;
	}

	public String getBncFeeType() {
		return bncFeeType;
	}

	public void setBncFeeType(String bncFeeType) {
		this.bncFeeType = bncFeeType;
	}

	public String getTlrGroupTxnFee() {
		return tlrGroupTxnFee;
	}

	public void setTlrGroupTxnFee(String tlrGroupTxnFee) {
		this.tlrGroupTxnFee = tlrGroupTxnFee;
	}

	public String getTlrIsGroupFeeApplicable() {
		return tlrIsGroupFeeApplicable;
	}

	public void setTlrIsGroupFeeApplicable(String tlrIsGroupFeeApplicable) {
		this.tlrIsGroupFeeApplicable = tlrIsGroupFeeApplicable;
	}

	public String getTlrCustTxnFee() {
		return tlrCustTxnFee;
	}

	public void setTlrCustTxnFee(String tlrCustTxnFee) {
		this.tlrCustTxnFee = tlrCustTxnFee;
	}

	public String getTlrIsCustFeeApplicable() {
		return tlrIsCustFeeApplicable;
	}

	public void setTlrIsCustFeeApplicable(String tlrIsCustFeeApplicable) {
		this.tlrIsCustFeeApplicable = tlrIsCustFeeApplicable;
	}

	public String getTlrFlatPercFlag() {
		return tlrFlatPercFlag;
	}

	public void setTlrFlatPercFlag(String tlrFlatPercFlag) {
		this.tlrFlatPercFlag = tlrFlatPercFlag;
	}

	public String getTlrFeeType() {
		return tlrFeeType;
	}

	public void setTlrFeeType(String tlrFeeType) {
		this.tlrFeeType = tlrFeeType;
	}

	public String getBankConversionRate() {
		return bankConversionRate;
	}

	public void setBankConversionRate(String bankConversionRate) {
		this.bankConversionRate = bankConversionRate;
	}

	public String getBankGroupTxnSpread() {
		return bankGroupTxnSpread;
	}

	public void setBankGroupTxnSpread(String bankGroupTxnSpread) {
		this.bankGroupTxnSpread = bankGroupTxnSpread;
	}

	public String getBankIsGroupSpreadApplicable() {
		return bankIsGroupSpreadApplicable;
	}

	public void setBankIsGroupSpreadApplicable(String bankIsGroupSpreadApplicable) {
		this.bankIsGroupSpreadApplicable = bankIsGroupSpreadApplicable;
	}

	public String getBankRgTxnSpread() {
		return bankRgTxnSpread;
	}

	public void setBankRgTxnSpread(String bankRgTxnSpread) {
		this.bankRgTxnSpread = bankRgTxnSpread;
	}

	public String getBankIsRGSpreadApplicable() {
		return bankIsRGSpreadApplicable;
	}

	public void setBankIsRGSpreadApplicable(String bankIsRGSpreadApplicable) {
		this.bankIsRGSpreadApplicable = bankIsRGSpreadApplicable;
	}

	public String getBankTotalspread() {
		return bankTotalspread;
	}

	public void setBankTotalspread(String bankTotalspread) {
		this.bankTotalspread = bankTotalspread;
	}

	public String getBankRateFlatPercFlag() {
		return bankRateFlatPercFlag;
	}

	public void setBankRateFlatPercFlag(String bankRateFlatPercFlag) {
		this.bankRateFlatPercFlag = bankRateFlatPercFlag;
	}

	public String getBankGroupConvSpread() {
		return bankGroupConvSpread;
	}

	public void setBankGroupConvSpread(String bankGroupConvSpread) {
		this.bankGroupConvSpread = bankGroupConvSpread;
	}

	public String getBankIsGroupConvSpreadApplicable() {
		return bankIsGroupConvSpreadApplicable;
	}

	public void setBankIsGroupConvSpreadApplicable(String bankIsGroupConvSpreadApplicable) {
		this.bankIsGroupConvSpreadApplicable = bankIsGroupConvSpreadApplicable;
	}

	public String getBankRgConvSpread() {
		return bankRgConvSpread;
	}

	public void setBankRgConvSpread(String bankRgConvSpread) {
		this.bankRgConvSpread = bankRgConvSpread;
	}

	public String getBankIsRGConvSpreadApplicable() {
		return bankIsRGConvSpreadApplicable;
	}

	public void setBankIsRGConvSpreadApplicable(String bankIsRGConvSpreadApplicable) {
		this.bankIsRGConvSpreadApplicable = bankIsRGConvSpreadApplicable;
	}

	public String getBankTotalConvSpread() {
		return bankTotalConvSpread;
	}

	public void setBankTotalConvSpread(String bankTotalConvSpread) {
		this.bankTotalConvSpread = bankTotalConvSpread;
	}

	public String getBankOutwardFlag() {
		return bankOutwardFlag;
	}

	public void setBankOutwardFlag(String bankOutwardFlag) {
		this.bankOutwardFlag = bankOutwardFlag;
	}

	public String getBankRangeType() {
		return bankRangeType;
	}

	public void setBankRangeType(String bankRangeType) {
		this.bankRangeType = bankRangeType;
	}

	public String getBankMinRangeType() {
		return bankMinRangeType;
	}

	public void setBankMinRangeType(String bankMinRangeType) {
		this.bankMinRangeType = bankMinRangeType;
	}

	public String getBankMaxRangeType() {
		return bankMaxRangeType;
	}

	public void setBankMaxRangeType(String bankMaxRangeType) {
		this.bankMaxRangeType = bankMaxRangeType;
	}

	public String getAncConversionRate() {
		return ancConversionRate;
	}

	public void setAncConversionRate(String ancConversionRate) {
		this.ancConversionRate = ancConversionRate;
	}

	public String getAncGroupTxnSpread() {
		return ancGroupTxnSpread;
	}

	public void setAncGroupTxnSpread(String ancGroupTxnSpread) {
		this.ancGroupTxnSpread = ancGroupTxnSpread;
	}

	public String getAncIsGroupSpreadApplicable() {
		return ancIsGroupSpreadApplicable;
	}

	public void setAncIsGroupSpreadApplicable(String ancIsGroupSpreadApplicable) {
		this.ancIsGroupSpreadApplicable = ancIsGroupSpreadApplicable;
	}

	public String getAncRgTxnSpread() {
		return ancRgTxnSpread;
	}

	public void setAncRgTxnSpread(String ancRgTxnSpread) {
		this.ancRgTxnSpread = ancRgTxnSpread;
	}

	public String getAncIsRGSpreadApplicable() {
		return ancIsRGSpreadApplicable;
	}

	public void setAncIsRGSpreadApplicable(String ancIsRGSpreadApplicable) {
		this.ancIsRGSpreadApplicable = ancIsRGSpreadApplicable;
	}

	public String getAncTotalspread() {
		return ancTotalspread;
	}

	public void setAncTotalspread(String ancTotalspread) {
		this.ancTotalspread = ancTotalspread;
	}

	public String getAncRateFlatPercFlag() {
		return ancRateFlatPercFlag;
	}

	public void setAncRateFlatPercFlag(String ancRateFlatPercFlag) {
		this.ancRateFlatPercFlag = ancRateFlatPercFlag;
	}

	public String getAncGroupConvSpread() {
		return ancGroupConvSpread;
	}

	public void setAncGroupConvSpread(String ancGroupConvSpread) {
		this.ancGroupConvSpread = ancGroupConvSpread;
	}

	public String getAncIsGroupConvSpreadApplicable() {
		return ancIsGroupConvSpreadApplicable;
	}

	public void setAncIsGroupConvSpreadApplicable(String ancIsGroupConvSpreadApplicable) {
		this.ancIsGroupConvSpreadApplicable = ancIsGroupConvSpreadApplicable;
	}

	public String getAncRgConvSpread() {
		return ancRgConvSpread;
	}

	public void setAncRgConvSpread(String ancRgConvSpread) {
		this.ancRgConvSpread = ancRgConvSpread;
	}

	public String getAncIsRGConvSpreadApplicable() {
		return ancIsRGConvSpreadApplicable;
	}

	public void setAncIsRGConvSpreadApplicable(String ancIsRGConvSpreadApplicable) {
		this.ancIsRGConvSpreadApplicable = ancIsRGConvSpreadApplicable;
	}

	public String getAncTotalConvSpread() {
		return ancTotalConvSpread;
	}

	public void setAncTotalConvSpread(String ancTotalConvSpread) {
		this.ancTotalConvSpread = ancTotalConvSpread;
	}

	public String getAncOutwardFlag() {
		return ancOutwardFlag;
	}

	public void setAncOutwardFlag(String ancOutwardFlag) {
		this.ancOutwardFlag = ancOutwardFlag;
	}

	public String getAncRangeType() {
		return ancRangeType;
	}

	public void setAncRangeType(String ancRangeType) {
		this.ancRangeType = ancRangeType;
	}

	public String getAncMinRangeType() {
		return ancMinRangeType;
	}

	public void setAncMinRangeType(String ancMinRangeType) {
		this.ancMinRangeType = ancMinRangeType;
	}

	public String getAncMaxRangeType() {
		return ancMaxRangeType;
	}

	public void setAncMaxRangeType(String ancMaxRangeType) {
		this.ancMaxRangeType = ancMaxRangeType;
	}

	public String getBncConversionRate() {
		return bncConversionRate;
	}

	public void setBncConversionRate(String bncConversionRate) {
		this.bncConversionRate = bncConversionRate;
	}

	public String getBncGroupTxnSpread() {
		return bncGroupTxnSpread;
	}

	public void setBncGroupTxnSpread(String bncGroupTxnSpread) {
		this.bncGroupTxnSpread = bncGroupTxnSpread;
	}

	public String getBncIsGroupSpreadApplicable() {
		return bncIsGroupSpreadApplicable;
	}

	public void setBncIsGroupSpreadApplicable(String bncIsGroupSpreadApplicable) {
		this.bncIsGroupSpreadApplicable = bncIsGroupSpreadApplicable;
	}

	public String getBncRgTxnSpread() {
		return bncRgTxnSpread;
	}

	public void setBncRgTxnSpread(String bncRgTxnSpread) {
		this.bncRgTxnSpread = bncRgTxnSpread;
	}

	public String getBncIsRGSpreadApplicable() {
		return bncIsRGSpreadApplicable;
	}

	public void setBncIsRGSpreadApplicable(String bncIsRGSpreadApplicable) {
		this.bncIsRGSpreadApplicable = bncIsRGSpreadApplicable;
	}

	public String getBncTotalspread() {
		return bncTotalspread;
	}

	public void setBncTotalspread(String bncTotalspread) {
		this.bncTotalspread = bncTotalspread;
	}

	public String getBncRateFlatPercFlag() {
		return bncRateFlatPercFlag;
	}

	public void setBncRateFlatPercFlag(String bncRateFlatPercFlag) {
		this.bncRateFlatPercFlag = bncRateFlatPercFlag;
	}

	public String getBncGroupConvSpread() {
		return bncGroupConvSpread;
	}

	public void setBncGroupConvSpread(String bncGroupConvSpread) {
		this.bncGroupConvSpread = bncGroupConvSpread;
	}

	public String getBncIsGroupConvSpreadApplicable() {
		return bncIsGroupConvSpreadApplicable;
	}

	public void setBncIsGroupConvSpreadApplicable(String bncIsGroupConvSpreadApplicable) {
		this.bncIsGroupConvSpreadApplicable = bncIsGroupConvSpreadApplicable;
	}

	public String getBncRgConvSpread() {
		return bncRgConvSpread;
	}

	public void setBncRgConvSpread(String bncRgConvSpread) {
		this.bncRgConvSpread = bncRgConvSpread;
	}

	public String getBncIsRGConvSpreadApplicable() {
		return bncIsRGConvSpreadApplicable;
	}

	public void setBncIsRGConvSpreadApplicable(String bncIsRGConvSpreadApplicable) {
		this.bncIsRGConvSpreadApplicable = bncIsRGConvSpreadApplicable;
	}

	public String getBncTotalConvSpread() {
		return bncTotalConvSpread;
	}

	public void setBncTotalConvSpread(String bncTotalConvSpread) {
		this.bncTotalConvSpread = bncTotalConvSpread;
	}

	public String getBncOutwardFlag() {
		return bncOutwardFlag;
	}

	public void setBncOutwardFlag(String bncOutwardFlag) {
		this.bncOutwardFlag = bncOutwardFlag;
	}

	public String getBncRangeType() {
		return bncRangeType;
	}

	public void setBncRangeType(String bncRangeType) {
		this.bncRangeType = bncRangeType;
	}

	public String getBncMinRangeType() {
		return bncMinRangeType;
	}

	public void setBncMinRangeType(String bncMinRangeType) {
		this.bncMinRangeType = bncMinRangeType;
	}

	public String getBncMaxRangeType() {
		return bncMaxRangeType;
	}

	public void setBncMaxRangeType(String bncMaxRangeType) {
		this.bncMaxRangeType = bncMaxRangeType;
	}

	public String getTlrConversionRate() {
		return tlrConversionRate;
	}

	public void setTlrConversionRate(String tlrConversionRate) {
		this.tlrConversionRate = tlrConversionRate;
	}

	public String getTlrGroupTxnSpread() {
		return tlrGroupTxnSpread;
	}

	public void setTlrGroupTxnSpread(String tlrGroupTxnSpread) {
		this.tlrGroupTxnSpread = tlrGroupTxnSpread;
	}

	public String getTlrIsGroupSpreadApplicable() {
		return tlrIsGroupSpreadApplicable;
	}

	public void setTlrIsGroupSpreadApplicable(String tlrIsGroupSpreadApplicable) {
		this.tlrIsGroupSpreadApplicable = tlrIsGroupSpreadApplicable;
	}

	public String getTlrRgTxnSpread() {
		return tlrRgTxnSpread;
	}

	public void setTlrRgTxnSpread(String tlrRgTxnSpread) {
		this.tlrRgTxnSpread = tlrRgTxnSpread;
	}

	public String getTlrIsRGSpreadApplicable() {
		return tlrIsRGSpreadApplicable;
	}

	public void setTlrIsRGSpreadApplicable(String tlrIsRGSpreadApplicable) {
		this.tlrIsRGSpreadApplicable = tlrIsRGSpreadApplicable;
	}

	public String getTlrTotalspread() {
		return tlrTotalspread;
	}

	public void setTlrTotalspread(String tlrTotalspread) {
		this.tlrTotalspread = tlrTotalspread;
	}

	public String getTlrRateFlatPercFlag() {
		return tlrRateFlatPercFlag;
	}

	public void setTlrRateFlatPercFlag(String tlrRateFlatPercFlag) {
		this.tlrRateFlatPercFlag = tlrRateFlatPercFlag;
	}

	public String getTlrGroupConvSpread() {
		return tlrGroupConvSpread;
	}

	public void setTlrGroupConvSpread(String tlrGroupConvSpread) {
		this.tlrGroupConvSpread = tlrGroupConvSpread;
	}

	public String getTlrIsGroupConvSpreadApplicable() {
		return tlrIsGroupConvSpreadApplicable;
	}

	public void setTlrIsGroupConvSpreadApplicable(String tlrIsGroupConvSpreadApplicable) {
		this.tlrIsGroupConvSpreadApplicable = tlrIsGroupConvSpreadApplicable;
	}

	public String getTlrRgConvSpread() {
		return tlrRgConvSpread;
	}

	public void setTlrRgConvSpread(String tlrRgConvSpread) {
		this.tlrRgConvSpread = tlrRgConvSpread;
	}

	public String getTlrIsRGConvSpreadApplicable() {
		return tlrIsRGConvSpreadApplicable;
	}

	public void setTlrIsRGConvSpreadApplicable(String tlrIsRGConvSpreadApplicable) {
		this.tlrIsRGConvSpreadApplicable = tlrIsRGConvSpreadApplicable;
	}

	public String getTlrTotalConvSpread() {
		return tlrTotalConvSpread;
	}

	public void setTlrTotalConvSpread(String tlrTotalConvSpread) {
		this.tlrTotalConvSpread = tlrTotalConvSpread;
	}

	public String getTlrOutwardFlag() {
		return tlrOutwardFlag;
	}

	public void setTlrOutwardFlag(String tlrOutwardFlag) {
		this.tlrOutwardFlag = tlrOutwardFlag;
	}

	public String getTlrRangeType() {
		return tlrRangeType;
	}

	public void setTlrRangeType(String tlrRangeType) {
		this.tlrRangeType = tlrRangeType;
	}

	public String getTlrMinRangeType() {
		return tlrMinRangeType;
	}

	public void setTlrMinRangeType(String tlrMinRangeType) {
		this.tlrMinRangeType = tlrMinRangeType;
	}

	public String getTlrMaxRangeType() {
		return tlrMaxRangeType;
	}

	public void setTlrMaxRangeType(String tlrMaxRangeType) {
		this.tlrMaxRangeType = tlrMaxRangeType;
	}

	public String getLimitCountryCode() {
		return limitCountryCode;
	}

	public void setLimitCountryCode(String limitCountryCode) {
		this.limitCountryCode = limitCountryCode;
	}

	public String getLimitCurrencyCode() {
		return limitCurrencyCode;
	}

	public void setLimitCurrencyCode(String limitCurrencyCode) {
		this.limitCurrencyCode = limitCurrencyCode;
	}

	public String getLimitSendAmount() {
		return limitSendAmount;
	}

	public void setLimitSendAmount(String limitSendAmount) {
		this.limitSendAmount = limitSendAmount;
	}

	public String getLimitConversionRate() {
		return limitConversionRate;
	}

	public void setLimitConversionRate(String limitConversionRate) {
		this.limitConversionRate = limitConversionRate;
	}
	
	public String getLimitWithFee() {
		return limitWithFee;
	}

	public void setLimitWithFee(String limitWithFee) {
		this.limitWithFee = limitWithFee;
	}
	
	public String getTxnComplianceCheck() {
		return txnComplianceCheck;
	}

	public void setTxnComplianceCheck(String txnComplianceCheck) {
		this.txnComplianceCheck = txnComplianceCheck;
	}

	public String getLimitonOccupation() {
		return limitonOccupation;
	}

	public void setLimitonOccupation(String limitonOccupation) {
		this.limitonOccupation = limitonOccupation;
	}
	
	public String getIsComplianceApplicable() {
		return isComplianceApplicable;
	}

	public void setIsComplianceApplicable(String isComplianceApplicable) {
		this.isComplianceApplicable = isComplianceApplicable;
	}
		
	public String getComplianceRulesApplied() {
		return complianceRulesApplied;
	}

	public void setComplianceRulesApplied(String complianceRulesApplied) {
		this.complianceRulesApplied = complianceRulesApplied;
	}
	
	public String getComplianceRulesAlert() {
		return complianceRulesAlert;
	}
	
	public void setComplianceRulesAlert(String complianceRulesAlert) {
		this.complianceRulesAlert = complianceRulesAlert;
	}
	public LinkedHashMap<String, PromoApplicableDataObj> getPromoMap() {
		return promoMap;
	}

	public void setPromoMap(LinkedHashMap<String, PromoApplicableDataObj> promoMap) {
		this.promoMap = promoMap;
	}
	
	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}
	
	public String getOccupationId() {
		return occupationId;
	}

	public void setOccupationId(String occupationId) {
		this.occupationId = occupationId;
	}

	public String getRateExpirationTime() {
		return rateExpirationTime;
	}

	public void setRateExpirationTime(String rateExpirationTime) {
		this.rateExpirationTime = rateExpirationTime;
	}

	public String getDeviceDetails() {
		return deviceDetails;
	}

	public void setDeviceDetails(String deviceDetails) {
		this.deviceDetails = deviceDetails;
	}

	public String getTxnSessionId() {
		return txnSessionId;
	}

	public void setTxnSessionId(String txnSessionId) {
		this.txnSessionId = txnSessionId;
	}

	public String getRecvAgentId() {
		return recvAgentId;
	}

	public void setRecvAgentId(String recvAgentId) {
		this.recvAgentId = recvAgentId;
	}
	
	
	public String getEduCessfeeTax() {
		return eduCessfeeTax;
	}

	public void setEduCessfeeTax(String eduCessfeeTax) {
		this.eduCessfeeTax = eduCessfeeTax;
	}

	public String getEduCessfeeTaxPercentage() {
		return eduCessfeeTaxPercentage;
	}

	public void setEduCessfeeTaxPercentage(String eduCessfeeTaxPercentage) {
		this.eduCessfeeTaxPercentage = eduCessfeeTaxPercentage;
	}

	public String getHiEduCessfeeTax() {
		return hiEduCessfeeTax;
	}

	public void setHiEduCessfeeTax(String hiEduCessfeeTax) {
		this.hiEduCessfeeTax = hiEduCessfeeTax;
	}

	public String getHiEduCessfeeTaxPercentage() {
		return hiEduCessfeeTaxPercentage;
	}

	public void setHiEduCessfeeTaxPercentage(String hiEduCessfeeTaxPercentage) {
		this.hiEduCessfeeTaxPercentage = hiEduCessfeeTaxPercentage;
	}
	
		public String getSenderDocUpdId() {
		return senderDocUpdId;
	}

	public void setSenderDocUpdId(String senderDocUpdId) {
		this.senderDocUpdId = senderDocUpdId;
	}

	public String getReceiverDocUpdId() {
		return receiverDocUpdId;
	}

	public void setReceiverDocUpdId(String receiverDocUpdId) {
		this.receiverDocUpdId = receiverDocUpdId;
	}

	public String getTransactionRbiPurpose() {
		return transactionRbiPurpose;
	}

	public void setTransactionRbiPurpose(String transactionRbiPurpose) {
		this.transactionRbiPurpose = transactionRbiPurpose;
	}

	
	public String getAuthSignId() {
		return authSignId;
	}

	public void setAuthSignId(String authSignId) {
		this.authSignId = authSignId;
	}

	public String getTxnAmtPayable() {
		return txnAmtPayable;
	}

	public void setTxnAmtPayable(String txnAmtPayable) {
		this.txnAmtPayable = txnAmtPayable;
	}

	public String getTcsAmount() {
		return tcsAmount;
	}

	public void setTcsAmount(String tcsAmount) {
		this.tcsAmount = tcsAmount;
	}

	public String getIsTCSApplied() {
		return isTCSApplied;
	}

	public void setIsTCSApplied(String isTCSApplied) {
		this.isTCSApplied = isTCSApplied;
	}

	public String getTCSTaxableAmt() {
		return TCSTaxableAmt;
	}

	public void setTCSTaxableAmt(String tCSTaxableAmt) {
		TCSTaxableAmt = tCSTaxableAmt;
	}

	public String getGstAmount() {
		return gstAmount;
	}

	public void setGstAmount(String gstAmount) {
		this.gstAmount = gstAmount;
	}

	public String getSwiftChargeType() {
		return swiftChargeType;
	}

	public void setSwiftChargeType(String swiftChargeType) {
		this.swiftChargeType = swiftChargeType;
	}

	public String getPaymentDetails() {
		return paymentDetails;
	}

	public void setPaymentDetails(String paymentDetails) {
		this.paymentDetails = paymentDetails;
	}

	public String getEquivalentUSDAmount() {
		return equivalentUSDAmount;
	}

	public void setEquivalentUSDAmount(String equivalentUSDAmount) {
		this.equivalentUSDAmount = equivalentUSDAmount;
	}

	public String getRiskLmtMinTxnLimit() {
		return riskLmtMinTxnLimit;
	}

	public void setRiskLmtMinTxnLimit(String riskLmtMinTxnLimit) {
		this.riskLmtMinTxnLimit = riskLmtMinTxnLimit;
	}

	public String getRiskLmtMaxTxnLimit() {
		return riskLmtMaxTxnLimit;
	}

	public void setRiskLmtMaxTxnLimit(String riskLmtMaxTxnLimit) {
		this.riskLmtMaxTxnLimit = riskLmtMaxTxnLimit;
	}
	
	public String getSenderRiskLimit() {
		return senderRiskLimit;
	}
	public void setSenderRiskLimit(String senderRiskLimit) {
		this.senderRiskLimit = senderRiskLimit;
	}
	
	public String getRecvCustomerType() {
		return recvCustomerType;
	}

	public void setRecvCustomerType(String recvCustomerType) {
		this.recvCustomerType = recvCustomerType;
	}
	
	public boolean isCappingApplicable() {
		return isCappingApplicable;
	}
	public void setCappingApplicable(boolean isCappingApplicable) {
		this.isCappingApplicable = isCappingApplicable;
	}
	public String getCappingCurrency() {
		return cappingCurrency;
	}
	public void setCappingCurrency(String cappingCurrency) {
		this.cappingCurrency = cappingCurrency;
	}
	public String getMaxCapping() {
		return maxCapping;
	}
	public void setMaxCapping(String maxCapping) {
		this.maxCapping = maxCapping;
	}
	public String getTotalMaxCapping() {
		return totalMaxCapping;
	}
	public void setTotalMaxCapping(String totalMaxCapping) {
		this.totalMaxCapping = totalMaxCapping;
	}
	public String getTotalMaxFeeCapping() {
		return totalMaxFeeCapping;
	}
	public void setTotalMaxFeeCapping(String totalMaxFeeCapping) {
		this.totalMaxFeeCapping = totalMaxFeeCapping;
	}
	public boolean isDisplayCapping() {
		return displayCapping;
	}
	public void setDisplayCapping(boolean displayCapping) {
		this.displayCapping = displayCapping;
	}
	public String getMaxSendAmountPromo() {
		return maxSendAmountPromo;
	}
	public void setMaxSendAmountPromo(String maxSendAmountPromo) {
		this.maxSendAmountPromo = maxSendAmountPromo;
	}		
	
	public String getCalculationFlowIndentifer() {
		return calculationFlowIndentifer;
	}
	public void setCalculationFlowIndentifer(String calculationFlowIndentifer) {
		this.calculationFlowIndentifer = calculationFlowIndentifer;
	}
	
	public String getSenderRiskLimitReason() {
		return senderRiskLimitReason;
	}
	
	public void setSenderRiskLimitReason(String senderRiskLimitReason) {
		this.senderRiskLimitReason = senderRiskLimitReason;
	}
	
	public String getSenderType() {
		return senderType;
	}
	public void setSenderType(String senderType) {
		this.senderType = senderType;
	}
	public String getRecvType() {
		return recvType;
	}
	public void setRecvType(String recvType) {
		this.recvType = recvType;
	}
	
	
	public String getRateFromToken() {
		return rateFromToken;
	}
	public void setRateFromToken(String rateFromToken) {
		this.rateFromToken = rateFromToken;
	}
	
	public String getMultiRateProcPartnerApplicable() {
		return multiRateProcPartnerApplicable;
	}
	public void setMultiRateProcPartnerApplicable(String multiRateProcPartnerApplicable) {
		this.multiRateProcPartnerApplicable = multiRateProcPartnerApplicable;
	}
	
	@Override
	public String toString() {
		return "TransactionDataObj [extraParam=" + extraParam + ", txnErrCode=" + txnErrCode + ", txnErrMsg="
				+ txnErrMsg + ", txnErrParam=" + txnErrParam + ", sendGroupId=" + sendGroupId + ", sendUserId="
				+ sendUserId + ", sendAllGroupIds=" + sendAllGroupIds + ", sendAllUserIds=" + sendAllUserIds
				+ ", sendRoleId=" + sendRoleId + ", sendCategoryId=" + sendCategoryId + ", sendCategoryName="
				+ sendCategoryName + ", sendRoleName=" + sendRoleName + ", sendRoleType=" + sendRoleType
				+ ", sendLoginId=" + sendLoginId + ", sendEmailId=" + sendEmailId + ", sendRegistrationDate="
				+ sendRegistrationDate + ", sendFirstName=" + sendFirstName + ", sendMiddleName=" + sendMiddleName
				+ ", sendLastName=" + sendLastName + ", sendGender=" + sendGender + ", senderNationality="
				+ senderNationality + ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", sendModeCode="
				+ sendModeCode + ", receiveModeCode=" + receiveModeCode + ", programCode=" + programCode
				+ ", transactionPurpose=" + transactionPurpose + ", transactionPurposeDesc=" + transactionPurposeDesc
				+ ", transactionSubPurpose=" + transactionSubPurpose + ", transactionSubPurposeDesc="
				+ transactionSubPurposeDesc + ", transactionPersonalMessage=" + transactionPersonalMessage
				+ ", sourceOfFund=" + sourceOfFund + ", sourceOfFundName=" + sourceOfFundName + ", transactionAmount="
				+ transactionAmount + ", transactionNetAmount=" + transactionNetAmount
				+ ", transactionDestinationAmount=" + transactionDestinationAmount + ", revTransactionAmount="
				+ revTransactionAmount + ", enteredAmount=" + enteredAmount + ", convSendAmount=" + convSendAmount
				+ ", sendAmtBenefit=" + sendAmtBenefit + ", recvAmtBenefit=" + recvAmtBenefit + ", feeBenefit="
				+ feeBenefit + ", outwardTransactionFlag=" + outwardTransactionFlag + ", recvGroupId=" + recvGroupId
				+ ", recvUserId=" + recvUserId + ", recvLoginId=" + recvLoginId + ", recvNickName=" + recvNickName
				+ ", recvRoleId=" + recvRoleId + ", recvRoleType=" + recvRoleType + ", achAccId=" + achAccId
				+ ", achAccountHolder=" + achAccountHolder + ", achBankName=" + achBankName + ", routingNo=" + routingNo
				+ ", achAccountNo=" + achAccountNo + ", achAccountType=" + achAccountType + ", achRecordStatus="
				+ achRecordStatus + ", isAccountVerified=" + isAccountVerified + ", amount1=" + amount1 + ", amount2="
				+ amount2 + ", amount3=" + amount3 + ", sendAccId=" + sendAccId + ", senderBankName=" + senderBankName
				+ ", senderAccountNo=" + senderAccountNo + ", senderBankBranch=" + senderBankBranch + ", traceNo="
				+ traceNo + ", sortCode=" + sortCode + ", ssn=" + ssn + ", sin=" + sin + ", isRiskLimitDefine="
				+ isRiskLimitDefine + ", isGlobalRiskLimitApplicable=" + isGlobalRiskLimitApplicable
				+ ", isRiskLimitApplicable=" + isRiskLimitApplicable + ", isAmountInRange=" + isAmountInRange
				+ ", isSenderRiskLimitCompatible=" + isSenderRiskLimitCompatible + ", isRiskLimitCompatible="
				+ isRiskLimitCompatible + ", isFeeDefine=" + isFeeDefine + ", groupTxnFee=" + groupTxnFee
				+ ", isGroupFeeApplicable=" + isGroupFeeApplicable + ", custTxnFee=" + custTxnFee
				+ ", isCustFeeApplicable=" + isCustFeeApplicable + ", totalFee=" + totalFee + ", totalFeeWithoutPromo="
				+ totalFeeWithoutPromo + ", feeWithPromo=" + feeWithPromo + ", feeFlatPercFlag=" + feeFlatPercFlag
				+ ", feeType=" + feeType + ", isOptionalFeeApplicable=" + isOptionalFeeApplicable + ", feeTax=" + feeTax
				+  "feeTaxWithoutPromo=" + feeTaxWithoutPromo+", feeTaxPercentage=" + feeTaxPercentage + ", feeTaxFlat=" + feeTaxFlat + ", eduCessfeeTax="
				+ eduCessfeeTax + ", eduCessfeeTaxPercentage=" + eduCessfeeTaxPercentage + ", hiEduCessfeeTax="
				+ hiEduCessfeeTax + ", hiEduCessfeeTaxPercentage=" + hiEduCessfeeTaxPercentage + ", isFixFeeDefine="
				+ isFixFeeDefine + ", fixGroupTxnFee=" + fixGroupTxnFee + ", fixIsGroupFeeApplicable="
				+ fixIsGroupFeeApplicable + ", fixCustTxnFee=" + fixCustTxnFee + ", fixIsCustFeeApplicable="
				+ fixIsCustFeeApplicable + ", fixFlatPercFlag=" + fixFlatPercFlag + ", fixFeeType=" + fixFeeType
				+ ", merchantTxnFee=" + merchantTxnFee + ", isMerchantFeeApplicable=" + isMerchantFeeApplicable
				+ ", merchFeeFlatPercFlag=" + merchFeeFlatPercFlag + ", isCurrencyRateDefine=" + isCurrencyRateDefine
				+ ", conversionRate=" + conversionRate + ", groupTxnSpread=" + groupTxnSpread
				+ ", isGroupSpreadApplicable=" + isGroupSpreadApplicable + ", rgTxnSpread=" + rgTxnSpread
				+ ", isRGSpreadApplicable=" + isRGSpreadApplicable + ", merchTxnSpread=" + merchTxnSpread
				+ ", isMerchSpreadApplicable=" + isMerchSpreadApplicable + ", totalSpread=" + totalSpread
				+ ", currRateFlatPercFlag=" + currRateFlatPercFlag + ", netConversionRate=" + netConversionRate
				+ ", groupConvSpread=" + groupConvSpread + ", isGroupConvSpreadApplicable="
				+ isGroupConvSpreadApplicable + ", rgConvSpread=" + rgConvSpread + ", isRGConvSpreadApplicable="
				+ isRGConvSpreadApplicable + ", totalConvSpread=" + totalConvSpread + ", decimalValue=" + decimalValue
				+ ", conversionRateApplied=" + conversionRateApplied + ", rateWithoutPromo=" + rateWithoutPromo
				+ ", fixedAmountFlag=" + fixedAmountFlag + ", txnSpread1=" + txnSpread1 + ", txnSpread2=" + txnSpread2
				+ ", marketExchangeRate=" + marketExchangeRate + ", isFixConversionRateDefine="
				+ isFixConversionRateDefine + ", fixConversionRate=" + fixConversionRate + ", fixGroupTxnSpread="
				+ fixGroupTxnSpread + ", fixIsGroupSpreadApplicable=" + fixIsGroupSpreadApplicable + ", fixRgTxnSpread="
				+ fixRgTxnSpread + ", fixIsRGSpreadApplicable=" + fixIsRGSpreadApplicable + ", fixMerchTxnSpread="
				+ fixMerchTxnSpread + ", fixIsMerchSpreadApplicable=" + fixIsMerchSpreadApplicable + ", fixTotalSpread="
				+ fixTotalSpread + ", fixCurrRateFlatPercFlag=" + fixCurrRateFlatPercFlag + ", fixOutwardFlag="
				+ fixOutwardFlag + ", fixTxnSpread1=" + fixTxnSpread1 + ", fixTxnSpread2=" + fixTxnSpread2
				+ ", isServiceChargeDefine=" + isServiceChargeDefine + ", groupServiceCharge=" + groupServiceCharge
				+ ", isGroupSvcChargeApplicable=" + isGroupSvcChargeApplicable + ", custServiceCharge="
				+ custServiceCharge + ", isCustSvcChargeApplicable=" + isCustSvcChargeApplicable
				+ ", serviceChargeFlatPercFlag=" + serviceChargeFlatPercFlag + ", totalServiceCharge="
				+ totalServiceCharge + ", fircFee=" + fircFee + ", fircFlag=" + fircFlag + ", merchServiceCharge="
				+ merchServiceCharge + ", isMerchSvcChargeApplicable=" + isMerchSvcChargeApplicable
				+ ", merchServiceChargeFlatPercFlag=" + merchServiceChargeFlatPercFlag + ", isServiceTaxDefine="
				+ isServiceTaxDefine + ", compoundType=" + compoundType + ", defaultServTaxFlat=" + defaultServTaxFlat
				+ ", servTax=" + servTax + ", servTaxFlatPercFlag=" + servTaxFlatPercFlag + ", eduCessTax=" + eduCessTax
				+ ", eduCessFlatPercFlag=" + eduCessFlatPercFlag + ", highEduCessTax=" + highEduCessTax
				+ ", highEduCessFlatPercFlag=" + highEduCessFlatPercFlag + ", maxServTaxAllowed=" + maxServTaxAllowed
				+ ", maxServTaxAllowedApplicable=" + maxServTaxAllowedApplicable + ", rgtn=" + rgtn + ", txnRefNumber="
				+ txnRefNumber + ", groupTransactionId=" + groupTransactionId + ", webName=" + webName + ", ipAddress="
				+ ipAddress + ", sessionId=" + sessionId + ", txnType=" + txnType + ", ulId=" + ulId
				+ ", isKycTimePresent=" + isKycTimePresent + ", kycCallingDate=" + kycCallingDate + ", kycFromTime="
				+ kycFromTime + ", kycToTime=" + kycToTime + ", kycFromTime1=" + kycFromTime1 + ", kycToTime1="
				+ kycToTime1 + ", kycSenderCallingDate=" + kycSenderCallingDate + ", kycSenderTimeFrom="
				+ kycSenderTimeFrom + ", kycSenderTimeFrom1=" + kycSenderTimeFrom1 + ", kycSenderTimeZone="
				+ kycSenderTimeZone + ", promoCode=" + promoCode + ", isVerificationRequired=" + isVerificationRequired
				+ ", isPromoApplicable=" + isPromoApplicable + ", promoFlatPercFlag=" + promoFlatPercFlag
				+ ", isPrefRateApplicable=" + isPrefRateApplicable + ", prefRatePromoCode=" + prefRatePromoCode
				+ ", prefRateFlatPercFlag=" + prefRateFlatPercFlag + ", prefRateValue=" + prefRateValue
				+ ", isCategoryPromoApplicable=" + isCategoryPromoApplicable + ", promoAmountDiscount="
				+ promoAmountDiscount + ", isCustomPromoApplicable=" + isCustomPromoApplicable + ", customPromoCode1="
				+ customPromoCode1 + ", customPromoFlatPercFlag1=" + customPromoFlatPercFlag1 + ", customPromoValue1="
				+ customPromoValue1 + ", customPromoType1=" + customPromoType1 + ", customPromoCode2="
				+ customPromoCode2 + ", customPromoFlatPercFlag2=" + customPromoFlatPercFlag2 + ", customPromoValue2="
				+ customPromoValue2 + ", customPromoType2=" + customPromoType2 + ", loyaltyCategory=" + loyaltyCategory
				+ ", loyaltyRank=" + loyaltyRank + ", txnEarnedLoyaltyPoints=" + txnEarnedLoyaltyPoints
				+ ", txnRedeemLoyaltyPoints=" + txnRedeemLoyaltyPoints + ", outwardCorridorFlag=" + outwardCorridorFlag
				+ ", outwardFlag=" + outwardFlag + ", promoValue=" + promoValue + ", promoText=" + promoText
				+ ", promoType=" + promoType + ", calculatedRecvAmount="+calculatedRecvAmount+", isCappingApplicable=" + isCappingApplicable + ", cappingCurrency="
				+ cappingCurrency + ", maxCapping=" + maxCapping + ", maxSendAmountPromo=" + maxSendAmountPromo
				+ ", displayCapping=" + displayCapping + ", totalMaxCapping=" + totalMaxCapping
				+ ", totalMaxFeeCapping=" + totalMaxFeeCapping + ", expDeliveryDate=" + expDeliveryDate
				+ ", expDeliveryDateTZ=" + expDeliveryDateTZ + ", senderAccountHolder=" + senderAccountHolder
				+ ", limitCountryCode=" + limitCountryCode + ", limitCurrencyCode=" + limitCurrencyCode
				+ ", limitSendAmount=" + limitSendAmount + ", limitConversionRate=" + limitConversionRate
				+ ", limitWithFee=" + limitWithFee + ", txnComplianceCheck=" + txnComplianceCheck
				+ ", limitonOccupation=" + limitonOccupation + ", isComplianceApplicable=" + isComplianceApplicable
				+ ", complianceRulesApplied=" + complianceRulesApplied + ", complianceRulesAlert=" + complianceRulesAlert +", interimCountryCode=" + interimCountryCode
				+ ", interimCurrencyCode=" + interimCurrencyCode + ", interimSendAmount=" + interimSendAmount
				+ ", interimConversionRate=" + interimConversionRate + ", sendInterimConversionRate="
				+ sendInterimConversionRate + ", liveRateS=" + liveRateS + ", liveRateI=" + liveRateI + ", dealRateS="
				+ dealRateS + ", dealRateI=" + dealRateI + ", sendAmtRoundingOption=" + sendAmtRoundingOption
				+ ", sendAmtDecimals=" + sendAmtDecimals + ", roundingOption=" + roundingOption + ", destAmtDecimals="
				+ destAmtDecimals + ", exchnageRateDecimals=" + exchnageRateDecimals + ", exRateRoundingOption="
				+ exRateRoundingOption + ", channelId=" + channelId + ", corrBankId=" + corrBankId
				+ ", corrBankLabelCode=" + corrBankLabelCode + ", corrBankValueCode=" + corrBankValueCode
				+ ", mandateType=" + mandateType + ", rangeType=" + rangeType + ", minRangeType=" + minRangeType
				+ ", maxRangeType=" + maxRangeType + ", entityId=" + entityId + ", branchId=" + branchId + ", agentId="
				+ agentId + ", agencyBranchState=" + agencyBranchState + ", processingPartner=" + processingPartner
				+ ", processingPartnerBranch=" + processingPartnerBranch + ", agentTranFlag=" + agentTranFlag
				+ ", agentLimitCheckFlag=" + agentLimitCheckFlag + ", agentGroupServiceChargeCheckFlag="
				+ agentGroupServiceChargeCheckFlag + ", agentGroupServiceTaxCheckFlag=" + agentGroupServiceTaxCheckFlag
				+ ", bankFeeFlag=" + bankFeeFlag + ", ancFeeFlag=" + ancFeeFlag + ", bncFeeFlag=" + bncFeeFlag
				+ ", tlrFeeFlag=" + tlrFeeFlag + ", bankRateFlag=" + bankRateFlag + ", ancRateFlag=" + ancRateFlag
				+ ", bncRateFlag=" + bncRateFlag + ", tlrRateFlag=" + tlrRateFlag + ", bankGroupTxnFee="
				+ bankGroupTxnFee + ", bankIsGroupFeeApplicable=" + bankIsGroupFeeApplicable + ", bankCustTxnFee="
				+ bankCustTxnFee + ", bankIsCustFeeApplicable=" + bankIsCustFeeApplicable + ", bankFlatPercFlag="
				+ bankFlatPercFlag + ", bankFeeType=" + bankFeeType + ", ancGroupTxnFee=" + ancGroupTxnFee
				+ ", ancIsGroupFeeApplicable=" + ancIsGroupFeeApplicable + ", ancCustTxnFee=" + ancCustTxnFee
				+ ", ancIsCustFeeApplicable=" + ancIsCustFeeApplicable + ", ancFlatPercFlag=" + ancFlatPercFlag
				+ ", ancFeeType=" + ancFeeType + ", bncGroupTxnFee=" + bncGroupTxnFee + ", bncIsGroupFeeApplicable="
				+ bncIsGroupFeeApplicable + ", bncCustTxnFee=" + bncCustTxnFee + ", bncIsCustFeeApplicable="
				+ bncIsCustFeeApplicable + ", bncFlatPercFlag=" + bncFlatPercFlag + ", bncFeeType=" + bncFeeType
				+ ", tlrGroupTxnFee=" + tlrGroupTxnFee + ", tlrIsGroupFeeApplicable=" + tlrIsGroupFeeApplicable
				+ ", tlrCustTxnFee=" + tlrCustTxnFee + ", tlrIsCustFeeApplicable=" + tlrIsCustFeeApplicable
				+ ", tlrFlatPercFlag=" + tlrFlatPercFlag + ", tlrFeeType=" + tlrFeeType + ", promoMap=" + promoMap
				+ ", bankConversionRate=" + bankConversionRate + ", bankGroupTxnSpread=" + bankGroupTxnSpread
				+ ", bankIsGroupSpreadApplicable=" + bankIsGroupSpreadApplicable + ", bankRgTxnSpread="
				+ bankRgTxnSpread + ", bankIsRGSpreadApplicable=" + bankIsRGSpreadApplicable + ", bankTotalspread="
				+ bankTotalspread + ", bankRateFlatPercFlag=" + bankRateFlatPercFlag + ", bankGroupConvSpread="
				+ bankGroupConvSpread + ", bankIsGroupConvSpreadApplicable=" + bankIsGroupConvSpreadApplicable
				+ ", bankRgConvSpread=" + bankRgConvSpread + ", bankIsRGConvSpreadApplicable="
				+ bankIsRGConvSpreadApplicable + ", bankTotalConvSpread=" + bankTotalConvSpread + ", bankOutwardFlag="
				+ bankOutwardFlag + ", bankRangeType=" + bankRangeType + ", bankMinRangeType=" + bankMinRangeType
				+ ", bankMaxRangeType=" + bankMaxRangeType + ", ancConversionRate=" + ancConversionRate
				+ ", ancGroupTxnSpread=" + ancGroupTxnSpread + ", ancIsGroupSpreadApplicable="
				+ ancIsGroupSpreadApplicable + ", ancRgTxnSpread=" + ancRgTxnSpread + ", ancIsRGSpreadApplicable="
				+ ancIsRGSpreadApplicable + ", ancTotalspread=" + ancTotalspread + ", ancRateFlatPercFlag="
				+ ancRateFlatPercFlag + ", ancGroupConvSpread=" + ancGroupConvSpread
				+ ", ancIsGroupConvSpreadApplicable=" + ancIsGroupConvSpreadApplicable + ", ancRgConvSpread="
				+ ancRgConvSpread + ", ancIsRGConvSpreadApplicable=" + ancIsRGConvSpreadApplicable
				+ ", ancTotalConvSpread=" + ancTotalConvSpread + ", ancOutwardFlag=" + ancOutwardFlag
				+ ", ancRangeType=" + ancRangeType + ", ancMinRangeType=" + ancMinRangeType + ", ancMaxRangeType="
				+ ancMaxRangeType + ", bncConversionRate=" + bncConversionRate + ", bncGroupTxnSpread="
				+ bncGroupTxnSpread + ", bncIsGroupSpreadApplicable=" + bncIsGroupSpreadApplicable + ", bncRgTxnSpread="
				+ bncRgTxnSpread + ", bncIsRGSpreadApplicable=" + bncIsRGSpreadApplicable + ", bncTotalspread="
				+ bncTotalspread + ", bncRateFlatPercFlag=" + bncRateFlatPercFlag + ", bncGroupConvSpread="
				+ bncGroupConvSpread + ", bncIsGroupConvSpreadApplicable=" + bncIsGroupConvSpreadApplicable
				+ ", bncRgConvSpread=" + bncRgConvSpread + ", bncIsRGConvSpreadApplicable="
				+ bncIsRGConvSpreadApplicable + ", bncTotalConvSpread=" + bncTotalConvSpread + ", bncOutwardFlag="
				+ bncOutwardFlag + ", bncRangeType=" + bncRangeType + ", bncMinRangeType=" + bncMinRangeType
				+ ", bncMaxRangeType=" + bncMaxRangeType + ", tlrConversionRate=" + tlrConversionRate
				+ ", tlrGroupTxnSpread=" + tlrGroupTxnSpread + ", tlrIsGroupSpreadApplicable="
				+ tlrIsGroupSpreadApplicable + ", tlrRgTxnSpread=" + tlrRgTxnSpread + ", tlrIsRGSpreadApplicable="
				+ tlrIsRGSpreadApplicable + ", tlrTotalspread=" + tlrTotalspread + ", tlrRateFlatPercFlag="
				+ tlrRateFlatPercFlag + ", tlrGroupConvSpread=" + tlrGroupConvSpread
				+ ", tlrIsGroupConvSpreadApplicable=" + tlrIsGroupConvSpreadApplicable + ", tlrRgConvSpread="
				+ tlrRgConvSpread + ", tlrIsRGConvSpreadApplicable=" + tlrIsRGConvSpreadApplicable
				+ ", tlrTotalConvSpread=" + tlrTotalConvSpread + ", tlrOutwardFlag=" + tlrOutwardFlag
				+ ", tlrRangeType=" + tlrRangeType + ", tlrMinRangeType=" + tlrMinRangeType + ", tlrMaxRangeType="
				+ tlrMaxRangeType + ", pepStatus=" + pepStatus + ", ferExpiryDays=" + ferExpiryDays + ", payModeType1="
				+ payModeType1 + ", payModeTypeCharges1=" + payModeTypeCharges1 + ", payModeType2=" + payModeType2
				+ ", payModeTypeCharges2=" + payModeTypeCharges2 + ", payModeType3=" + payModeType3
				+ ", payModeTypeCharges3=" + payModeTypeCharges3 + ", payModeType4=" + payModeType4
				+ ", payModeTypeCharges4=" + payModeTypeCharges4 + ", payModeType5=" + payModeType5
				+ ", payModeTypeCharges5=" + payModeTypeCharges5 + ", payModeTypeAmount1=" + payModeTypeAmount1
				+ ", payModeTypeAmount2=" + payModeTypeAmount2 + ", payModeTypeAmount3=" + payModeTypeAmount3
				+ ", payModeTypeAmount4=" + payModeTypeAmount4 + ", payModeTypeAmount5=" + payModeTypeAmount5
				+ ", payModeTypeFee1=" + payModeTypeFee1 + ", payModeTypeFee2=" + payModeTypeFee2 + ", payModeTypeFee3="
				+ payModeTypeFee3 + ", payModeTypeFee4=" + payModeTypeFee4 + ", payModeTypeFee5=" + payModeTypeFee5
				+ ", quoteId=" + quoteId + ", rateExpirationTime=" + rateExpirationTime + ", txnSessionId="
				+ txnSessionId + ", recvAgentId=" + recvAgentId + ", deviceDetails=" + deviceDetails + ", recvAgencyId="
				+ recvAgencyId + ", recvBranchId=" + recvBranchId + ", senderDocUpdId=" + senderDocUpdId
				+ ", receiverDocUpdId=" + receiverDocUpdId + ", occupationId=" + occupationId + ", backendChargesOn="
				+ backendChargesOn + ", backendChargesCharge=" + backendChargesCharge + ", backendChargesFlag="
				+ backendChargesFlag + ", calBackendCharges=" + calBackendCharges + ", backendChargesTax="
				+ backendChargesTax + ", transactionRbiPurpose=" + transactionRbiPurpose + ", feeTaxApplicableOn="
				+ feeTaxApplicableOn + ", authSignId=" + authSignId + ", txnAmtPayable=" + txnAmtPayable
				+ ", tcsAmount=" + tcsAmount + ", isTCSApplied=" + isTCSApplied + ", TCSTaxableAmt=" + TCSTaxableAmt
				+ ", gstAmount=" + gstAmount + ", swiftChargeType=" + swiftChargeType + ", paymentDetails="
				+ paymentDetails + ", equivalentUSDAmount=" + equivalentUSDAmount + ", riskLmtMinTxnLimit="
				+ riskLmtMinTxnLimit + ", riskLmtMaxTxnLimit=" + riskLmtMaxTxnLimit + ", recvCustomerType="
				+ recvCustomerType + ", deviceModel=" + deviceModel + ", SenderRiskLimitReason="
				+ senderRiskLimitReason +  ", qryMap=" + qryMap + ", swiftCode=" + swiftCode
				+ ", bsbCode=" + bsbCode + ", userIPData=" + userIPData + ", cashPickupPin=" + cashPickupPin 
				+ ", enteredAmtCurrency=" + enteredAmtCurrency + ", exRateMdIdentifier=" + exRateMdIdentifier 
				+ ", interimRecvconvRate=" + interimRecvconvRate + ", receiverRiskLimit=" + receiverRiskLimit
				 + ", receiverRiskLimitReason=" + receiverRiskLimitReason + ", cashOnCard_CardNo=" + cashOnCard_CardNo
				 + ", recvType=" + recvType + ", senderType=" + senderType
				 +", exRateToken=" + exRateToken + ", rateFromToken="+rateFromToken+", multiRateProcPartnerApplicable="+multiRateProcPartnerApplicable+"]";
				
	}	

	private String toString(Collection<?> collection, int maxLen) {
		StringBuilder builder = new StringBuilder();
		builder.append("[");
		int i = 0;
		for (Iterator<?> iterator = collection.iterator(); iterator.hasNext()
				&& i < maxLen; i++) {
			if (i > 0)
				builder.append(", ");
			builder.append(iterator.next());
		}
		builder.append("]");
		return builder.toString();
	}
	
}
