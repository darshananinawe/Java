package com.api.remitGuru.webapi.entity;

public class EquitasSinglepayoutReqDTO extends RemitAPIRequestDTO
{
	private String txnRefNo;
	private String rgtn;
	private String accessToken;

	private String sourceCode;
	private String hostCode;
	private String txnBranch;
	private String credttm;
	private String transferType;
	private String customerNo;
	private String prefundedPayments;
	private String makerId;
	private String recvr;

	private String instrid;
	private String cdtraccothrid;
	private String cdtraccccy;
	private String instdamt;
	private String instdamtccy;
	private String cdtrnm;
	private String cdtradrline1;
	private String cdtradrline2;
	private String cdtradrline3;
	private String cdtradrline4;
	private String cdtrtwnnm;
	private String cdtrctry;
	private String xchgrate;
	private String eqvtamt;
	private String cdtracctiban;
	private String cdtragtbicfi;
	private String intrmyagt1adrline1;
	private String intrmyagt1adrline2;
	private String intrmyagt1adrline3;
	private String intrmyagt1adrline4;
	private String intrmyagt1bicfi;
	private String intrmyagt1ctry;
	private String purpcd;
	private String purpprtry;
	
	private String reqdexctndt;
    private String dbtraccccy;
    private String dbtraccnm;
    private String chrgbr;
    private String dbtracctiban;
    private String dbtrnm;
    private String dbtradrline1;
    private String dbtradrline2;
    private String dbtradrline3;
    private String dbtradrline4;
    private String dbtrtwnnm;
    private String dbtrctry;
    private String dbtremailadr;
    private String dbtraccothrid;
    private String dbtracctpcd;
    private String lclinstrmprtry;
    private String svclvlprtry;
    private String activationDate;
    private String additionalField1;
    private String additionalField2;
    private String additionalField3;
    private String additionalField4;
    private String additionalField5;
    private String additionalField6;
    private String additionalField7;
    private String additionalField8;
    private String merchantUserIdentity;
    private String remitterPAN;
    private String aadharSeedingStatus;
    private String itDeclaration;
    private String dbtrclrsysmmbid;
    private String beneficiaryType;
    private String intermsortcode;
    private String tcsAmount;
    private String LRSUtilizedAmt;
    private String EnhancedLRSLimit;
    private String txnFee;
    private String currencyConversionTax;
    private String remitterType;
    private String foreignBankCharges;
    private String gstOnCharges;
    private String totalTcsTaxableAmount;
    private String lclinstrmcd;
    private String ctgypurpcd;
    private String cdtragtaccothrid;
    private String rmtinfustrd1;
    private String rmtinfustrd2;
    private String rmtinfustrd3;
    private String rmtinfustrd4;
    private String sndrChgCcy1;
    private String sndrChgAmt1;
    private String sndrChgCcy2;
    private String sndrChgAmt2;
    private String SndrChgAmt3;
    private String sndrChgCcy3;
    private String sndrChgCcy4;
    private String sndrChgAmt4;
    private String sndrChgCcy5;
    private String sndrChgAmt5;
    private String sndrChgCcy6;
    private String sndrChgAmt6;
    private String sndrToRcvrInfo1;
    private String fieldLabelRemarks;
    private String fieldValueRemarks;
    private String fieldLabel15CAForm;
    private String fieldValue15CAForm;
    private String fieldLabelUltimateService;
    private String fieldValueUltimateService;
    private String fieldLabel15CA;
    private String fieldValue15CA;
    private String fieldLabel15CB;
    private String fieldValue15CB;
    private String fieldLabelTRANSACTION_TYPE;
    private String fieldValueTRANSACTION_TYPE;
    private String fieldLabelCUSTOMER_TYPE;
    private String fieldValueCUSTOMER_TYPE;
    private String lrsTaxRule;
    private String lrsApplication;
    private String paymentMode;
    private String processingPartner;
    private String entityId;
    private String functionId;
    private String actionData;
    private String moduleId;
    private String apiSource;
    private String channel;
    private String transactionId;
    private String userBranch;
    private String networkCode;
    private String pmtType;
    private String ssiLabel;
    private String remarks;
    private String authStat;
    private String checkerId;
    private String makerDtStamp;
    private String checkerDtStamp;
    private String fileRefNo;
    private String msgid;
    private String utrno1;
    private String utrno2;
    private String utrno3;
    private String dbtracctpprtry;
    private String ctgypurpprtry;
    private String instrprty;
    private String rmtinfustrd5;
    private String rmtinfustrd6;
    private String cdtragtclrsysmmbid;
    private String cdtragtnm;
    private String cdtracctpcd;
    private String cdtracctpprtry;
    private String endtoendid;
    private String instrforcdtragtcd;
    private String instrforcdtragtinstrinf;
    private String dbtrmobnb;
    private String rgltryrptginf1;
    private String rgltryrptginf2;
    private String rgltryrptginf3;
    private String intermidatotry;
    private String cdtragtclrsysidcd;
    
