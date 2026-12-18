/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package step.learning.java231web.rest;

/**
 *
 * @author vira
 */
public class RestResponse {
    private RestStatus status;
    private RestMeta meta;
    private Object data;

     public RestResponse(RestStatus status, RestMeta meta, Object data) {
        this.status = status;
        this.meta = meta;
        this.data = data;
    }
    public static RestResponse Ok(RestMeta meta, Object data)
    {
        return new RestResponse(RestStatus.Ok, meta,data);
    }
    public static RestResponse NotFound(RestMeta meta, Object data)
    {
        return new RestResponse(RestStatus.NotFound, meta,data);
    }
    
    public static RestResponse Unauthorized(RestMeta meta, Object data)
    {
        return new RestResponse(RestStatus.Unauthorized, meta,data);
    }
    public static RestResponse Forbidden(RestMeta meta, Object data)
    {
        return new RestResponse(RestStatus.Forbidden, meta,data);
    }
    public static RestResponse InternalError(RestMeta meta, Object data)
    {
        return new RestResponse(RestStatus.InternalError, meta,data);
    }
    
    public RestResponse setStatus(RestStatus status) {
        this.status = status;
        return this;
    }

    public RestResponse setMeta(RestMeta meta) {
        this.meta = meta;
                return this;

    }

    public RestResponse setData(Object data) {
        this.data = data;
                return this;

    }

    public RestStatus getStatus() {
        return status;
    }

    public RestMeta getMeta() {
        return meta;
    }

    public Object getData() {
        return data;
    }

   
}
