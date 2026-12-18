
package step.learning.java231web.rest;

/**
 *
 * @author vira
 */
public class RestStatus {
  private boolean isOk;
    private int code;
    private String message;
    
    public RestStatus(boolean isOk, int code, String message) {
        this.isOk = isOk;
        this.code = code;
        this.message = message;
    }
  
    public static final RestStatus Ok = new RestStatus(true, 200, "OK");
    public static final RestStatus BadRequest = new RestStatus(false, 400, "Bad Request");
    public static final RestStatus Unauthorized = new RestStatus(false, 401, "Unauthorized");
    public static final RestStatus Forbidden = new RestStatus(false, 403, "Forbidden");
    public static final RestStatus InternalError = new RestStatus(false, 500, "Internal Server Error");
    public static final RestStatus NotFound = new RestStatus(false, 404, "Not Found");
    
    public static final RestStatus Conflict = new RestStatus(false, 409, "Conflict");
    public static final RestStatus HeaderRequired = new RestStatus(false, 440, "Header Required");
    public static final RestStatus HeaderMalformed = new RestStatus(false, 441, "Header Malformed");
    public static final RestStatus QueryParameterRequired = new RestStatus(false, 442, "Query Parameter SRequired");

    public RestStatus setOk(boolean isOk) {
        this.isOk = isOk;
        return this;
    }

    public RestStatus setCode(int code) {
        this.code = code;
                return this;

    }

    public RestStatus setMessage(String message) {
        this.message = message;
                return this;

    }

    public boolean isIsOk() {
        return isOk;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