    private String A2Amount;
    private String SourceofFunds;
    private String MccCode;
    
    
    
	public String getA2Amount() {
		return A2Amount;
	}

	public void setA2Amount(String a2Amount) {
		A2Amount = a2Amount;
	}

	public String getSourceofFunds() {
		return SourceofFunds;
	}

	public void setSourceofFunds(String sourceofFunds) {
		SourceofFunds = sourceofFunds;
	}

	public String getMccCode() {
		return MccCode;
	}

	public void setMccCode(String mccCode) {
		MccCode = mccCode;
	}

	public String getDbtrmobnb() {
		return dbtrmobnb;
	}

	public void setDbtrmobnb(String dbtrmobnb) {
		this.dbtrmobnb = dbtrmobnb;
	}

	public String getNetworkCode() {
		return networkCode;
	}

	public void setNetworkCode(String networkCode) {
		this.networkCode = networkCode;
	}

	public String getEntityId() {
		return entityId;
	}

	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	public String getFunctionId() {
		return functionId;
	}

	public void setFunctionId(String functionId) {
		this.functionId = functionId;
	}

	public String getActionData() {
		return actionData;
	}

	public void setActionData(String actionData) {
		this.actionData = actionData;
	}

	public String getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		this.moduleId = moduleId;
	}

	public String getApiSource() {
		return apiSource;
	}

	public void setApiSource(String apiSource) {
		this.apiSource = apiSource;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getUserBranch() {
		return userBranch;
	}

	public void setUserBranch(String userBranch) {
		this.userBranch = userBranch;
	}

	public String getSsiLabel() {
		return ssiLabel;
	}

	public void setSsiLabel(String ssiLabel) {
		this.ssiLabel = ssiLabel;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getAuthStat() {
		return authStat;
	}

	public void setAuthStat(String authStat) {
		this.authStat = authStat;
	}

	public String getCheckerId() {
		return checkerId;
	}

	public void setCheckerId(String checkerId) {
		this.checkerId = checkerId;
	}

	public String getMakerDtStamp() {
		return makerDtStamp;
	}

	public void setMakerDtStamp(String makerDtStamp) {
		this.makerDtStamp = makerDtStamp;
	}

	public String getCheckerDtStamp() {
		return checkerDtStamp;
	}

	public void setCheckerDtStamp(String checkerDtStamp) {
		this.checkerDtStamp = checkerDtStamp;
	}

	public String getFileRefNo() {
		return fileRefNo;
	}

	public void setFileRefNo(String fileRefNo) {
		this.fileRefNo = fileRefNo;
	}

	public String getMsgid() {
		return msgid;
	}

	public void setMsgid(String msgid) {
		this.msgid = msgid;
	}


	public String getUtrno1() {
		return utrno1;
	}

	public void setUtrno1(String utrno1) {
		this.utrno1 = utrno1;
	}

	public String getUtrno2() {
		return utrno2;
	}

	public void setUtrno2(String utrno2) {
		this.utrno2 = utrno2;
	}

	public String getUtrno3() {
		return utrno3;
	}

	public void setUtrno3(String utrno3) {
		this.utrno3 = utrno3;
	}

	public String getDbtracctpprtry() {
		return dbtracctpprtry;
	}

	public void setDbtracctpprtry(String dbtracctpprtry) {
		this.dbtracctpprtry = dbtracctpprtry;
	}

	public String getCtgypurpprtry() {
		return ctgypurpprtry;
	}

	public void setCtgypurpprtry(String ctgypurpprtry) {
		this.ctgypurpprtry = ctgypurpprtry;
	}

	public String getInstrprty() {
		return instrprty;
	}

	public void setInstrprty(String instrprty) {
		this.instrprty = instrprty;
	}

	public String getRmtinfustrd5() {
		return rmtinfustrd5;
	}

	public void setRmtinfustrd5(String rmtinfustrd5) {
		this.rmtinfustrd5 = rmtinfustrd5;
	}

	public String getRmtinfustrd6() {
		return rmtinfustrd6;
	}

	public void setRmtinfustrd6(String rmtinfustrd6) {
		this.rmtinfustrd6 = rmtinfustrd6;
	}

	public String getCdtragtclrsysmmbid() {
		return cdtragtclrsysmmbid;
	}

	public void setCdtragtclrsysmmbid(String cdtragtclrsysmmbid) {
		this.cdtragtclrsysmmbid = cdtragtclrsysmmbid;
	}

	public String getCdtragtnm() {
		return cdtragtnm;
	}

	public void setCdtragtnm(String cdtragtnm) {
		this.cdtragtnm = cdtragtnm;
	}

	public String getCdtracctpcd() {
		return cdtracctpcd;
	}

	public void setCdtracctpcd(String cdtracctpcd) {
		this.cdtracctpcd = cdtracctpcd;
	}

	public String getCdtracctpprtry() {
		return cdtracctpprtry;
	}

	public void setCdtracctpprtry(String cdtracctpprtry) {
		this.cdtracctpprtry = cdtracctpprtry;
	}

	public String getEndtoendid() {
		return endtoendid;
	}

	public void setEndtoendid(String endtoendid) {
		this.endtoendid = endtoendid;
	}

	public String getInstrforcdtragtcd() {
		return instrforcdtragtcd;
	}

	public void setInstrforcdtragtcd(String instrforcdtragtcd) {
		this.instrforcdtragtcd = instrforcdtragtcd;
	}

	public String getInstrforcdtragtinstrinf() {
		return instrforcdtragtinstrinf;
	}

	public void setInstrforcdtragtinstrinf(String instrforcdtragtinstrinf) {
		this.instrforcdtragtinstrinf = instrforcdtragtinstrinf;
	}

	public String getPmtType() {
		return pmtType;
	}

	public void setPmtType(String pmtType) {
		this.pmtType = pmtType;
	}

	public String getTxnRefNo() {
		return txnRefNo;
	}

	public void setTxnRefNo(String txnRefNo) {
		this.txnRefNo = txnRefNo;
	}

	public String getRgtn() {
		return rgtn;
	}

	public void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	public String getSourceCode() {
		return sourceCode;
	}

	public void setSourceCode(String sourceCode) {
		this.sourceCode = sourceCode;
	}

	public String getHostCode() {
		return hostCode;
	}

	public void setHostCode(String hostCode) {
		this.hostCode = hostCode;
	}

	public String getTxnBranch() {
		return txnBranch;
	}

	public void setTxnBranch(String txnBranch) {
		this.txnBranch = txnBranch;
	}

	public String getCredttm() {
		return credttm;
	}

	public void setCredttm(String credttm) {
		this.credttm = credttm;
	}

	public String getTransferType() {
		return transferType;
	}

	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}

	public String getCustomerNo() {
		return customerNo;
	}

	public void setCustomerNo(String customerNo) {
		this.customerNo = customerNo;
	}

	public String getPrefundedPayments() {
		return prefundedPayments;
	}

	public void setPrefundedPayments(String prefundedPayments) {
		this.prefundedPayments = prefundedPayments;
	}

	public String getMakerId() {
		return makerId;
	}

	public void setMakerId(String makerId) {
		this.makerId = makerId;
	}

	public String getRecvr() {
		return recvr;
	}

	public void setRecvr(String recvr) {
		this.recvr = recvr;
	}

	public String getInstrid() {
		return instrid;
	}

	public void setInstrid(String instrid) {
		this.instrid = instrid;
	}

	public String getCdtraccothrid() {
		return cdtraccothrid;
	}

	public void setCdtraccothrid(String cdtraccothrid) {
		this.cdtraccothrid = cdtraccothrid;
	}

	public String getCdtraccccy() {
		return cdtraccccy;
	}

	public void setCdtraccccy(String cdtraccccy) {
		this.cdtraccccy = cdtraccccy;
	}

	public String getInstdamt() {
		return instdamt;
	}

	public void setInstdamt(String instdamt) {
		this.instdamt = instdamt;
	}

	public String getInstdamtccy() {
		return instdamtccy;
	}

	public void setInstdamtccy(String instdamtccy) {
		this.instdamtccy = instdamtccy;
	}

	public String getCdtrnm() {
		return cdtrnm;
	}

	public void setCdtrnm(String cdtrnm) {
		this.cdtrnm = cdtrnm;
	}

	public String getCdtradrline1() {
		return cdtradrline1;
	}

	public void setCdtradrline1(String cdtradrline1) {
		this.cdtradrline1 = cdtradrline1;
	}

	public String getCdtradrline2() {
		return cdtradrline2;
	}

	public void setCdtradrline2(String cdtradrline2) {
		this.cdtradrline2 = cdtradrline2;
	}

	public String getCdtradrline3() {
		return cdtradrline3;
	}

	public void setCdtradrline3(String cdtradrline3) {
		this.cdtradrline3 = cdtradrline3;
	}

	public String getCdtradrline4() {
		return cdtradrline4;
	}

	public void setCdtradrline4(String cdtradrline4) {
		this.cdtradrline4 = cdtradrline4;
	}

	public String getCdtrtwnnm() {
		return cdtrtwnnm;
	}

	public void setCdtrtwnnm(String cdtrtwnnm) {
		this.cdtrtwnnm = cdtrtwnnm;
	}

	public String getCdtrctry() {
		return cdtrctry;
	}

	public void setCdtrctry(String cdtrctry) {
		this.cdtrctry = cdtrctry;
	}

	public String getXchgrate() {
		return xchgrate;
	}

	public void setXchgrate(String xchgrate) {
		this.xchgrate = xchgrate;
	}

	public String getEqvtamt() {
		return eqvtamt;
	}

	public void setEqvtamt(String eqvtamt) {
		this.eqvtamt = eqvtamt;
	}

	public String getCdtracctiban() {
		return cdtracctiban;
	}

	public void setCdtracctiban(String cdtracctiban) {
		this.cdtracctiban = cdtracctiban;
	}

	public String getCdtragtbicfi() {
		return cdtragtbicfi;
	}

	public void setCdtragtbicfi(String cdtragtbicfi) {
		this.cdtragtbicfi = cdtragtbicfi;
	}

	public String getIntrmyagt1adrline1() {
		return intrmyagt1adrline1;
	}

	public void setIntrmyagt1adrline1(String intrmyagt1adrline1) {
		this.intrmyagt1adrline1 = intrmyagt1adrline1;
	}

	public String getIntrmyagt1adrline2() {
		return intrmyagt1adrline2;
	}

	public void setIntrmyagt1adrline2(String intrmyagt1adrline2) {
		this.intrmyagt1adrline2 = intrmyagt1adrline2;
	}

	public String getIntrmyagt1adrline3() {
		return intrmyagt1adrline3;
	}

	public void setIntrmyagt1adrline3(String intrmyagt1adrline3) {
		this.intrmyagt1adrline3 = intrmyagt1adrline3;
	}

	public String getIntrmyagt1adrline4() {
		return intrmyagt1adrline4;
	}

	public void setIntrmyagt1adrline4(String intrmyagt1adrline4) {
		this.intrmyagt1adrline4 = intrmyagt1adrline4;
	}

	public String getIntrmyagt1bicfi() {
		return intrmyagt1bicfi;
	}

	public void setIntrmyagt1bicfi(String intrmyagt1bicfi) {
		this.intrmyagt1bicfi = intrmyagt1bicfi;
	}

	public String getIntrmyagt1ctry() {
		return intrmyagt1ctry;
	}

	public void setIntrmyagt1ctry(String intrmyagt1ctry) {
		this.intrmyagt1ctry = intrmyagt1ctry;
	}

	public String getPurpcd() {
		return purpcd;
	}

	public void setPurpcd(String purpcd) {
		this.purpcd = purpcd;
	}

	public String getPurpprtry() {
		return purpprtry;
	}

	public void setPurpprtry(String purpprtry) {
		this.purpprtry = purpprtry;
	}

	public String getReqdexctndt() {
		return reqdexctndt;
	}

	public void setReqdexctndt(String reqdexctndt) {
		this.reqdexctndt = reqdexctndt;
	}

	public String getDbtraccccy() {
		return dbtraccccy;
	}

	public void setDbtraccccy(String dbtraccccy) {
		this.dbtraccccy = dbtraccccy;
	}

	public String getDbtraccnm() {
		return dbtraccnm;
	}

	public void setDbtraccnm(String dbtraccnm) {
		this.dbtraccnm = dbtraccnm;
	}

	public String getChrgbr() {
		return chrgbr;
	}

	public void setChrgbr(String chrgbr) {
		this.chrgbr = chrgbr;
	}

	public String getDbtracctiban() {
		return dbtracctiban;
	}

	public void setDbtracctiban(String dbtracctiban) {
		this.dbtracctiban = dbtracctiban;
	}

	public String getDbtrnm() {
		return dbtrnm;
	}

	public void setDbtrnm(String dbtrnm) {
		this.dbtrnm = dbtrnm;
	}

	public String getDbtradrline1() {
		return dbtradrline1;
	}

	public void setDbtradrline1(String dbtradrline1) {
		this.dbtradrline1 = dbtradrline1;
	}

	public String getDbtradrline2() {
		return dbtradrline2;
	}

	public void setDbtradrline2(String dbtradrline2) {
		this.dbtradrline2 = dbtradrline2;
	}

	public String getDbtradrline3() {
		return dbtradrline3;
	}

	public void setDbtradrline3(String dbtradrline3) {
		this.dbtradrline3 = dbtradrline3;
	}

	public String getDbtradrline4() {
		return dbtradrline4;
	}

	public void setDbtradrline4(String dbtradrline4) {
		this.dbtradrline4 = dbtradrline4;
	}

	public String getDbtrtwnnm() {
		return dbtrtwnnm;
	}

	public void setDbtrtwnnm(String dbtrtwnnm) {
		this.dbtrtwnnm = dbtrtwnnm;
	}

	public String getDbtrctry() {
		return dbtrctry;
	}

	public void setDbtrctry(String dbtrctry) {
		this.dbtrctry = dbtrctry;
	}

	public String getDbtremailadr() {
		return dbtremailadr;
	}

	public void setDbtremailadr(String dbtremailadr) {
		this.dbtremailadr = dbtremailadr;
	}

	public String getDbtraccothrid() {
		return dbtraccothrid;
	}

	public void setDbtraccothrid(String dbtraccothrid) {
		this.dbtraccothrid = dbtraccothrid;
	}

	public String getDbtracctpcd() {
		return dbtracctpcd;
	}

	public void setDbtracctpcd(String dbtracctpcd) {
		this.dbtracctpcd = dbtracctpcd;
	}

	public String getLclinstrmprtry() {
		return lclinstrmprtry;
	}

	public void setLclinstrmprtry(String lclinstrmprtry) {
		this.lclinstrmprtry = lclinstrmprtry;
	}

	public String getSvclvlprtry() {
		return svclvlprtry;
	}

	public void setSvclvlprtry(String svclvlprtry) {
		this.svclvlprtry = svclvlprtry;
	}

	public String getActivationDate() {
		return activationDate;
	}

	public void setActivationDate(String activationDate) {
		this.activationDate = activationDate;
	}

	public String getAdditionalField1() {
		return additionalField1;
	}

	public void setAdditionalField1(String additionalField1) {
		this.additionalField1 = additionalField1;
	}

	public String getAdditionalField2() {
		return additionalField2;
	}

	public void setAdditionalField2(String additionalField2) {
		this.additionalField2 = additionalField2;
	}

	public String getAdditionalField3() {
		return additionalField3;
	}

	public void setAdditionalField3(String additionalField3) {
		this.additionalField3 = additionalField3;
	}

	public String getAdditionalField4() {
		return additionalField4;
	}

	public void setAdditionalField4(String additionalField4) {
		this.additionalField4 = additionalField4;
	}

	public String getAdditionalField5() {
		return additionalField5;
	}

	public void setAdditionalField5(String additionalField5) {
		this.additionalField5 = additionalField5;
	}

	public String getAdditionalField6() {
		return additionalField6;
	}

	public void setAdditionalField6(String additionalField6) {
		this.additionalField6 = additionalField6;
	}

	public String getAdditionalField7() {
		return additionalField7;
	}

	public void setAdditionalField7(String additionalField7) {
		this.additionalField7 = additionalField7;
	}

	public String getAdditionalField8() {
		return additionalField8;
	}

	public void setAdditionalField8(String additionalField8) {
		this.additionalField8 = additionalField8;
	}

	public String getMerchantUserIdentity() {
		return merchantUserIdentity;
	}

	public void setMerchantUserIdentity(String merchantUserIdentity) {
		this.merchantUserIdentity = merchantUserIdentity;
	}

	public String getRemitterPAN() {
		return remitterPAN;
	}

	public void setRemitterPAN(String remitterPAN) {
		this.remitterPAN = remitterPAN;
	}

	public String getAadharSeedingStatus() {
		return aadharSeedingStatus;
	}

	public void setAadharSeedingStatus(String aadharSeedingStatus) {
		this.aadharSeedingStatus = aadharSeedingStatus;
	}

	public String getItDeclaration() {
		return itDeclaration;
	}

	public void setItDeclaration(String itDeclaration) {
		this.itDeclaration = itDeclaration;
	}

	public String getDbtrclrsysmmbid() {
		return dbtrclrsysmmbid;
	}

	public void setDbtrclrsysmmbid(String dbtrclrsysmmbid) {
		this.dbtrclrsysmmbid = dbtrclrsysmmbid;
	}

	public String getBeneficiaryType() {
		return beneficiaryType;
	}

	public void setBeneficiaryType(String beneficiaryType) {
		this.beneficiaryType = beneficiaryType;
	}

	public String getIntermsortcode() {
		return intermsortcode;
	}

	public void setIntermsortcode(String intermsortcode) {
		this.intermsortcode = intermsortcode;
	}

	public String getTcsAmount() {
		return tcsAmount;
	}

	public void setTcsAmount(String tcsAmount) {
		this.tcsAmount = tcsAmount;
	}

	public String getLRSUtilizedAmt() {
		return LRSUtilizedAmt;
	}

	public void setLRSUtilizedAmt(String lRSUtilizedAmt) {
		LRSUtilizedAmt = lRSUtilizedAmt;
	}

	public String getEnhancedLRSLimit() {
		return EnhancedLRSLimit;
	}

	public void setEnhancedLRSLimit(String enhancedLRSLimit) {
		EnhancedLRSLimit = enhancedLRSLimit;
	}

	public String getTxnFee() {
		return txnFee;
	}

	public void setTxnFee(String txnFee) {
		this.txnFee = txnFee;
	}

	public String getCurrencyConversionTax() {
		return currencyConversionTax;
	}

	public void setCurrencyConversionTax(String currencyConversionTax) {
		this.currencyConversionTax = currencyConversionTax;
	}

	public String getRemitterType() {
		return remitterType;
	}

	public void setRemitterType(String remitterType) {
		this.remitterType = remitterType;
	}

	public String getForeignBankCharges() {
		return foreignBankCharges;
	}

	public void setForeignBankCharges(String foreignBankCharges) {
		this.foreignBankCharges = foreignBankCharges;
	}

	public String getGstOnCharges() {
		return gstOnCharges;
	}

	public void setGstOnCharges(String gstOnCharges) {
		this.gstOnCharges = gstOnCharges;
	}

	public String getTotalTcsTaxableAmount() {
		return totalTcsTaxableAmount;
	}

	public void setTotalTcsTaxableAmount(String totalTcsTaxableAmount) {
		this.totalTcsTaxableAmount = totalTcsTaxableAmount;
	}

	public String getLclinstrmcd() {
		return lclinstrmcd;
	}

	public void setLclinstrmcd(String lclinstrmcd) {
		this.lclinstrmcd = lclinstrmcd;
	}

	public String getCtgypurpcd() {
		return ctgypurpcd;
	}

	public void setCtgypurpcd(String ctgypurpcd) {
		this.ctgypurpcd = ctgypurpcd;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getCdtragtaccothrid() {
		return cdtragtaccothrid;
	}

	public void setCdtragtaccothrid(String cdtragtaccothrid) {
		this.cdtragtaccothrid = cdtragtaccothrid;
	}

	public String getRmtinfustrd1() {
		return rmtinfustrd1;
	}

	public void setRmtinfustrd1(String rmtinfustrd1) {
		this.rmtinfustrd1 = rmtinfustrd1;
	}

	public String getRmtinfustrd2() {
		return rmtinfustrd2;
	}

	public void setRmtinfustrd2(String rmtinfustrd2) {
		this.rmtinfustrd2 = rmtinfustrd2;
	}

	public String getRmtinfustrd3() {
		return rmtinfustrd3;
	}

	public void setRmtinfustrd3(String rmtinfustrd3) {
		this.rmtinfustrd3 = rmtinfustrd3;
	}

	public String getRmtinfustrd4() {
		return rmtinfustrd4;
	}

	public void setRmtinfustrd4(String rmtinfustrd4) {
		this.rmtinfustrd4 = rmtinfustrd4;
	}

	public String getSndrChgCcy1() {
		return sndrChgCcy1;
	}

	public void setSndrChgCcy1(String sndrChgCcy1) {
		this.sndrChgCcy1 = sndrChgCcy1;
	}

	public String getSndrChgAmt1() {
		return sndrChgAmt1;
	}

	public void setSndrChgAmt1(String sndrChgAmt1) {
		this.sndrChgAmt1 = sndrChgAmt1;
	}

	public String getSndrChgCcy2() {
		return sndrChgCcy2;
	}

	public void setSndrChgCcy2(String sndrChgCcy2) {
		this.sndrChgCcy2 = sndrChgCcy2;
	}

	public String getSndrChgAmt2() {
		return sndrChgAmt2;
	}

	public void setSndrChgAmt2(String sndrChgAmt2) {
		this.sndrChgAmt2 = sndrChgAmt2;
	}

	public String getSndrChgCcy3() {
		return sndrChgCcy3;
	}

	public void setSndrChgCcy3(String sndrChgCcy3) {
		this.sndrChgCcy3 = sndrChgCcy3;
	}

	public String getSndrChgAmt4() {
		return sndrChgAmt4;
	}

	public void setSndrChgAmt4(String sndrChgAmt4) {
		this.sndrChgAmt4 = sndrChgAmt4;
	}

	public String getSndrChgCcy5() {
		return sndrChgCcy5;
	}

	public void setSndrChgCcy5(String sndrChgCcy5) {
		this.sndrChgCcy5 = sndrChgCcy5;
	}

	public String getSndrChgAmt5() {
		return sndrChgAmt5;
	}

	public void setSndrChgAmt5(String sndrChgAmt5) {
		this.sndrChgAmt5 = sndrChgAmt5;
	}

	public String getSndrChgCcy6() {
		return sndrChgCcy6;
	}

	public void setSndrChgCcy6(String sndrChgCcy6) {
		this.sndrChgCcy6 = sndrChgCcy6;
	}

	public String getSndrChgAmt6() {
		return sndrChgAmt6;
	}

	public void setSndrChgAmt6(String sndrChgAmt6) {
		this.sndrChgAmt6 = sndrChgAmt6;
	}

	public String getSndrToRcvrInfo1() {
		return sndrToRcvrInfo1;
	}

	public void setSndrToRcvrInfo1(String sndrToRcvrInfo1) {
		this.sndrToRcvrInfo1 = sndrToRcvrInfo1;
	}

	public String getFieldLabelRemarks() {
		return fieldLabelRemarks;
	}

	public void setFieldLabelRemarks(String fieldLabelRemarks) {
		this.fieldLabelRemarks = fieldLabelRemarks;
	}

	public String getFieldValueRemarks() {
		return fieldValueRemarks;
	}

	public void setFieldValueRemarks(String fieldValueRemarks) {
		this.fieldValueRemarks = fieldValueRemarks;
	}

	public String getFieldLabel15CAForm() {
		return fieldLabel15CAForm;
	}

	public void setFieldLabel15CAForm(String fieldLabel15CAForm) {
		this.fieldLabel15CAForm = fieldLabel15CAForm;
	}

	public String getFieldValue15CAForm() {
		return fieldValue15CAForm;
	}

	public void setFieldValue15CAForm(String fieldValue15CAForm) {
		this.fieldValue15CAForm = fieldValue15CAForm;
	}

	public String getFieldLabelUltimateService() {
		return fieldLabelUltimateService;
	}

	public void setFieldLabelUltimateService(String fieldLabelUltimateService) {
		this.fieldLabelUltimateService = fieldLabelUltimateService;
	}

	public String getFieldValueUltimateService() {
		return fieldValueUltimateService;
	}

	public void setFieldValueUltimateService(String fieldValueUltimateService) {
		this.fieldValueUltimateService = fieldValueUltimateService;
	}

	public String getSndrChgAmt3() {
		return SndrChgAmt3;
	}

	public void setSndrChgAmt3(String sndrChgAmt3) {
		SndrChgAmt3 = sndrChgAmt3;
	}

	public String getSndrChgCcy4() {
		return sndrChgCcy4;
	}

	public void setSndrChgCcy4(String sndrChgCcy4) {
		this.sndrChgCcy4 = sndrChgCcy4;
	}

	public String getFieldLabel15CA() {
		return fieldLabel15CA;
	}

	public void setFieldLabel15CA(String fieldLabel15CA) {
		this.fieldLabel15CA = fieldLabel15CA;
	}

	public String getFieldValue15CA() {
		return fieldValue15CA;
	}

	public void setFieldValue15CA(String fieldValue15CA) {
		this.fieldValue15CA = fieldValue15CA;
	}

	public String getFieldLabel15CB() {
		return fieldLabel15CB;
	}

	public void setFieldLabel15CB(String fieldLabel15CB) {
		this.fieldLabel15CB = fieldLabel15CB;
	}

	public String getFieldValue15CB() {
		return fieldValue15CB;
	}

	public void setFieldValue15CB(String fieldValue15CB) {
		this.fieldValue15CB = fieldValue15CB;
	}

	public String getFieldLabelTRANSACTION_TYPE() {
		return fieldLabelTRANSACTION_TYPE;
	}

	public void setFieldLabelTRANSACTION_TYPE(String fieldLabelTRANSACTION_TYPE) {
		this.fieldLabelTRANSACTION_TYPE = fieldLabelTRANSACTION_TYPE;
	}

	public String getFieldValueTRANSACTION_TYPE() {
		return fieldValueTRANSACTION_TYPE;
	}

	public void setFieldValueTRANSACTION_TYPE(String fieldValueTRANSACTION_TYPE) {
		this.fieldValueTRANSACTION_TYPE = fieldValueTRANSACTION_TYPE;
	}

	public String getFieldLabelCUSTOMER_TYPE() {
		return fieldLabelCUSTOMER_TYPE;
	}

	public void setFieldLabelCUSTOMER_TYPE(String fieldLabelCUSTOMER_TYPE) {
		this.fieldLabelCUSTOMER_TYPE = fieldLabelCUSTOMER_TYPE;
	}

	public String getFieldValueCUSTOMER_TYPE() {
		return fieldValueCUSTOMER_TYPE;
	}

	public void setFieldValueCUSTOMER_TYPE(String fieldValueCUSTOMER_TYPE) {
		this.fieldValueCUSTOMER_TYPE = fieldValueCUSTOMER_TYPE;
	}

	public String getLrsTaxRule() {
		return lrsTaxRule;
	}

	public void setLrsTaxRule(String lrsTaxRule) {
		this.lrsTaxRule = lrsTaxRule;
	}

	public String getLrsApplication() {
		return lrsApplication;
	}

	public void setLrsApplication(String lrsApplication) {
		this.lrsApplication = lrsApplication;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getProcessingPartner() {
		return processingPartner;
	}

	public void setProcessingPartner(String processingPartner) {
		this.processingPartner = processingPartner;
	}

	public String getRgltryrptginf1() {
		return rgltryrptginf1;
	}

	public void setRgltryrptginf1(String rgltryrptginf1) {
		this.rgltryrptginf1 = rgltryrptginf1;
	}

	public String getRgltryrptginf2() {
		return rgltryrptginf2;
	}

	public void setRgltryrptginf2(String rgltryrptginf2) {
		this.rgltryrptginf2 = rgltryrptginf2;
	}

	public String getRgltryrptginf3() {
		return rgltryrptginf3;
	}

	public void setRgltryrptginf3(String rgltryrptginf3) {
		this.rgltryrptginf3 = rgltryrptginf3;
	}

	public String getIntermidatotry() {
		return intermidatotry;
	}

	public void setIntermidatotry(String intermidatotry) {
		this.intermidatotry = intermidatotry;
	}

	public String getCdtragtclrsysidcd() {
		return cdtragtclrsysidcd;
	}

	public void setCdtragtclrsysidcd(String cdtragtclrsysidcd) {
		this.cdtragtclrsysidcd = cdtragtclrsysidcd;
	}	
}
