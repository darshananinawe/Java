package com.api.remitGuru.component.domain;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class AlfanowTransferKiaData {

	String callerFileName = "AlfanowTransferKiaData.java";
	String logFileName = "AlfanowTransferKiaData";
	SQLRepository repository = new RGUtil().getRepositoryObject();
	
	public ArrayList callAddressMasterQuery(String groupId) {
	    SQLRepository repository = new RGUtil().getRepositoryObject();
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();

	    query.append("   SELECT																");
	    query.append("       um.loginId AS CUSTNO,                                          "); // 0
	    query.append("       ROW_NUMBER() OVER (                                            ");
	    query.append("           PARTITION BY um.loginId                                    ");
	    query.append("           ORDER BY ca.SERIALNO                                       ");
	    query.append("       ) AS SERIALNO,                                                 "); // 1
	    query.append("       um.firstName + ' ' + um.lastName AS CUSTNAME,                  "); // 2
	    query.append("       '' AS CUSTOTHERNAME,                                           "); // 3
	    query.append("       ca.ADDRESS AS ADDRESSRECTYPE,                                  "); // 4
	    query.append("       s.address1 AS ADDR1,                                           "); // 5
	    query.append("       s.address2 AS ADDR2,                                           "); // 6
	    query.append("       s.address3 AS ADDR3,                                           "); // 7
	    query.append("       s.city AS CITY,                                                "); // 8
	    query.append("       s.state AS STATE,                                              "); // 9
	    query.append("       c.country AS COUNTRY,                                          "); // 10
	    query.append("       s.zip AS PINCODE,                                              "); // 11
	    query.append("       um.firstName AS FIRSTNAME,                                     "); // 12
	    query.append("       um.lastName AS LASTNAME,                                       "); // 13
	    query.append("       s.address4 AS ADDR4,                                           "); // 14
	    query.append("       s.address5 AS ADDR5                                            "); // 15
	    query.append("   FROM Usermaster um                                                 ");
	    query.append("   JOIN Sender s                                                      ");
	    query.append("       ON um.groupId = s.groupId                                      ");
	    query.append("      AND um.userId  = s.userId                                       ");
	    query.append("   JOIN Country c                                                     ");
	    query.append("       ON s.countryCode = c.countryCode                               ");
	    query.append("   CROSS APPLY (                                                      ");
	    query.append("       VALUES                                                         ");
	    query.append("           (1, s.address1),                                           ");
	    query.append("           (2, s.address2),                                           ");
	    query.append("           (3, s.address3),                                           ");
	    query.append("           (4, s.address4),                                           ");
	    query.append("           (5, s.address5)                                            ");
	    query.append("   ) ca (SERIALNO, ADDRESS)                                           ");
	    query.append("   WHERE um.groupId = ?                                           	");
	    query.append("     AND NULLIF(LTRIM(RTRIM(ca.ADDRESS)), '') IS NOT NULL             ");
	    query.append("     and CAST(um.registrationDate as date)=CAST(GETDATE() as date);   ");
	    
	    params.add(groupId);
		paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	       
	    } catch (Throwable t) {
	        Logger.log("Error in callAddressMasterQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);

	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	    
	    RGUtil.decryptRowData(result,4,5,6,7,12,13,14,15);
	    return result;
	}

	public int insertAddressData(ArrayList addressData, String groupId) {
	    int result = -1;
	    
	    try {
	        if (addressData != null && !addressData.isEmpty()) {
	            for (int i = 0; i < addressData.size(); i++) {
	                ArrayList<Object> params = new ArrayList<Object>();
	                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	                StringBuffer insertQuery = new StringBuffer();
	                
	               	String[] rowData = (String[]) addressData.get(i);
	                
					insertQuery.append(" INSERT INTO TB_DI_CUSTADDRESS_STG ");
					insertQuery.append(" (CUSTNO, SERIALNO, CUSTNAME, CUSTOTHERNAME, ADDRESSRECTYPE, ");
					insertQuery.append("  ADDR1, ADDR2, ADDR3, CITY, STATE, COUNTRY, PINCODE) ");
					insertQuery.append(" VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ");
					
					params.add((String)rowData[0]);
					paramTypes.add(0);
					
					params.add((String)rowData[1]);
					paramTypes.add(0);
					
					params.add((String)rowData[11]+" "+(String)rowData[12]);
					paramTypes.add(0);
					
					params.add((String)rowData[3]);
					paramTypes.add(0);
					
					params.add((String)rowData[4]);
					paramTypes.add(0);
					
					params.add((String)rowData[5]);
					paramTypes.add(0);
					
					params.add((String)rowData[6]);
					paramTypes.add(0);
					
					params.add((String)rowData[7]);
					paramTypes.add(0);
					
					params.add((String)rowData[8]);
					paramTypes.add(0);
					
					params.add((String)rowData[9]);
					paramTypes.add(0);
					
					params.add((String)rowData[10]);
					paramTypes.add(0);
					
					params.add((String)rowData[11]);
					paramTypes.add(0);
	                
	                try {
	                    result = repository.executeQuery(insertQuery, params, paramTypes, "ALNK");
	                   // Logger.log("\n callAccouninsertAddressDatatMasterQuery query: "+ insertQuery + " params: " + params + " result: " + result, callerFileName, logFileName, null, Logger.INFO, groupId);
	                    
	                }
	                catch (Throwable t) {
	                    Logger.log("Error in insertAddressData result", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	                }
	                finally {
	                    params = null;
	                    paramTypes = null;
	                    insertQuery = null;
	                }
	            }
	        }
	        
	    } catch (Throwable t) {
	        Logger.log("Error in insertAddressData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	    }
	    
	    return result;
	}
	
	public ArrayList callBranchMasterQuery(String groupId) {
	    SQLRepository repository = new RGUtil().getRepositoryObject();
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();

	    query.append("  Select                                                       "); // 0
	    query.append("  	b.bankId as BANKCODE,                                    "); // 1
	    query.append("  	bb.ifscCode as BRANCHCODE,                               "); // 2
	    query.append("  	bb.bankName as NAME,                                     "); // 3
	    query.append("  	bb.branchAddress as ADDRESS,                             "); // 4
	    query.append("  	bb.city as CITY,                                         "); // 5
	    query.append("  	bb.state as STATE,                                       "); // 6
	    query.append("  	bb.countryCode as COUNTRY,                               "); // 7
	    query.append("  	'' as ZIPCODE,                                           "); // 8
	    query.append("  	'' as RATING,                                            "); // 9
	    query.append("  	bb.UpdatedDate as UPDATEDATE,                            "); // 10
	    query.append("  	bb.contact as TELNO,                                     "); // 11
	    query.append("  	'' as FAXNO,                                             "); // 12
	    query.append("  	bb.branchCode as BIC,                                    "); // 13
	    query.append("  	'' as ACCOUNTNO,                                         "); // 14
	    query.append("  	'' as ZONECD,                                            "); // 15
	    query.append("  	'' as REGIONCD                                           "); // 16
	    query.append("  From Bank b                                                  "); 
	 // query.append("  	,GroupBanks gb                                           "); 
	    query.append("  	,BankBranch bb                                           "); 
	    query.append("  where                                      					 "); 
	 // query.append("   	b.bankid=gb.bankid and                                   "); 
	    query.append("  	b.bankid=bb.bankId                                       "); 
	 // query.append("  	and gb.groupId = ?                                       "); 
	    query.append("  	and cast(bb.createdDate as date)=cast(GETDATE() as date) "); 
	    
	 /* params.add(groupId);
		paramTypes.add(0); 		*/

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	       
	    } catch (Throwable t) {
	        Logger.log("Error in callBranchMasterQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);

	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	    
	    return result;
	}
	
	public int insertBranchData(ArrayList branchData, String groupId) {

	    int result = -1;
	    
	    try {
	        if (branchData != null && !branchData.isEmpty()) {
	            for (int i = 0; i < branchData.size(); i++) {
	                ArrayList<Object> params = new ArrayList<Object>();
	                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	                StringBuffer insertQuery = new StringBuffer();                
	                
	                String[] rowData = (String[]) branchData.get(i);

	                insertQuery.append(" INSERT INTO TB_DI_BANKBRANCH_STG ");
	                insertQuery.append(" (BANKCODE, BRANCHCODE, NAME, ADDRESS, CITY, STATE, COUNTRY, ");
	                insertQuery.append("  ZIPCODE, RATING, UPDATEDATE, TELNO, FAXNO, BIC, ACCOUNTNO, ");
	                insertQuery.append("  ZONECD, REGIONCD) ");
	                insertQuery.append(" VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ");

	                params.add((String)rowData[0]); // BANKCODE
	                paramTypes.add(0);

	                params.add((String)rowData[1]); // BRANCHCODE
	                paramTypes.add(0);

	                params.add((String)rowData[2]); // NAME
	                paramTypes.add(0);

	                params.add((String)rowData[3]); // ADDRESS
	                paramTypes.add(0);

	                params.add((String)rowData[4]); // CITY
	                paramTypes.add(0);

	                params.add((String)rowData[5]); // STATE
	                paramTypes.add(0);

	                params.add((String)rowData[6]); // COUNTRY
	                paramTypes.add(0);

	                params.add((String)rowData[7]); // ZIPCODE
	                paramTypes.add(0);

	                params.add((String)rowData[8]); // RATING
	                paramTypes.add(0);

	                params.add((String)rowData[9]); // UPDATEDATE
	                paramTypes.add(0);

	                params.add((String)rowData[10]); // TELNO
	                paramTypes.add(0);

	                params.add((String)rowData[11]); // FAXNO
	                paramTypes.add(0);

	                params.add((String)rowData[12]); // BIC
	                paramTypes.add(0);

	                params.add((String)rowData[13]); // ACCOUNTNO
	                paramTypes.add(0);

	                params.add((String)rowData[14]); // ZONECD
	                paramTypes.add(0);

	                params.add((String)rowData[15]); // REGIONCD
	                paramTypes.add(0);
	                
	                try{
	               	 	result = repository.executeQuery(insertQuery, params, paramTypes, "ALNK");             
	                }
	                catch (Throwable t) {
	                    Logger.log("Error in insertBranchData result", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	                }
	                finally
	                {
	                	params = null;
	                	paramTypes = null;
	                	insertQuery = null;
	                }
	            }
	        }
	        
	    } catch (Throwable t) {
	        Logger.log("Error in insertBranchData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	    }
	    
	    return result;
	}
	
	public ArrayList callAccountMasterQuery(String groupId) {
	    SQLRepository repository = new RGUtil().getRepositoryObject();
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();

		query.append(" Select															");	
		query.append(" bm.BRANCHID as BRANCHCODE,                                       "); // 0	
		query.append(" um.userId as ACCTNO,                                             "); // 1	
		query.append(" um.userId as CUSTCD,                                             "); // 2
		query.append(" 'AlfaNow service' as PRDCD,                                      "); // 3	
		query.append(" bm.CREATEDDATE as OPENDATE,										"); // 4	-- Tech team to Check/confirm
		query.append(" '' as CLOSEDATE, 												"); // 5	-- Tech team to Check/confirm
		query.append(" '' as MATURITY_DATE, 											"); // 6	-- Tech team to Check/confirm
		query.append(" CASE WHEN bm.ISACTIVE = 'Y' THEN 'Active' WHEN bm.ISACTIVE = 'N' THEN 'Inactive' END as STATUS, "); // 7	
		query.append(" 'AED' as CURRCD,                                                 "); // 8	
		query.append(" '' as BALANCE,                                                   "); // 9	
		query.append(" '' as AVAILBALANCE,                                              "); // 10	
		query.append(" '' as TYPEOFOPRN,                                                "); // 11	
		query.append(" '' as LASTUPDATE,                                                "); // 12	
		query.append(" '' as LIMITAPPROVED,                                             "); // 13	
		query.append(" '' as LIMITUSED,                                                 "); // 14	
		query.append(" '' as FREEZE,                                                    "); // 15	
		query.append(" '' as FUNDS_SOURCE,                                              "); // 16	
		query.append(" '' as FREEZE_REASON,                                             "); // 17	
		query.append(" '' as FREEZE_DATE,                                               "); // 18	
		query.append(" '' as FREEZE_REL_DATE                                            "); // 19	
		query.append(" From BRANCHMASTER bm,agencyuser au,usermaster um                 ");	
		query.append(" where bm.groupId =  ?                                         	");	
		query.append(" and bm.BRANCHID=au.branchid                                      ");	
		query.append(" and bm.AGENCYID=au.agencyid                                      ");	
		query.append(" and bm.GROUPID=au.groupid                                        ");	
		query.append(" and au.groupid=um.groupId                                        ");	
		query.append(" and au.userid=um.userId                                          ");	
		query.append(" and cast(bm.CREATEDDATE  as date)=cast(GETDATE() as date)        ");	

	    
	    params.add(groupId);
		paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);        
	    } catch (Throwable t) {
	        Logger.log("Error in callAccountMasterQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);

	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	    
	    return result;
	}
	
	public int insertAccountData(ArrayList accountData, String groupId) {

	    int result = -1;
	    
	    try {
	        if (accountData != null && !accountData.isEmpty()) {
	            for (int i = 0; i < accountData.size(); i++) {
	                ArrayList<Object> params = new ArrayList<Object>();
	                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	                StringBuffer insertQuery = new StringBuffer();
	                
	                // Get the current row data
	                String[] rowData = (String[]) accountData.get(i);
	                
	                // Build insert query
	                insertQuery.append(" INSERT INTO TB_DI_ACCOUNTS_STG ");
	                insertQuery.append(" (BRANCHCODE, ACCTNO, CUSTCD, PRDCD, OPENDATE, CLOSEDATE, ");
	                insertQuery.append("  MATURITY_DATE, STATUS, CURRCD, BALANCE, AVAILBALANCE, TYPEOFOPRN, ");
	                insertQuery.append("  LASTUPDATE, LIMITAPPROVED, LIMITUSED, FREEZE, FUNDS_SOURCE, ");
	                insertQuery.append("  FREEZE_REASON, FREEZE_DATE, FREEZE_REL_DATE) ");
	                insertQuery.append(" VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ");
	                
	                params.add((String)rowData[0]); // BRANCHCODE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[1]); // ACCTNO
	                paramTypes.add(0);
	                
	                params.add((String)rowData[2]); // CUSTCD
	                paramTypes.add(0);
	                
	                params.add((String)rowData[3]); // PRDCD
	                paramTypes.add(0);
	                
	                params.add((String)rowData[4]); // OPENDATE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[5]); // CLOSEDATE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[6]); // MATURITY_DATE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[7]); // STATUS
	                paramTypes.add(0);
	                
	                params.add((String)rowData[8]); // CURRCD
	                paramTypes.add(0);
	                
	                params.add((String)rowData[9]); // BALANCE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[10]); // AVAILBALANCE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[11]); // TYPEOFOPRN
	                paramTypes.add(0);
	                
	                params.add((String)rowData[12]); // LASTUPDATE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[13]); // LIMITAPPROVED
	                paramTypes.add(0);
	                
	                params.add((String)rowData[14]); // LIMITUSED
	                paramTypes.add(0);
	                
	                params.add((String)rowData[15]); // FREEZE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[16]); // FUNDS_SOURCE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[17]); // FREEZE_REASON
	                paramTypes.add(0);
	                
	                params.add((String)rowData[18]); // FREEZE_DATE
	                paramTypes.add(0);
	                
	                params.add((String)rowData[19]); // FREEZE_REL_DATE
	                paramTypes.add(0);
	                
	                try {
	                    result = repository.executeQuery(insertQuery, params, paramTypes, "ALNK");   
	                }
	                catch (Throwable t) {
	                    Logger.log("Error in insertAccountData result", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	                }
	                finally {
	                    params = null;
	                    paramTypes = null;
	                    insertQuery = null;
	                }
	            }
	        }
	        
	    } catch (Throwable t) {
	        Logger.log("Error in insertAccountData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	    }
	    
	    return result;
	}
	
	public ArrayList callTransactionMasterQuery(String groupId) {
	    SQLRepository repository = new RGUtil().getRepositoryObject();
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();

	    query.append(" Select                                                                                             ");
	    query.append("     t.txnRefNo as TXNNO,                                                                           "); // 0
	    query.append("     s.userId as ACCTNO,                                                                            "); // 1
	    query.append("     t.branchid as SORTCD,                                                                          "); // 2
	    query.append("     t.bookingDate as TXDATE,                                                                       "); // 3
	    query.append("     CASE                                    														  "); 
	    query.append("         WHEN s.customerType+'-'+t.receiverType='CORPORATE-CORPORATE' THEN 'B2B-Business to Business'   "); 
	    query.append("         WHEN s.customerType+'-'+t.receiverType='CORPORATE-INDIVIDUAL' THEN 'B2P-Business to Peer'  	  "); 
	    query.append("         WHEN s.customerType+'-'+t.receiverType='INDIVIDUAL-CORPORATE' THEN 'P2B-Peer to Business'  	  "); 
	    query.append("         WHEN s.customerType+'-'+t.receiverType='INDIVIDUAL-INDIVIDUAL' THEN 'P2P-Peer to Peer'  		  "); 
	    query.append("     END AS TXNTYPE,                          													 	  "); // 4
	    query.append("     'DR' as CASHFLOWTYPE,                                                                          "); // 5
	    query.append("     t.sendAmount as TXAMT,                                                                         "); // 6
	    query.append("     'AED' as CURRCD,                                                                               "); // 7
	    query.append("     'Y' as CROSSCURRENCYYN,                                                                        "); // 8
	    query.append("     t.purposeDesc as REMARKS,                                                                      "); // 9
	    query.append("     t.recvAccNumber as TRNFACCTNO,                                                                 "); // 10
	    query.append("     '' as MAKER,                                                                                   "); // 11
	    query.append("     '' as CHECKER,                                                                                 "); // 12
	    query.append("     t.recvCurrencyCode as TXFRCURRCD,                                                              "); // 13
	    query.append("     'UAE' as SRCCOUNTRY,                                                                           "); // 14
	    query.append("     t.recvCountryCode as TXFRCOUNTRY,                                                              "); // 15
	    query.append("     s.city as TXFRCITY,                                                                            "); // 16
	    query.append("     t.sendAmount as FCYAMT,                                                                        "); // 17
	    query.append("     t.recvAccHolderName as BENEFICIARYNAME,                                                        "); // 18
	    query.append("     s.firstName +' '+s.lastName as SENDERNAME,                                                     "); // 19
	    query.append("     s.address1+' '+s.address2+' '+s.address3+' '+s.address4+' '+s.address5 as SENDERADDRESS,       "); // 20
	    query.append("     t.recvAddress+' '+t.recvAddress2 as BENEFIADDRESS,                                             "); // 21
	    query.append("     s.userId as CUSTOMERID,                                                                        "); // 22
	    query.append("     t.totalFee as CHARGES_AMOUNT,                                                                  "); // 23
	    query.append("     t.bookingDate as VALUE_DATE,                                                                   "); // 24
	    query.append("     t.conversionRate as EXCHANGE_RATE,                                                             "); // 25
	    query.append("     t.recvRelationship as RELWITHBEN,                                                              "); // 26
	    query.append("     t.receiverType as CUST_TYPE,                                                                   "); // 27
	    query.append("     s.occupation as CUST_OCCUPATION,                                                               "); // 28
	    query.append("     s.mobile as CUST_CONTACT,                                                                      "); // 29
	    query.append("     s.nationality as CUST_NATIONALITY,                                                             "); // 30
	    query.append("     s.uniqueIdentifierType as CUST_IDEN,                                                           "); // 31
	    query.append("     '' as STAFF_YN,                                                                                "); // 32
	    query.append("     ss.description as TXN_STATUS,                                                                  "); // 33
	    query.append("     s.sourceOfFund as FUND_SOURCE,                                                                 "); // 34
	    query.append("     t.recvBankName as BENEF_BANK_NAME,                                                             "); // 35
	    query.append("     'AGENT' as TXN_CHANNEL,                                                                        "); // 36
	    query.append("     (select agencyId from agencyMaster where t.agencyId = agencyId and t.sendgroupId = groupId) as TXN_CHANNEL_REF     "); // 37
	    query.append("     ,s.firstName as SND_FIRST_NAME                                                                 "); // 38
	    query.append("     ,s.lastName as SND_LAST_NAME                                                                   "); // 39
	    query.append("     ,s.address1 as SENDERADDRESS1                                                                  "); // 40
	    query.append("     ,s.address2 as SENDERADDRESS2                                                                  "); // 41
	    query.append("     ,s.address3 as SENDERADDRESS3                                                                  "); // 42
	    query.append("     ,s.address4 as SENDERADDRESS4                                                                  "); // 43
	    query.append("     ,s.address5 as SENDERADDRESS5                                                                  "); // 44
	    query.append("     ,t.recvAddress as RECVADDRESS1                                                                 "); // 45
	    query.append("     ,t.recvAddress2 as RECVADDRESS2                                                                "); // 46
	    query.append(" From Transactions t,TransactionStatusDetails tsd,Sender s,status ss,usermaster um                  ");
	    query.append(" where t.rgtn=tsd.rgtn                                                                              ");
	    query.append("   and t.sendGroupId=s.groupId                                                                      ");
	    query.append("   and t.sendUserId=s.userId                                                                        ");
	    query.append("   and t.sendGroupId=um.groupId                                                                     ");
	    query.append("   and t.sendUserId=um.userId                                                                       ");
	    query.append("   and t.sendGroupId= ?                                                                             "); 
	    query.append("   and tsd.statusCode=ss.statusCode                                                                 ");
	    query.append("   and tsd.statusCode in ('402', '202', '203')                                                      ");
	    query.append("   and cast(t.bookingDate as date)=cast(GETDATE() as date)                                          ");
		  
	    params.add(groupId);
		paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);    
	    } catch (Throwable t) {
	        Logger.log("Error in callTransactionMasterQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);

	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	    
	    RGUtil.decryptRowData(result,10,18,29,38,39,40,41,42,43,44,45,46);
	    return result;
	}
	
	public int insertTransactionData(ArrayList transactionData, String groupId) {
	    int result = -1;
	    
	    try {
	        if (transactionData != null && !transactionData.isEmpty()) {
	            for (int i = 0; i < transactionData.size(); i++) {
	                ArrayList<Object> params = new ArrayList<Object>();
	                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	                StringBuffer insertQuery = new StringBuffer();                
	                
	                String[] rowData = (String[]) transactionData.get(i);               

	                insertQuery.append(" INSERT INTO TB_DI_TRANSACTIONS_STG ");
	                insertQuery.append(" (TXNNO, ACCTNO, SORTCD, TXDATE, TXTYPE, CASHFLOWTYPE, TXAMT, CURRCD, ");
	                insertQuery.append("  CROSSCURRENCYYN, REMARKS, TRNFACCTNO, MAKER, CHECKER, TXFRCURRCD, ");
	                insertQuery.append("  SRCCOUNTRY, TXFRCOUNTRY, TXFRCITY, FCYAMT, BENEFICIARYNAME, SENDERNAME, ");
	                insertQuery.append("  SENDERADDRESS, BENEFIADDRESS, CUSTOMERID, CHARGES_AMOUNT, VALUE_DATE, ");
	                insertQuery.append("  EXCHANGE_RATE, RELWITHBEN, CUST_TYPE, CUST_OCCUPATION, CUST_CONTACT, ");
	                insertQuery.append("  CUST_NATIONALITY, CUST_IDEN, STAFF_YN, TXN_STATUS, FUND_SOURCE, ");
	                insertQuery.append("  BENEF_BANK_NAME, TXN_CHANNEL, TXN_CHANNEL_REF) ");

	                insertQuery.append(" VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ");
	                insertQuery.append(" ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? ) ");

	                params.add((String)rowData[0]);  paramTypes.add(0); // TXNNO 
	                params.add((String)rowData[1]);  paramTypes.add(0); // ACCTNO
	                params.add((String)rowData[2]);  paramTypes.add(0); // SORTCD
	                params.add((String)rowData[3]);  paramTypes.add(0); // TXDATE
	                params.add((String)rowData[4]);  paramTypes.add(0); // TXTYPE
	                params.add((String)rowData[5]);  paramTypes.add(0); // CASHFLOWTYPE
	                params.add((String)rowData[6]);  paramTypes.add(0); // TXAMT
	                params.add((String)rowData[7]);  paramTypes.add(0); // CURRCD
	                params.add((String)rowData[8]);  paramTypes.add(0); // CROSSCURRENCYYN
	                params.add((String)rowData[9]);  paramTypes.add(0); // REMARKS
	                params.add((String)rowData[10]); paramTypes.add(0); // TRNFACCTNO
	                params.add((String)rowData[11]); paramTypes.add(0); // MAKER
	                params.add((String)rowData[12]); paramTypes.add(0); // CHECKER
	                params.add((String)rowData[13]); paramTypes.add(0); // TXFRCURRCD
	                params.add((String)rowData[14]); paramTypes.add(0); // SRCCOUNTRY
	                params.add((String)rowData[15]); paramTypes.add(0); // TXFRCOUNTRY
	                params.add((String)rowData[16]); paramTypes.add(0); // TXFRCITY
	                params.add((String)rowData[17]); paramTypes.add(0); // FCYAMT
	                params.add((String)rowData[18]); paramTypes.add(0); // BENEFICIARYNAME
	            //  params.add((String)rowData[19]); paramTypes.add(0);         		
	            	params.add((String)rowData[38]+" "+(String)rowData[39]); paramTypes.add(0); 	// SENDERNAME         		
	           //   params.add((String)rowData[20]); paramTypes.add(0);           		
	          		params.add((String)rowData[40]+" "+(String)rowData[41]+" "+
	           			(String)rowData[42]+" "+(String)rowData[43]+" "+(String)rowData[44]); 
	           		paramTypes.add(0);	 												 		// SENDERADDRESS
	           //   params.add((String)rowData[21]); paramTypes.add(0);        
	           		params.add((String)rowData[45]+" "+(String)rowData[46]); paramTypes.add(0); 	// BENEFIADDRESS         		
	                params.add((String)rowData[22]); paramTypes.add(0); // CUSTOMERID
	                params.add((String)rowData[23]); paramTypes.add(0); // CHARGES_AMOUNT
	                params.add((String)rowData[24]); paramTypes.add(0); // VALUE_DATE
	                params.add((String)rowData[25]); paramTypes.add(0); // EXCHANGE_RATE
	                params.add((String)rowData[26]); paramTypes.add(0); // RELWITHBEN
	                params.add((String)rowData[27]); paramTypes.add(0); // CUST_TYPE
	                params.add((String)rowData[28]); paramTypes.add(0); // CUST_OCCUPATION
	                params.add((String)rowData[29]); paramTypes.add(0); // CUST_CONTACT
	                params.add((String)rowData[30]); paramTypes.add(0); // CUST_NATIONALITY
	                params.add((String)rowData[31]); paramTypes.add(0); // CUST_IDEN
	                params.add((String)rowData[32]); paramTypes.add(0); // STAFF_YN
	                params.add((String)rowData[33]); paramTypes.add(0); // TXN_STATUS
	                params.add((String)rowData[34]); paramTypes.add(0); // FUND_SOURCE
	                params.add((String)rowData[35]); paramTypes.add(0); // BENEF_BANK_NAME
	                params.add((String)rowData[36]); paramTypes.add(0); // TXN_CHANNEL
	                params.add((String)rowData[37]); paramTypes.add(0); // TXN_CHANNEL_REF

	                try {
	                    result = repository.executeQuery(insertQuery, params, paramTypes, "ALNK");	                   
	                }
	                catch (Throwable t) {
	                    Logger.log("Error in insertTransactionData result", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	                }
	                finally {
	                    params = null;
	                    paramTypes = null;
	                    insertQuery = null;
	                }
	            }
	        }
	        
	    } catch (Throwable t) {
	        Logger.log("Error in insertTransactionData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	    }
	    
	    return result;
	}
	
	public ArrayList callCustomerMasterQuery(String groupId) {
	    //SQLRepository repository = new RGUtil().getRepositoryObject();
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();

	    query.append(" Select                                           "); 
	    query.append("     um.cif as CUSTNO,                            "); // 0
//		query.append("     s.customerType as CUSTTYPE,                  "); // 1
		query.append(" 	   CASE WHEN s.customerType = 'INDIVIDUAL' THEN 1 WHEN s.customerType = 'CORPORATE' THEN 2 ELSE NULL END as CUSTTYPE, "); //1
	    query.append("     s.salutation as TITLE,                       "); // 2
	    query.append("     s.firstName +' '+s.lastName as CUSTNAME,     "); // 3
	    query.append("     s.agentId as BRCD,                           "); // 4
	    query.append("     '' as CORPREGNO,                             "); // 5
	    query.append("     '' as CORPVATNO,                             "); // 6
	    query.append("     '' as TYPEOFBUSINESS,                        "); // 7
	    query.append("     s.countryCode as COUNTRYOFREG,               "); // 8
	    query.append("     '' as ORIGINOFCOMPANY,                       "); // 9
	    query.append("     s.registrationDate as DATEOFREG,             "); // 10
	    query.append("     '' as COMPANYCAT,                            "); // 11
	    query.append("     '' as NOOFEMPLOYEES,                         "); // 12
	    query.append("     '' as TOTALASSET,                            "); // 13
	    query.append("     '' as PREVTURNOVER,                          "); // 14
	    query.append("     '' as PREVNETPROFIT,                         "); // 15
	    query.append("     '' as FINANCIALAUDITOR,                      "); // 16
	 // query.append("     s.updatedDate as APPROVEDBY,                 "); // 17
	 // query.append("     s.authorizedBy as APPROVEDBY,                "); // 17
		query.append(" COALESCE(                                           							");
		query.append("     CASE                                             						");
		query.append("         WHEN s.customerType = 'INDIVIDUAL' THEN     							");
		query.append("             (SELECT LoginId FROM userMaster WHERE userId = s.agentId) 		");
		query.append("         WHEN s.customerType = 'CORPORATE' THEN     							");
		query.append("             (SELECT LoginId FROM userMaster WHERE userId = s.authorizedBy) 	");
		query.append("     END,                                            							");
		query.append("     (SELECT LoginId FROM userMaster WHERE userId = s.agentId)				");
		query.append(" ) as APPROVEDBY,                                   							"); // 17
	    query.append("     '' as COMPANYSIZE,                           	"); // 18
	    query.append("     '' as INDUSTRYCD,                            	"); // 19
	    query.append("     s.remark as REMARKS,                         	"); // 20
	    query.append("     '' as COMP_CAPITAL,                          	"); // 21
	    query.append("     '' as ANTICIPATEDACTIVITY,                   	"); // 22
	    query.append("     Null as TXNTURNOVER,                         	"); // 23
	    query.append("     '' as MONTHLY_INCOME,                        	"); // 24
	    query.append("     um.gender as GENDER,                         	"); // 25
	    query.append("     '' as MARITALSTATUS,                         	"); // 26
	    query.append("     s.sourceOfFund as INCOMESOURCE,              	"); // 27
	    query.append("     s.occupation as OCCUPATION,                  	"); // 28
	    query.append("     '' as EMPLOYERSNAME1,                        	"); // 29
	    query.append("     '' as EMPLOYERPHNO1,                        		"); // 30
	    query.append("     '' as EMPLOYERADDR1,                         	"); // 31
	    query.append("     '' as YEARSOFSERVICE1,                       	"); // 32
	    query.append("     '' as TOTALYEAROFSERVICE,                    	"); // 33
	    query.append("     '' as NOOFDEPENDANTS,                        	"); // 34
	    query.append("     '' as QUALIFICATION,                         	"); // 35
	    query.append("     '' as DESIGNATION,                           	"); // 36
	    query.append("     '' as UPDATEDATE,                            	"); // 37
	    query.append("     s.mobile as MOBILE_NO,                       	"); // 38
	    query.append("     s.citizenship as NATIONALITY,                	"); // 39
	    query.append("     s.placeOfBirth as COUNTRY_OF_BIRTH,          	"); // 40
	    query.append("     '' as RESIDENT_YN,                           	"); // 41
	 // query.append("     s.PEP as PEP_YN,                             	"); // 42
		query.append(" CASE WHEN s.PEP = '1' THEN 'Y' WHEN s.PEP = '2' THEN 'N' ELSE 'N' END as PEP_YN, "); // 42
	    query.append("     '' as STR_YN,                                	"); // 43
	    query.append("     um.dob as DOB,                               	"); // 44
	    query.append("     '' as STAFF_YN,                              	"); // 45
	    query.append("     s.emailId as EMAIL_ID,                       	"); // 46
	    query.append("     (select top 1 docType from senderRiskDocUploadDetails where userId = s.userId and groupId = s.groupId) as IDENTIFICATIONTYPE1,   	"); // 47
	    query.append("     (select top 1 docIdNumber from senderRiskDocUploadDetails where userId = s.userId and groupId = s.groupId) as IDENTIFICATIONVAL1,   	"); // 48
	    query.append("     '' as ISSUINGAUTH1,                          	"); // 49
	    query.append("     (select top 1 EXPIRYDATE from senderRiskDocUploadDetails where userId = s.userId and groupId = s.groupId) as IDENTIFICATION1EXPIRY,  "); // 50
	    query.append("     (select top 1 issueDate from senderRiskDocUploadDetails where userId = s.userId and groupId = s.groupId) as IDENTIFICATION1ISSUE,    "); // 51
	    query.append("     '' as IDENTIFICATIONTYPE2,                   	"); // 52
	    query.append("     '' as IDENTIFICATIONVAL2,                    	"); // 53
	    query.append("     '' as ISSUINGAUTH2,                          	"); // 54
	    query.append("     '' as IDENTIFICATION2EXPIRY,                 	"); // 55
	    query.append("     '' as IDENTIFICATION2ISSUE,                  	"); // 56
	    query.append("     '' as CORE_RISK                              	"); // 57
	    query.append("     ,s.firstName as SENDERFIRSTNAME             		"); // 58
	    query.append("     ,s.lastName as SENDERLASTNAME             		"); // 59
	    query.append(" From usermaster um,sender s                       	");
	    query.append(" where um.GroupId=s.groupId                        	");
	    query.append("   and um.UserId=s.userId                          	");
	    query.append("   and um.GroupId=?                                	");
	    query.append("   and cast(um.registrationDate as date)=cast(GETDATE() as date) ");
		  
	    params.add(groupId);
		paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);
	      //  Logger.log("\n callCustomerMasterQuery query: "+ query + " params: " + params + " result: " + result.size()  , callerFileName, logFileName, null, Logger.INFO, groupId);
	       
	    } catch (Throwable t) {
	        Logger.log("Error in callCustomerMasterQuery", callerFileName, logFileName, t, Logger.CRITICAL, groupId);

	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	    
	    RGUtil.decryptRowData(result,38,44,46,58,59);
	    return result;
	}
	
	public int insertCustomerData(ArrayList customerData, String groupId) {
		 
		   int result = -1;
		    
		    try {
		        if (customerData != null && !customerData.isEmpty()) {
		            for (int i = 0; i < customerData.size(); i++) {
		                ArrayList<Object> params = new ArrayList<Object>();
		                ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		                StringBuffer insertQuery = new StringBuffer();
		                
		                // Get the current row data
		                String[] rowData = (String[]) customerData.get(i);
		                
		                // Build insert query
		                insertQuery.append(" INSERT INTO TB_DI_CUSTOMERS_STG ");
		                insertQuery.append(" (CUSTNO, CUSTTYPE, TITLE, CUSTNAME, BRCD, CORPREGNO, CORPVATNO, ");
		                insertQuery.append("  TYPEOFBUSINESS, COUNTRYOFREG, ORIGINOFCOMPANY, DATEOFREG, COMPANYCAT, ");
		                insertQuery.append("  NOOFEMPLOYEES, TOTALASSET, PREVTURNOVER, PREVNETPROFIT, FINANCIALAUDITOR, ");
		                insertQuery.append("  APPROVEDBY, COMPANYSIZE, INDUSTRYCD, REMARKS, COMP_CAPITAL, ");
		                insertQuery.append("  ANTICIPATEDACTIVITY, TXNTURNOVER, MONTHLY_INCOME, GENDER, MARITALSTATUS, ");
		                insertQuery.append("  INCOMESOURCE, OCCUPATION, EMPLOYERSNAME1, EMPLOYERPHNO1, EMPLOYERADDR1, ");
		                insertQuery.append("  YEARSOFSERVICE1, TOTALYEAROFSERVICE, NOOFDEPENDANTS, QUALIFICATION, ");
		                insertQuery.append("  DESIGNATION, UPDATEDATE, MOBILE_NO, NATIONALITY, COUNTRY_OF_BIRTH, ");
		                insertQuery.append("  RESIDENT_YN, PEP_YN, STR_YN, DOB, STAFF_YN, EMAIL_ID, ");
		                insertQuery.append("  IDENTIFICATIONTYPE1, IDENTIFICATIONVAL1, ISSUINGAUTH1, IDENTIFICATION1EXPIRY, ");
		                insertQuery.append("  IDENTIFICATION1ISSUE, IDENTIFICATIONTYPE2, IDENTIFICATIONVAL2, ISSUINGAUTH2, ");
		                insertQuery.append("  IDENTIFICATION2EXPIRY, IDENTIFICATION2ISSUE, CORE_RISK) ");
		                insertQuery.append(" VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ");
		                insertQuery.append("         ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ");
		                insertQuery.append("         ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ");
		                
		                // Add parameters based on the query structure
		                params.add((String)rowData[0]); // CUSTNO
		                paramTypes.add(0);
		                
		                params.add((String)rowData[1]); // CUSTTYPE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[2]); // TITLE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[58]+" "+(String)rowData[59]); // CUSTNAME
		                paramTypes.add(0);
		                
		                params.add((String)rowData[4]); // BRCD
		                paramTypes.add(0);
		                
		                params.add((String)rowData[5]); // CORPREGNO
		                paramTypes.add(0);
		                
		                params.add((String)rowData[6]); // CORPVATNO
		                paramTypes.add(0);
		                
		                params.add((String)rowData[7]); // TYPEOFBUSINESS
		                paramTypes.add(0);
		                
		                params.add((String)rowData[8]); // COUNTRYOFREG
		                paramTypes.add(0);
		                
		                params.add((String)rowData[9]); // ORIGINOFCOMPANY
		                paramTypes.add(0);
		                
		                params.add((String)rowData[10]); // DATEOFREG
		                paramTypes.add(0);
		                
		                params.add((String)rowData[11]); // COMPANYCAT
		                paramTypes.add(0);
		                
		                params.add((String)rowData[12]); // NOOFEMPLOYEES
		                paramTypes.add(0);
		                
		                params.add((String)rowData[13]); // TOTALASSET
		                paramTypes.add(0);
		                
		                params.add((String)rowData[14]); // PREVTURNOVER
		                paramTypes.add(0);
		                
		                params.add((String)rowData[15]); // PREVNETPROFIT
		                paramTypes.add(0);
		                
		                params.add((String)rowData[16]); // FINANCIALAUDITOR
		                paramTypes.add(0);
		                
		                params.add((String)rowData[17]); // APPROVEDBY
		                paramTypes.add(0);
		                
		                params.add((String)rowData[18]); // COMPANYSIZE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[19]); // INDUSTRYCD
		                paramTypes.add(0);
		                
		                params.add((String)rowData[20]); // REMARKS
		                paramTypes.add(0);
		                
		                params.add((String)rowData[21]); // COMP_CAPITAL
		                paramTypes.add(0);
		                
		                params.add((String)rowData[22]); // ANTICIPATEDACTIVITY
		                paramTypes.add(0);
		                
		                params.add(rowData[23]); // TXNTURNOVER (Null)
		                paramTypes.add(0);
		                
		                params.add((String)rowData[24]); // MONTHLY_INCOME
		                paramTypes.add(0);
		                
		                params.add((String)rowData[25]); // GENDER
		                paramTypes.add(0);
		                
		                params.add((String)rowData[26]); // MARITALSTATUS
		                paramTypes.add(0);
		                
		                params.add((String)rowData[27]); // INCOMESOURCE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[28]); // OCCUPATION
		                paramTypes.add(0);
		                
		                params.add((String)rowData[29]); // EMPLOYERSNAME1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[30]); // EMPLOYERPHNO1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[31]); // EMPLOYERADDR1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[32]); // YEARSOFSERVICE1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[33]); // TOTALYEAROFSERVICE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[34]); // NOOFDEPENDANTS
		                paramTypes.add(0);
		                
		                params.add((String)rowData[35]); // QUALIFICATION
		                paramTypes.add(0);
		                
		                params.add((String)rowData[36]); // DESIGNATION
		                paramTypes.add(0);
		                
		                params.add((String)rowData[37]); // UPDATEDATE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[38]); // MOBILE_NO
		                paramTypes.add(0);
		                
		                params.add((String)rowData[39]); // NATIONALITY
		                paramTypes.add(0);
		                
		                params.add((String)rowData[40]); // COUNTRY_OF_BIRTH
		                paramTypes.add(0);
		                
		                params.add((String)rowData[41]); // RESIDENT_YN
		                paramTypes.add(0);
		                
		                params.add((String)rowData[42]); // PEP_YN
		                paramTypes.add(0);
		                
		                params.add((String)rowData[43]); // STR_YN
		                paramTypes.add(0);
		                
		                params.add((String)rowData[44]); // DOB
		                paramTypes.add(0);
		                
		                params.add((String)rowData[45]); // STAFF_YN
		                paramTypes.add(0);
		                
		                params.add((String)rowData[46]); // EMAIL_ID
		                paramTypes.add(0);
		                
		                params.add((String)rowData[47]); // IDENTIFICATIONTYPE1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[48]); // IDENTIFICATIONVAL1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[49]); // ISSUINGAUTH1
		                paramTypes.add(0);
		                
		                params.add((String)rowData[50]); // IDENTIFICATION1EXPIRY
		                paramTypes.add(0);
		                
		                params.add((String)rowData[51]); // IDENTIFICATION1ISSUE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[52]); // IDENTIFICATIONTYPE2
		                paramTypes.add(0);
		                
		                params.add((String)rowData[53]); // IDENTIFICATIONVAL2
		                paramTypes.add(0);
		                
		                params.add((String)rowData[54]); // ISSUINGAUTH2
		                paramTypes.add(0);
		                
		                params.add((String)rowData[55]); // IDENTIFICATION2EXPIRY
		                paramTypes.add(0);
		                
		                params.add((String)rowData[56]); // IDENTIFICATION2ISSUE
		                paramTypes.add(0);
		                
		                params.add((String)rowData[57]); // CORE_RISK
		                paramTypes.add(0);
		                
		                try {
		                    result = repository.executeQuery(insertQuery, params, paramTypes, "ALNK");		                      
		                    
		                }
		                catch (Throwable t) {
		                    Logger.log("Error in insertCustomerData result", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		                }
		                finally {
		                    params = null;
		                    paramTypes = null;
		                    insertQuery = null;
		                }
		            }
		        }
		        
		    } catch (Throwable t) {
		        Logger.log("Error in insertCustomerData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		    }
		    
		    return result;
		}
	
	
	public String processTransferKiaData(String groupId) {
	    StringBuilder result = new StringBuilder();
	    
	    // AddressMaster ----- Start
	    ArrayList addressData = callAddressMasterQuery(groupId);
	    int recordsInserted = -1;
	    if(addressData != null && addressData.size() > 0 )
	        recordsInserted = insertAddressData(addressData, groupId);
	    
	    if(recordsInserted != -1) {
	        result.append("AddressMaster");
	    }
	    // AddressMaster ----- End	
	    
	    // BranchMaster ----- Start
	    ArrayList branchData = callBranchMasterQuery(groupId);
	    int recordsInsertedForBranch = -1;
	    if(branchData != null && branchData.size() > 0 )
	        recordsInsertedForBranch = insertBranchData(branchData, groupId);
	    
	    if(recordsInsertedForBranch != -1) {
	        if(result.length() > 0) result.append(", ");
	        result.append("BranchMaster");
	    }
	    // BranchMaster ----- End		
	    
	    // AccountMaster ----- Start
	    ArrayList AccountMasterData = callAccountMasterQuery(groupId);
	    int recordsInsertedForAccount = -1;
	    if(AccountMasterData != null && AccountMasterData.size() > 0 )
	        recordsInsertedForAccount = insertAccountData(AccountMasterData, groupId);
	    
	    if(recordsInsertedForAccount != -1) {
	        if(result.length() > 0) result.append(", ");
	        result.append("AccountMaster");
	    }
	    // AccountMaster ----- End				
	    
	    // TransactionMaster ----- Start
	    ArrayList TransactionMasterData = callTransactionMasterQuery(groupId);
	    int recordsInsertedForTxn = -1;
	    if(TransactionMasterData != null && TransactionMasterData.size() > 0 )
	        recordsInsertedForTxn = insertTransactionData(TransactionMasterData, groupId);
	    
	    if(recordsInsertedForTxn != -1) {
	        if(result.length() > 0) result.append(", ");
	        result.append("TransactionMaster");
	    }
	    // TransactionMaster ----- End			
	    
	    // CustomerMaster ----- Start
	    ArrayList CustomerMasterData = callCustomerMasterQuery(groupId);
	    int recordsInsertedForCustomer = -1;
	    if(CustomerMasterData != null && CustomerMasterData.size() > 0 )
	        recordsInsertedForCustomer = insertCustomerData(CustomerMasterData, groupId);
	    
	    if(recordsInsertedForCustomer != -1) {
	        if(result.length() > 0) result.append(", ");
	        result.append("CustomerMaster");
	    }
	    // CustomerMaster ----- End
	    
	    Logger.log("\n result: "+ result.toString() + " result.length(): " + result.length()
	    , callerFileName, logFileName, null, Logger.INFO, groupId);
	    
	    return result.length() > 0 ? result.toString() : "FAIL";		
	}
	
	
}
