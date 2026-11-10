/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package step.learning.java231web.rest;

import java.util.Date;
import java.util.Map;

/**
 *
 * @author vira
 */
public class RestMeta {
   private String serviceName = null;
private String dataType = null;
private long serverTime = new Date().getTime();
private long cacheTime = 0;
private String[] manipulations = null;
private Map<String, String> links = null;
private Map<String, Object> parameters = null;
private RestPagination pagination = null;

    public RestMeta setServiceName(String serviceName) {
        this.serviceName = serviceName;
                return this;

    }

    public RestMeta setDataType(String dataType) {
        this.dataType = dataType;
                return this;

    }

    public RestMeta setServerTime(long serverTime) {
        this.serverTime = serverTime;
                return this;

    }

    public RestMeta setCacheTime(long cacheTime) {
        this.cacheTime = cacheTime;
                return this;

    }

    public RestMeta setManipulations(String[] manipulations) {
        this.manipulations = manipulations;
                return this;

    }

    public RestMeta setLinks(Map<String, String> links) {
        this.links = links;
                return this;

    }

    public RestMeta setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
                return this;

    }

    public RestMeta setPagination(RestPagination pagination) {
        this.pagination = pagination;
                return this;

    }

    public String getServiceName() {
        return serviceName;
    }



    public String getDataType() {
        return dataType;
    }

    public long getServerTime() {
        return serverTime;
    }

    public long getCacheTime() {
        return cacheTime;
    }

    public String[] getManipulations() {
        return manipulations;
    }

    public Map<String, String> getLinks() {
        return links;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public RestPagination getPagination() {
        return pagination;
    }
}
