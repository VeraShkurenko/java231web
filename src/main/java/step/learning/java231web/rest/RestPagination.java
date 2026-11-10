package step.learning.java231web.rest;

/**
 *
 * @author vira
 */
public class RestPagination {
    private long page= 1;
    private long pageSize= 10;
    private long totalPages= 3;
    private long totalItems= 25;

    public long getPage() {
        return page;
    }

    public long getPageSize() {
        return pageSize;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public RestPagination setPage(long page) {
        this.page = page;
        return this;
    }

    public RestPagination setPageSize(long pageSize) {
        this.pageSize = pageSize;
                return this;

    }

    public RestPagination setTotalPages(long totalPages) {
        this.totalPages = totalPages;
                return this;

    }

    public RestPagination setTotalItems(long totalItems) {
        this.totalItems = totalItems;
                return this;

    }
    
}
