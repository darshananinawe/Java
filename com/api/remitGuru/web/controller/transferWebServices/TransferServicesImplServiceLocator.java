/**
 * TransferServicesImplServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package com.api.remitGuru.web.controller.transferWebServices;

import com.api.remitGuru.component.util.EnvProperties;

public class TransferServicesImplServiceLocator extends org.apache.axis.client.Service implements com.api.remitGuru.web.controller.transferWebServices.TransferServicesImplService {

    public TransferServicesImplServiceLocator() {
    }


    public TransferServicesImplServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public TransferServicesImplServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for TransferServicePort
	// private java.lang.String TransferServicePort_address = "https://siteurl/webservices";
    private java.lang.String TransferServicePort_address = EnvProperties.getPropertyValue("TransferServicePort_Address");
    
    public java.lang.String getTransferServicePortAddress() {
        return TransferServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String TransferServicePortWSDDServiceName = "TransferServicePort";

    public java.lang.String getTransferServicePortWSDDServiceName() {
        return TransferServicePortWSDDServiceName;
    }

    public void setTransferServicePortWSDDServiceName(java.lang.String name) {
        TransferServicePortWSDDServiceName = name;
    }

    public com.api.remitGuru.web.controller.transferWebServices.TransferService getTransferServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(TransferServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getTransferServicePort(endpoint);
    }

    public com.api.remitGuru.web.controller.transferWebServices.TransferService getTransferServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
        	com.api.remitGuru.web.controller.transferWebServices.TransferServicePortBindingStub _stub = new com.api.remitGuru.web.controller.transferWebServices.TransferServicePortBindingStub(portAddress, this);
            _stub.setPortName(getTransferServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setTransferServicePortEndpointAddress(java.lang.String address) {
        TransferServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (com.api.remitGuru.web.controller.transferWebServices.TransferService.class.isAssignableFrom(serviceEndpointInterface)) {
            	com.api.remitGuru.web.controller.transferWebServices.TransferServicePortBindingStub _stub = new com.api.remitGuru.web.controller.transferWebServices.TransferServicePortBindingStub(new java.net.URL(TransferServicePort_address), this);
                _stub.setPortName(getTransferServicePortWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("TransferServicePort".equals(inputPortName)) {
            return getTransferServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://album.jsonplugin.com/json/", "TransferServicesImplService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://album.jsonplugin.com/json/", "TransferServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("TransferServicePort".equals(portName)) {
            setTransferServicePortEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
