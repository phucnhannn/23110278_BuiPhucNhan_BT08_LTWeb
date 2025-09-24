package vn.iotstar.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private Boolean status;
    private String message;
    private Object body;
    // Thêm metadata chuẩn hóa
    private Instant timestamp = Instant.now();
    private List<String> errors; // có thể null

    public Response(Boolean status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public Response(Boolean status, String message, Object body) {
        this.status = status;
        this.message = message;
        this.body = body;
        this.timestamp = Instant.now();
    }

    public Response(Boolean status, String message, Object body, List<String> errors) {
        this.status = status;
        this.message = message;
        this.body = body;
        this.errors = errors;
        this.timestamp = Instant.now();
    }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Object getBody() { return body; }
    public void setBody(Object body) { this.body = body; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}