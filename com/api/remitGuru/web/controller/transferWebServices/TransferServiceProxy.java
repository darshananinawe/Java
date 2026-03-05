package com.api.remitGuru.web.controller.transferWebServices;

public class TransferServiceProxy implements com.api.remitGuru.web.controller.transferWebServices.TransferService {
  private String _endpoint = null;
  private com.api.remitGuru.web.controller.transferWebServices.TransferService transferService = null;
  
  public TransferServiceProxy() {
    _initTransferServiceProxy();
  }
  
  public TransferServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initTransferServiceProxy();
  }
  
  private void _initTransferServiceProxy() {
    try {
      transferService = (new com.api.remitGuru.web.controller.transferWebServices.TransferServicesImplServiceLocator()).getTransferServicePort();
      if (transferService != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)transferService)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)transferService)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (transferService != null)
      ((javax.xml.rpc.Stub)transferService)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public com.api.remitGuru.web.controller.transferWebServices.TransferService getTransferService() {
    if (transferService == null)
      _initTransferServiceProxy();
    return transferService;
  }
  
  public java.lang.String transferRequest(java.lang.String requestData, java.lang.String dataFormat) throws java.rmi.RemoteException{
    if (transferService == null)
      _initTransferServiceProxy();
    return transferService.transferRequest(requestData, dataFormat);
  }
  
  
}