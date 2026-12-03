package FitTrack.Lite;

import java.util.List;

public class ExternalProductsResponse {
    private String source;
    private boolean available;
    private List<ExternalProduct> items;
    private String message;

    public ExternalProductsResponse(String source, boolean available, List<ExternalProduct> items, String message) {
        this.source = source;
        this.available = available;
        this.items = items;
        this.message = message;
    }

    public String getSource() { return source; }
    public boolean isAvailable() { return available; }
    public List<ExternalProduct> getItems() { return items; }
    public String getMessage() { return message; }
}
